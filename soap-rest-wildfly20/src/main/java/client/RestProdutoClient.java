package client;


import java.util.Collections;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import model.Produto;

/**
 * 
 * Testar o REST isoladamente (opcional): 
 * Aceda no navegador a
 * http://localhost:8080/soap-rest-wildfly20/api/produtos?categoria=informatica&precoMax=500 
 * para confirmar o retorno JSON.
 
 * Testar o SOAP:  
 * Envie o pedido XML no SoapUI ou Postman para 
 * http://localhost:8080/soap-rest-wildfly20/ProdutoSoapService
 *  com 
 *  categoria = informatica e precoMaximo = 500.0. 
 *  
 *  
 *  <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:soap="http://localhost:8080/soap-rest-wildfly20/produtos">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:listarProdutos>
         <categoria>informatica</categoria>
         <precoMaximo>500.0</precoMaximo>
      </soap:listarProdutos>
   </soapenv:Body>
</soapenv:Envelope>
 *  
 *  O serviço devolverá em XML 
 *  
 * 
 * 
 * 
 */
@ApplicationScoped
public class RestProdutoClient {

    // Substitua pelo URL real da sua API REST
    private static final String REST_API_URL = "http://localhost:8080/soap-rest-wildfly20/produtos";
    
    private static final String TEST_REST_API_URL = "http://localhost:8080/soap-rest-wildfly20/api/produtos";

    public List<Produto> buscarProdutosPorFiltro(String categoria, Double precoMaximo) {
        Client client = ClientBuilder.newClient();
        try {
            Response response = client.target(REST_API_URL)
                    .queryParam("categoria", categoria)
                    .queryParam("precoMax", precoMaximo)
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (response.getStatus() == 200) {
                return response.readEntity(new GenericType<List<Produto>>() {});
            } else {
                System.err.println("Erro ao chamar API REST. Código HTTP: " + response.getStatus());
                return Collections.emptyList();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            client.close();
        }
    }
}
