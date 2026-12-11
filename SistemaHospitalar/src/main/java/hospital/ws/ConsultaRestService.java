package hospital.ws;

import hospital.ejb.ConsultaService;
import hospital.model.Consulta;
import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/consultas")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class ConsultaRestService {

    @EJB
    private ConsultaService consultaService;

    @GET
    public List<Consulta> getConsultas() {
        return consultaService.listarTodas();
    }

    @GET
    @Path("/{id}")
    public Response getConsulta(@PathParam("id") Long id) {
        Consulta c = consultaService.buscarPorId(id);
        if (c == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(c).build();
    }
}