package soap;


import java.util.List;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import model.Produto;


@WebService(name = "ProdutoService", targetNamespace = "http://localhost:8080")
public interface ProdutoSoapService {

    @WebMethod(operationName = "listarProdutos")
    @WebResult(name = "produto")
    List<Produto> listarProdutos(@WebParam(name = "categoria") String categoria,@WebParam(name = "precoMaximo") Double precoMaximo);
}