package com.greensqa.generator.service;

import com.greensqa.common.config.EnvConfig;
import com.greensqa.generator.config.EmailConfig;
import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailServiceImpl implements IEmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final EnvConfig env;

    public EmailServiceImpl(EnvConfig env) {
        this.env = env;
    }

    @Override
    public void sendWithAttachment(Path attachment, String subject, String body) {
        if (!env.isEmailEnabled()) {
            log.info("EMAIL_ENABLED=false → no se envía correo");
            return;
        }
        if (env.getEmailUser().isBlank()
                || env.getEmailPassword().isBlank()
                || env.getEmailRecipient().isBlank()) {
            log.error("EMAIL_ENABLED=true pero falta configuración (EMAIL_USER / EMAIL_PASSWORD / "
                    + "EMAIL_RECIPIENT). No se envía correo. Recuerda: Gmail requiere una App Password.");
            return;
        }
        try {
            Session session = EmailConfig.session(env);
            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(env.getEmailUser()));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(env.getEmailRecipient()));
            msg.setSubject(subject, "UTF-8");

            MimeBodyPart text = new MimeBodyPart();
            text.setContent(body, "text/html; charset=UTF-8");

            MimeBodyPart file = new MimeBodyPart();
            FileDataSource src = new FileDataSource(attachment.toFile());
            file.setDataHandler(new DataHandler(src));
            file.setFileName(attachment.getFileName().toString());
            file.setDisposition(MimeBodyPart.ATTACHMENT);

            Multipart mp = new MimeMultipart();
            mp.addBodyPart(text);
            mp.addBodyPart(file);
            msg.setContent(mp);

            Transport.send(msg);
            log.info("Correo enviado a {} con adjunto {}", env.getEmailRecipient(), attachment.getFileName());
        } catch (MessagingException me) {
            log.error("Error enviando correo: {}", me.getMessage(), me);
        }
    }
}
