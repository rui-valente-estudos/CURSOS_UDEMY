package pt.ecommerce.service;

import pt.ecommerce.model.Categoria;
import pt.ecommerce.model.Produto;
import pt.ecommerce.model.Stock;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ProdutoService {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    public List<Produto> listarTodos() {
        return em.createQuery(
                "SELECT p FROM Produto p JOIN FETCH p.categoria WHERE p.ativo = true ORDER BY p.nome",
                Produto.class)
                .getResultList();
    }

    public List<Categoria> listarCategorias() {
        return em.createQuery(
                "SELECT c FROM Categoria c ORDER BY c.nome",
                Categoria.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void guardar(Produto produto) {
        if (produto.getId() == null) {
            em.persist(produto);

            // Cria automaticamente o registo de stock inicial a zero para o novo produto
            Stock stockInicial = new Stock();
            stockInicial.setProduto(produto);
            stockInicial.setQuantidadeDisponivel(0);
            stockInicial.setQuantidadeReservada(0);
            stockInicial.setStockMinimo(5);
            em.persist(stockInicial);
        } else {
            em.merge(produto);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void remover(Long id) {
        Produto p = em.find(Produto.class, id);
        if (p != null) {
            // Soft-delete para manter a integridade referencial de encomendas antigas
            p.setAtivo(false);
            em.merge(p);
        }
    }
}
