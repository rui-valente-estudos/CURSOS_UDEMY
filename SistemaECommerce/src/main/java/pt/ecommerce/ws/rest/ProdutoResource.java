package pt.ecommerce.ws.rest;

import pt.ecommerce.model.Produto;
import pt.ecommerce.service.ProdutoService;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;

@Stateless
@Path("/produtos")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class ProdutoResource {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    @Inject
    private ProdutoService produtoService;

    // READ (Listar Todos)
    @GET
    public List<Produto> listarTodos() {
        return produtoService.listarTodos();
    }

    // READ (Por ID)
    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Produto p = em.find(Produto.class, id);
        if (p == null || !Boolean.TRUE.equals(p.getAtivo())) {
            return Response.status(Response.Status.NOT_FOUND).entity("Produto não encontrado").build();
        }
        return Response.ok(p).build();
    }

    // CREATE (Criar Novo Produto + Inicializar Stock)
    @POST
    public Response criar(Produto produto, @Context UriInfo uriInfo) {
        produto.setId(null);
        produto.setAtivo(true);
        produtoService.guardar(produto);

        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(produto.getId())).build();
        return Response.created(uri).entity(produto).build();
    }

    // UPDATE (Atualizar Existente)
    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, Produto dadosAtualizados) {
        Produto existente = em.find(Produto.class, id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        existente.setSku(dadosAtualizados.getSku());
        existente.setNome(dadosAtualizados.getNome());
        existente.setDescricao(dadosAtualizados.getDescricao());
        existente.setPreco(dadosAtualizados.getPreco());
        if (dadosAtualizados.getCategoria() != null) {
            existente.setCategoria(dadosAtualizados.getCategoria());
        }
        produtoService.guardar(existente);
        return Response.ok(existente).build();
    }

    // DELETE (Soft-Delete)
    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") Long id) {
        Produto existente = em.find(Produto.class, id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        produtoService.remover(id);
        return Response.noContent().build();
    }
}
