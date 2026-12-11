package pt.ecommerce.ws.soap;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.service.LogisticaService;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
@WebService(
    serviceName = "LogisticaWS",
    portName = "LogisticaWSPort",
    targetNamespace = "http://ecommerce.pt"
)
public class LogisticaSOAPService {

    private static final Logger LOGGER = Logger.getLogger(LogisticaSOAPService.class.getName());

    @EJB
    private LogisticaService logisticaService;

    @WebMethod(operationName = "registarEntrega")
    public String registarEntrega(
            @WebParam(name = "codigoRastreio") String codigoRastreio,
            @WebParam(name = "recebidoPor") String recebidoPor) {

        if (codigoRastreio == null || codigoRastreio.trim().isEmpty()) {
            return "ERRO: O código de rastreio é obrigatório.";
        }
        if (recebidoPor == null || recebidoPor.trim().isEmpty()) {
            return "ERRO: O nome do recetor é obrigatório.";
        }

        try {
            logisticaService.concluirEntrega(codigoRastreio.trim(), recebidoPor.trim());
            LOGGER.info("Entrega registada via SOAP para o rastreio: " + codigoRastreio);
            return "SUCESSO: Entrega registada e encomenda concluída.";
        } catch (NegocioException e) {
            LOGGER.warning("Falha de negócio no SOAP registarEntrega: " + e.getMessage());
            return "ERRO: " + e.getMessage();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro interno no serviço SOAP LogisticaWS", e);
            return "ERRO: Falha interna ao processar o registo de entrega.";
        }
    }
}
