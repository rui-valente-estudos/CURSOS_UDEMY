package pt.ecommerce.service;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.Stock;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class StockService {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    public List<Stock> listarTodos() {
        return em.createQuery(
                "SELECT s FROM Stock s JOIN FETCH s.produto WHERE s.produto.ativo = true ORDER BY s.produto.nome",
                Stock.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void reporStock(Long stockId, Integer quantidadeAdicionar) throws NegocioException {
        if (quantidadeAdicionar == null || quantidadeAdicionar <= 0) {
            throw new NegocioException("A quantidade a adicionar deve ser superior a zero.");
        }

        Stock stock = em.find(Stock.class, stockId);
        if (stock == null) {
            throw new NegocioException("Registo de stock não encontrado.");
        }

        stock.setQuantidadeDisponivel(stock.getQuantidadeDisponivel() + quantidadeAdicionar);
        em.merge(stock);
    }
}
