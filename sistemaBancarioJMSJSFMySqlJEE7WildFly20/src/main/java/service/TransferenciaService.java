package service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Topic;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import model.Conta;
import model.Transferencia;

@Stateless
public class TransferenciaService {
	/*
	 * Separe a lógica entre agendar/registar e executar a liquidação financeira, 
	 * para que tanto o pedido imediato como o Timer reutilizem exatamente 
	 * a mesma transação JTA e o disparo do tópico JMS.
	 * 
	 * 
	 * -- Dados iniciais para testes (Conta 1 com saldo suficiente para disparar o alerta > 10.000)
			INSERT INTO contas (numeroConta, titular, saldo) VALUES  
			('PT50-0001-1001', 'João Silva', 25000.00),('PT50-0001-2002', 'Maria Santos', 1500.00);
	**/

    @PersistenceContext(unitName = "BancoPU")
    private EntityManager em;

    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "java:/jms/topic/TransferenciaAltoValorTopic")
    private Topic topicoAuditoriaFraude;

    private static final BigDecimal LIMITE_AUDITORIA = new BigDecimal("10000.00");
    
    
    public void criarConta(String numeroConta, String titular, BigDecimal saldoInicial) throws Exception {
        Long existentes = em.createQuery(
                "SELECT COUNT(c) FROM Conta c WHERE c.numeroConta = :numero", Long.class)
                .setParameter("numero", numeroConta.trim())
                .getSingleResult();

        if (existentes > 0) {
            throw new Exception("Já existe uma conta registada com esse número.");
        }

        Conta novaConta = new Conta();
        novaConta.setNumeroConta(numeroConta.trim());
        novaConta.setTitular(titular.trim());
        novaConta.setSaldo(saldoInicial != null ? saldoInicial : BigDecimal.ZERO);

        em.persist(novaConta);
    }

    public void solicitarTransferencia(Long idOrigem, Long idDestino, BigDecimal valor, LocalDate dataAgendamento) throws Exception {
        Conta origem = em.find(Conta.class, idOrigem);
        Conta destino = em.find(Conta.class, idDestino);

        if (origem == null || destino == null) {
            throw new Exception("Conta de origem ou destino inválida.");
        }

        Transferencia transferencia = new Transferencia();
        transferencia.setContaOrigem(origem);
        transferencia.setContaDestino(destino);
        transferencia.setValor(valor);
        transferencia.setDataHora(LocalDateTime.now());
        transferencia.setDataAgendamento(dataAgendamento != null ? dataAgendamento : LocalDate.now());
        transferencia.setStatus("AGENDADA");

        em.persist(transferencia);

        // Se for para hoje, liquida imediatamente na mesma transação
        if (!transferencia.getDataAgendamento().isAfter(LocalDate.now())) {
            liquidarTransferencia(transferencia.getId());
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void liquidarTransferencia(Long transferenciaId) throws Exception {
        Transferencia t = em.find(Transferencia.class, transferenciaId);
        if (t == null || !"AGENDADA".equals(t.getStatus())) {
            return;
        }

        Conta origem = t.getContaOrigem();
        Conta destino = t.getContaDestino();

        if (origem.getSaldo().compareTo(t.getValor()) < 0) {
            t.setStatus("FALHA_SALDO_INSUFICIENTE");
            return;
        }

        // 1. Movimenta saldos no MySQL
        origem.setSaldo(origem.getSaldo().subtract(t.getValor()));
        destino.setSaldo(destino.getSaldo().add(t.getValor()));

        // 2. Atualiza estado
        boolean altoValor = t.getValor().compareTo(LIMITE_AUDITORIA) > 0;
        t.setStatus(altoValor ? "EM_ANALISE_FRAUDE" : "CONCLUIDA");

        // 3. Notifica Tópico JMS (Auditoria + Fraude) se ultrapassar o limite
        if (altoValor) {
            String payload = String.format("ALERTA|ID:%d|ORIGEM:%s|DESTINO:%s|VALOR:%.2f",
                    t.getId(), origem.getNumeroConta(), destino.getNumeroConta(), t.getValor());
            jmsContext.createProducer().send(topicoAuditoriaFraude, payload);
        }
    }
    
    public List<Transferencia> listarTodas() {
        return em.createQuery(
                "SELECT t FROM Transferencia t " +
                "JOIN FETCH t.contaOrigem " +
                "JOIN FETCH t.contaDestino " +
                "ORDER BY t.dataHora DESC",
                Transferencia.class)
                .getResultList();
    }
    
    public List<Conta> listarContas() {
        return em.createQuery("SELECT c FROM Conta c ORDER BY c.titular", Conta.class)
                 .getResultList();
    }

    public void cancelarTransferencia(Long transferenciaId) throws Exception {
        Transferencia t = em.find(Transferencia.class, transferenciaId);
        if (t == null) {
            throw new Exception("Transferência não encontrada.");
        }
        if (!"AGENDADA".equals(t.getStatus())) {
            throw new Exception("Apenas transferências no estado AGENDADA podem ser canceladas.");
        }
        t.setStatus("CANCELADA");
    }
    
    
    
}
