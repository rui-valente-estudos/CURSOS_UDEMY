package soap;


import java.util.List;
import javax.inject.Inject;
import javax.jws.WebService;

import client.RestProdutoClient;
import model.Produto;

@WebService(
    serviceName = "ProdutoSoapService",
    portName = "ProdutoSoapPort",
    endpointInterface = "soap.ProdutoSoapService",
    targetNamespace = "http://localhost:8080"
)
public class ProdutoSoapServiceImpl implements ProdutoSoapService {

	//http://localhost:8080/soap-rest-wildfly20/ProdutoSoapService?wsdl
	
    @Inject
    private RestProdutoClient restClient;

    @Override
    public List<Produto> listarProdutos(String categoria, Double precoMaximo) {
        return restClient.buscarProdutosPorFiltro(categoria, precoMaximo);
    }
}
