package pt.concessionario.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import pt.concessionario.model.Encomenda;
import pt.concessionario.model.Fatura;

@Stateless
public class FaturacaoService {

    @PersistenceContext(unitName = "CarSalesPU")
    private EntityManager em;

    public void emitirFatura(Long encomendaId, String detalheEvento) throws SQLException {
        try{           
            // 1. Verificar idempotência (evita faturar duas vezes a mesma encomenda)
            if (faturaJaExiste(encomendaId)) {
                System.out.println("[FATURAÇÃO] Encomenda #" + encomendaId + " já faturada. Ignorada.");
                return;
            }

            // 2. Buscar o valor total da encomenda e encomenda
            Encomenda encomenda = obterValorEncomenda(encomendaId);
            BigDecimal valorTotal = encomenda.getValorTotal();
            // 3. Calcular IVA (23%) e Base Tributável
            BigDecimal taxaIva = new BigDecimal("1.23");
            BigDecimal valorSemIva = valorTotal.divide(taxaIva, 2, RoundingMode.HALF_UP);
            BigDecimal valorIva = valorTotal.subtract(valorSemIva);
            String numeroFatura = String.format("FT %d/%05d", Year.now().getValue(), encomendaId);
          
            // 4. Gravar na tabela faturas
            Fatura novaFatura = new Fatura();
            novaFatura.setNumeroFatura(numeroFatura);
            novaFatura.setDataEmissao(LocalDateTime.now());//Timestamp.valueOf(LocalDateTime.now()));
            novaFatura.setValorSemIva(valorSemIva);
            novaFatura.setValorIva(valorIva);
            novaFatura.setValorTotal(valorTotal);
            novaFatura.setEncomenda(encomenda);
            novaFatura.setEstadoPagamento("EMITIDA");
            
            em.persist(novaFatura);// GRAVA NOVA FATURA
            
            System.out.printf("[FATURAÇÃO] Emitida %s | Total: %s € | Info: %s%n", numeroFatura, valorTotal, detalheEvento);
        }catch (Exception e) {
        	System.out.println(e.getStackTrace());
		}
    }

    private boolean faturaJaExiste(Long encomendaId) {
    	List<Fatura> fatura = new ArrayList<Fatura>();
    	try {
    		 fatura = em.createQuery("SELECT f FROM Fatura f WHERE f.encomenda.id = :encomendaId ", Fatura.class)
    				.setParameter("encomendaId", encomendaId).getResultList();
    		     		 
    		if(fatura == null || fatura.isEmpty()) {
    			return false;
    		}
    		
    	}catch (Exception e) {
    		System.out.println(e.getCause());
    	}    
    	return true;
    }

    private Encomenda obterValorEncomenda(Long encomendaId) {        
    	Encomenda encomenda = em.find(Encomenda.class, encomendaId);
    	if (encomenda == null) {
    		throw new IllegalArgumentException("Encomenda #" + encomendaId + " não encontrada na base de dados.");
    	}
    	return encomenda;
    }
      
}
