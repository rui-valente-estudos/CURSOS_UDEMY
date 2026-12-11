package service;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.mail.Message;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.math.BigDecimal;

@Stateless
public class EmailNotificacaoService {

    @Resource(lookup = "java:jboss/mail/PagamentosMail")
    private Session mailSession;

    @Asynchronous
    public void enviarConfirmacao(String destinatario, String cliente, BigDecimal valor, String idempotencyKey) {
        if (destinatario == null || destinatario.trim().isEmpty()) return;

        try {
            Message message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress("no-reply@exemplo.pt"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject("Pagamento Confirmado - Ref: " + idempotencyKey.substring(0, 8));
            message.setText(String.format(
                    "Olá %s,\n\nO seu pagamento de %s € foi confirmado com sucesso.\nReferência: %s",
                    cliente, valor, idempotencyKey));
            Transport.send(message);
        } catch (Exception e) {
            System.err.println("[EMAIL ERRO] " + e.getMessage());
        }
    }
}
