package pt.ecommerce.service;

import pt.ecommerce.model.Encomenda;
import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.mail.Message;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());

    @Resource(lookup = "java:jboss/mail/EcommerceMailSession")
    private Session mailSession;

    public void enviarConfirmacaoEncomenda(Encomenda enc) {
        if (enc == null || enc.getCliente() == null || enc.getCliente().getEmail() == null) {
            LOGGER.warning("Não foi possível enviar e-mail: dados do cliente ausentes.");
            return;
        }

        try {
            MimeMessage message = new MimeMessage(mailSession);
            
            // Obtém o remetente configurado na mail-session do WildFly ou usa um padrão
            String remetente = mailSession.getProperty("mail.smtp.user");
            if (remetente == null || remetente.trim().isEmpty()) {
                remetente = "noreply@loja.pt";
            }

            message.setFrom(new InternetAddress(remetente));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(enc.getCliente().getEmail()));
            message.setSubject("Confirmação da Encomenda " + enc.getCodigoEncomenda(), "UTF-8");

            String numFatura = (enc.getFatura() != null) ? enc.getFatura().getNumeroFatura() : "Em processamento";

            String corpo = String.format(
                "Olá %s,\n\n" +
                "A sua encomenda %s no valor total de %s € foi registada e paga com sucesso.\n" +
                "Fatura associada: %s\n" +
                "Morada de entrega: %s\n\n" +
                "Receberá uma nova notificação assim que o envio for expedido.\n\n" +
                "Com os melhores cumprimentos,\nEquipa E-Commerce",
                enc.getCliente().getNome(),
                enc.getCodigoEncomenda(),
                enc.getValorTotal().toString(),
                numFatura,
                enc.getMoradaEntrega()
            );

            message.setText(corpo, "UTF-8");
            Transport.send(message);

            LOGGER.info("E-mail de confirmação enviado com sucesso para: " + enc.getCliente().getEmail());

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Falha ao enviar e-mail da encomenda " + enc.getCodigoEncomenda(), e);
            throw new RuntimeException("Erro no envio de e-mail via JavaMail: " + e.getMessage(), e);
        }
    }
}
