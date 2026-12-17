package gestao.jms;


import javax.annotation.Resource;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.faces.push.Push;
import javax.faces.push.PushContext;
import javax.inject.Inject;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import gestao.model.Cliente;
import gestao.model.Notificacao;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup",  propertyValue = "java:/jms/queue/MinhaFila"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue")
})
public class ClienteNotificacaoMDB implements MessageListener {

    @PersistenceContext(unitName = "GestaoPU")
    private EntityManager em;

    @Resource(lookup = "java:jboss/mail/EcommerceMailSession")
    private Session mailSession;
    
    // Canal WebSocket do JSF 2.3
    @Inject
    @Push(channel = "notificacoesChannel")
    private PushContext pushContext;
    
    @Inject
    private NotificacaoBuffer notificacaoBuffer;

    @Override
    public void onMessage(Message message) {
        try {
            Cliente cliente = message.getBody(Cliente.class);

            // 1. Criar Notificação interna para os Funcionários na Base de Dados
            Notificacao notif = new Notificacao();
            notif.setMensagem("Novo cliente registado: " + cliente.getNome() + " (" + cliente.getEmail() + ")");
            em.persist(notif);
            em.flush();
            
            // 2. Enviar E-mail de Boas-Vindas ao Cliente
            enviarEmailCliente(cliente);
            
            // Guarda em Buffer as notificações
            notificacaoBuffer.adicionar("Novo cliente criado: " + cliente.getNome() + " (" + cliente.getEmail() + ")");
            
            // 3. Notificar os Funcionários instantaneamente via WebSocket                        
            pushContext.send("novaNotificacao");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void enviarEmailCliente(Cliente cliente) {
        try {
            MimeMessage msg = new MimeMessage(mailSession);
            msg.setFrom(new InternetAddress("rui8valente@gmail.com"));
            msg.setRecipients(javax.mail.Message.RecipientType.TO, InternetAddress.parse(cliente.getEmail()));
            msg.setSubject("Bem-vindo à Nossa Plataforma!");
            msg.setText("Olá " + cliente.getNome() + ",\n\nO seu registo foi efetuado com sucesso pelo nosso Administrador.\n\nCumprimentos.");
            Transport.send(msg);
        } catch (Exception e) {
            System.err.println("Erro ao enviar e-mail: " + e.getMessage());
        }
    }
}
