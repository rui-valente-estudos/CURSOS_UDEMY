package hospital.ws;

import hospital.ejb.ConsultaService;
import hospital.model.Consulta;
import javax.ejb.EJB;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import java.util.List;

@WebService(serviceName = "ConsultaSoapWS")
public class ConsultaSoapService {

    @EJB
    private ConsultaService consultaService;

    @WebMethod(operationName = "listarConsultasHospital")
    public List<Consulta> listarConsultas() {
        return consultaService.listarTodas();
    }

    @WebMethod(operationName = "consultarAgendamentoPorId")
    public Consulta consultarPorId(@WebParam(name = "idConsulta") Long id) {
        return consultaService.buscarPorId(id);
    }
}