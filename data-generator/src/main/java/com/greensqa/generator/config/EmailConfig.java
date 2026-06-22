package com.greensqa.generator.config;

import com.greensqa.common.config.EnvConfig;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import java.util.Properties;

public final class EmailConfig {

    private EmailConfig() {}

    public static Session session(EnvConfig env) {
        Properties props = new Properties();
        props.put("mail.smtp.host", env.getEmailHost());
        props.put("mail.smtp.port", String.valueOf(env.getEmailPort()));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        return Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(env.getEmailUser(), env.getEmailPassword());
            }
        });
    }
}
