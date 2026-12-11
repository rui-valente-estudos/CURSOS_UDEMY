package rest;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import model.Produto;


@Path("/produtos")
public class ProdutoMockResource {

    private static final List<Produto> DADOS_SIMULADOS = Arrays.asList(
        new Produto(1L, "Teclado Mecânico", "informatica", 85.50),
        new Produto(2L, "Monitor 24 Polegadas", "informatica", 199.90),
        new Produto(3L, "Portátil Gaming", "informatica", 1250.00),
        new Produto(4L, "Cadeira Ergonómica", "escritorio", 240.00),
        new Produto(5L, "Rato Sem Fios", "informatica", 25.00)
    );

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Produto> listar(
            @QueryParam("categoria") String categoria,
            @QueryParam("precoMax") Double precoMax) {

        return DADOS_SIMULADOS.stream()
                .filter(p -> categoria == null || categoria.isEmpty() || p.getCategoria().equalsIgnoreCase(categoria))
                .filter(p -> precoMax == null || p.getPreco() <= precoMax)
                .collect(Collectors.toList());
    }
}