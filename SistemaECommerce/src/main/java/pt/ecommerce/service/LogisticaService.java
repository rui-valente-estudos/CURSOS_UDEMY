package pt.ecommerce.service;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.*;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class LogisticaService {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    public List<Envio> listarTodosEnvios() {
        return em.createQuery(
                "SELECT env FROM Envio env " +
                "JOIN FETCH env.encomenda " +
                "JOIN FETCH env.funcionario f " +
                "JOIN FETCH f.utilizador " +
                "ORDER BY env.dataEnvio DESC",
                Envio.class)
                .getResultList();
    }

    public List<Entrega> listarTodasEntregas() {
        return em.createQuery(
                "SELECT ent FROM Entrega ent " +
                "JOIN FETCH ent.envio env " +
                "JOIN FETCH env.encomenda " +
                "ORDER BY ent.dataEntrega DESC",
                Entrega.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void registarEnvio(Envio envio) throws NegocioException {
        if (envio.getEncomenda() == null) {
            throw new NegocioException("Selecione uma encomenda válida para expedição.");
        }

        Encomenda enc = em.find(Encomenda.class, envio.getEncomenda().getId());
        if (enc.getEstado() != EstadoEncomenda.PAGO && enc.getEstado() != EstadoEncomenda.EM_PREPARACAO) {
            throw new NegocioException("A encomenda " + enc.getCodigoEncomenda() + " não está num estado válido para envio.");
        }

        // Dá baixa definitiva no stock reservado
        for (ItemEncomenda item : enc.getItens()) {
            Stock stock = em.createQuery(
                    "SELECT s FROM Stock s WHERE s.produto.id = :pid",
                    Stock.class)
                    .setParameter("pid", item.getProduto().getId())
                    .getSingleResult();

            int novaReserva = Math.max(0, stock.getQuantidadeReservada() - item.getQuantidade());
            stock.setQuantidadeReservada(novaReserva);
            em.merge(stock);
        }

        enc.setEstado(EstadoEncomenda.ENVIADO);
        envio.setEncomenda(enc);

        em.persist(envio);
        em.merge(enc);
    }

    // Sobrecarga usada pelo Web Service SOAP (sem observações)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void concluirEntrega(String codigoRastreio, String recebidoPor) throws NegocioException {
        concluirEntrega(codigoRastreio, recebidoPor, "Confirmado via integração de transportadora (SOAP).");
    }

    // Método principal usado pelo LogisticaBean (JSF)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void concluirEntrega(String codigoRastreio, String recebidoPor, String observacoes) throws NegocioException {
        try {
            Envio envio = em.createQuery(
                    "SELECT e FROM Envio e JOIN FETCH e.encomenda WHERE e.codigoRastreio = :cod",
                    Envio.class)
                    .setParameter("cod", codigoRastreio)
                    .getSingleResult();

            if (envio.getEntrega() != null) {
                throw new NegocioException("Esta encomenda já possui um registo de entrega concluído.");
            }

            Entrega entrega = new Entrega();
            entrega.setEnvio(envio);
            entrega.setRecebidoPor(recebidoPor);
            entrega.setObservacoes(observacoes);
            entrega.setEstadoEntrega("ENTREGUE_SUCESSO");

            Encomenda enc = envio.getEncomenda();
            enc.setEstado(EstadoEncomenda.ENTREGUE);

            em.persist(entrega);
            em.merge(enc);

        } catch (NoResultException e) {
            throw new NegocioException("Código de rastreio não encontrado: " + codigoRastreio);
        }
    }
}

