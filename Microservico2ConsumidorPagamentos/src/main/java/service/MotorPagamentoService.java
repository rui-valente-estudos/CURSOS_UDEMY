package service;


import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import gateway.GatewayBancarioClient;
import gateway.GatewayBancarioClient.ResultadoGateway;
import model.DlqMensagem;
import model.EventoProcessado;

import java.io.StringReader;
import java.math.BigDecimal;

@Stateless
public class MotorPagamentoService {

    @PersistenceContext(unitName = "PagamentosPU")
    private EntityManager em;

    @Inject
    private GatewayBancarioClient gatewayClient;

    @Inject
    private EmailNotificacaoService emailService;

    public void processarPagamento(String jsonPayload) {
        try (JsonReader reader = Json.createReader(new StringReader(jsonPayload))) {
            JsonObject obj = reader.readObject();
            String idempotencyKey = obj.getString("idempotencyKey");
            long pagamentoId = obj.getJsonNumber("id").longValue();
            BigDecimal valor = obj.getJsonNumber("valor").bigDecimalValue();
            String cliente = obj.getString("cliente", "Cliente");
            String email = obj.containsKey("emailCliente") && !obj.isNull("emailCliente") ? obj.getString("emailCliente") : null;

            // 1. Idempotência
            if (em.find(EventoProcessado.class, idempotencyKey) != null) {
                System.out.println("[IDEMPOTÊNCIA] Ignorado: " + idempotencyKey);
                return;
            }

            // 2. Validação fatal (envia para DLQ se falhar)
            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Valor inválido para processamento: " + valor);
            }

            // 3. Chamada Resiliente
            ResultadoGateway res = gatewayClient.autorizarNoBanco(idempotencyKey, valor);

            // 4. Regista idempotência e atualiza pagamento na mesma transação JTA
            em.persist(new EventoProcessado(idempotencyKey));
            em.createNativeQuery("UPDATE tb_pagamentos SET valor = :val, status = :st, detalhe_processamento = :det WHERE id = :id")
              .setParameter("val", valor)
              .setParameter("st", res.status)
              .setParameter("det", res.mensagem)
              .setParameter("id", pagamentoId)
              .executeUpdate();

            // 5. Envia e-mail se aprovado
            if ("APROVADO".equals(res.status)) {
                emailService.enviarConfirmacao(email, cliente, valor, idempotencyKey);
            }
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void registarFalhaDlq(String topico, String chave, String payload, String erro) {
        DlqMensagem dlq = new DlqMensagem();
        dlq.setTopicoOrigem(topico);
        dlq.setChaveMensagem(chave != null ? chave : "SEM_CHAVE");
        dlq.setPayloadJson(payload);
        dlq.setMotivoErro(erro);
        em.persist(dlq);

        // Atualiza também o estado visual do pagamento se o ID existir no JSON
        try (JsonReader reader = Json.createReader(new StringReader(payload))) {
            JsonObject obj = reader.readObject();
            if (obj.containsKey("id")) {
                em.createNativeQuery("UPDATE tb_pagamentos SET status = 'FALHA_DLQ', detalhe_processamento = :det WHERE id = :id")
                  .setParameter("det", erro)
                  .setParameter("id", obj.getJsonNumber("id").longValue())
                  .executeUpdate();
            }
        } catch (Exception ignored) {}
    }
}
