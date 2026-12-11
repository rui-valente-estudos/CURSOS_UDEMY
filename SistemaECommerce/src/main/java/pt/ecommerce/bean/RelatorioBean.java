package pt.ecommerce.bean;

import pt.ecommerce.model.*;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class RelatorioBean implements Serializable {

    private static final long serialVersionUID = -2364014223349023662L;

	@PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    private List<Encomenda> encomendas;
    private List<Entrega> entregas;
    private List<Stock> stocks;
    private List<Fatura> faturas;

    @PostConstruct
    public void init() {
        encomendas = em.createQuery("SELECT e FROM Encomenda e JOIN FETCH e.cliente ORDER BY e.dataEncomenda DESC", Encomenda.class).getResultList();
        entregas = em.createQuery("SELECT ent FROM Entrega ent JOIN FETCH ent.envio env JOIN FETCH env.encomenda ORDER BY ent.dataEntrega DESC", Entrega.class).getResultList();
        stocks = em.createQuery("SELECT s FROM Stock s JOIN FETCH s.produto ORDER BY s.quantidadeDisponivel ASC", Stock.class).getResultList();
        faturas = em.createQuery("SELECT f FROM Fatura f JOIN FETCH f.encomenda ORDER BY f.dataEmissao DESC", Fatura.class).getResultList();
    }

    // Getters
    public List<Encomenda> getEncomendas() { return encomendas; }
    public List<Entrega> getEntregas() { return entregas; }
    public List<Stock> getStocks() { return stocks; }
    public List<Fatura> getFaturas() { return faturas; }
}
