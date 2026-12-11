package pt.ecommerce.service;

import pt.ecommerce.model.Encomenda;
import pt.ecommerce.model.Fatura;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;

@Stateless
public class FaturacaoService {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Encomenda gerarFatura(Long encomendaId) {
        Encomenda enc = em.createQuery(
                "SELECT e FROM Encomenda e JOIN FETCH e.cliente LEFT JOIN FETCH e.fatura WHERE e.id = :id",
                Encomenda.class)
                .setParameter("id", encomendaId)
                .getSingleResult();

        // Evita duplicação caso a mensagem JMS seja reprocessada
        if (enc.getFatura() != null) {
            return enc;
        }

        // Cálculo do IVA à taxa normal de 23% (Portugal)
        BigDecimal divisorIva = new BigDecimal("1.23");
        BigDecimal totalComIva = enc.getValorTotal();
        BigDecimal valorSemIva = totalComIva.divide(divisorIva, 2, RoundingMode.HALF_UP);
        BigDecimal valorIva = totalComIva.subtract(valorSemIva);

        Fatura fatura = new Fatura();
        fatura.setEncomenda(enc);
        fatura.setNumeroFatura("FT " + Year.now().getValue() + "/" + enc.getId());
        fatura.setValorSemIva(valorSemIva);
        fatura.setValorIva(valorIva);
        fatura.setValorTotal(totalComIva);

        em.persist(fatura);
        enc.setFatura(fatura);

        return em.merge(enc);
    }
}
