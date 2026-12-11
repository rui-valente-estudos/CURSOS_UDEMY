package pt.ecommerce.service;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.Encomenda;
import pt.ecommerce.model.EstadoEncomenda;
import pt.ecommerce.model.ItemEncomenda;
import pt.ecommerce.model.Stock;
import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Queue;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.List;

@Stateless
public class EncomendaService {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "java:/jms/queue/MinhaFila")
    private Queue notificacaoQueue;

    public List<Encomenda> listarTodas() {
        return em.createQuery(
                "SELECT e FROM Encomenda e JOIN FETCH e.cliente ORDER BY e.dataEncomenda DESC",
                Encomenda.class)
                .getResultList();
    }

    public List<Encomenda> listarPorEstado(EstadoEncomenda estado) {
        return em.createQuery(
                "SELECT e FROM Encomenda e JOIN FETCH e.cliente WHERE e.estado = :estado ORDER BY e.dataEncomenda ASC",
                Encomenda.class)
                .setParameter("estado", estado)
                .getResultList();
    }

    public Encomenda buscarPorCodigo(String codigoEncomenda) {
        try {
            return em.createQuery(
                    "SELECT DISTINCT e FROM Encomenda e " +
                    "JOIN FETCH e.cliente " +
                    "LEFT JOIN FETCH e.itens i " +
                    "LEFT JOIN FETCH i.produto " +
                    "LEFT JOIN FETCH e.fatura " +
                    "LEFT JOIN FETCH e.envio " +
                    "WHERE e.codigoEncomenda = :cod",
                    Encomenda.class)
                    .setParameter("cod", codigoEncomenda)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Encomenda processarPedido(Encomenda encomenda) throws NegocioException {
        if (encomenda.getItens() == null || encomenda.getItens().isEmpty()) {
            throw new NegocioException("A encomenda deve conter pelo menos um produto.");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (ItemEncomenda item : encomenda.getItens()) {
            Stock stock = em.createQuery(
                    "SELECT s FROM Stock s WHERE s.produto.id = :prodId",
                    Stock.class)
                    .setParameter("prodId", item.getProduto().getId())
                    .getSingleResult();

            if (stock.getQuantidadeDisponivel() < item.getQuantidade()) {
                throw new NegocioException("Stock insuficiente para o produto: " + item.getProduto().getNome() +
                        " (Disponível: " + stock.getQuantidadeDisponivel() + ")");
            }

            // Reserva o stock
            stock.setQuantidadeDisponivel(stock.getQuantidadeDisponivel() - item.getQuantidade());
            stock.setQuantidadeReservada(stock.getQuantidadeReservada() + item.getQuantidade());
            em.merge(stock);

            // Calcula subtotal do item e associa à encomenda
            item.setEncomenda(encomenda);
            BigDecimal subtotal = item.getPrecoUnitario().multiply(new BigDecimal(item.getQuantidade()));
            item.setSubtotal(subtotal);
            total = total.add(subtotal);
        }

        encomenda.setValorTotal(total);
        encomenda.setEstado(EstadoEncomenda.PAGO);
        em.persist(encomenda);
        em.flush(); // Garante que o ID está gerado antes de enviar para a fila JMS

        // Dispara processamento assíncrono (emissão de fatura + envio de e-mail)
        jmsContext.createProducer().send(notificacaoQueue, encomenda.getId());

        return encomenda;
    }
}
