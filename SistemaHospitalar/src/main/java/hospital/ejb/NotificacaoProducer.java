package hospital.ejb;

import hospital.model.Consulta;
import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Queue;

@Stateless
public class NotificacaoProducer {

    @Inject
    private JMSContext context;

    @Resource(lookup = "java:/jms/queue/MinhaFila")
    private Queue queue;

    public void enviarAlertaConsulta(Consulta consulta) {
        String mensagem = String.format(
            "ALERTA_CONSULTA|ID:%d|MEDICO:%s (%s)|PACIENTE:%s (%s)|DATA:%s",
            consulta.getId(),
            consulta.getMedico().getNome(),
            consulta.getMedico().getEmail(),
            consulta.getPaciente().getNome(),
            consulta.getPaciente().getEmail(),
            consulta.getDataInicio().toString()
        );
        context.createProducer().send(queue, mensagem);
    }
}