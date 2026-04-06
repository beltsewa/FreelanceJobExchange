package com.freelanceJobExchange.usersManagement;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public class EmailSender
{
    private static Session session;
    private final String senderUsername = "b.beltsewa@yandex.ru";
    private final String password = "wpcqkgtknamwuepn";

    public EmailSender()
    {
        String host = "smtp.yandex.com";
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", "465");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.quitwait", "false");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.debug", "true");

        session = Session.getDefaultInstance(props,
                new javax.mail.Authenticator()
                {
                    protected PasswordAuthentication getPasswordAuthentication()
                    { return new PasswordAuthentication(senderUsername,password);	}
                });
    }

    public Boolean sendSimpleMessage(String recipient, String theme, String message)
    {
        try {

            Message mail = new MimeMessage(session);
            mail.setFrom(new InternetAddress(senderUsername));
            mail.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(recipient));
            mail.setSubject(theme);
            mail.setText(message);

            Transport.send(mail);
            return true;

        }
        catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean sendSimpleMessage(Set<String> recipients, String theme, String message)
    {
        try {

            Message mail = new MimeMessage(session);
            mail.setFrom(new InternetAddress(senderUsername));
            String addresses = "";
            Integer count = 0;
            for (String recipient : recipients)
            {
                addresses = addresses.concat(recipient);
                if(count < recipients.size()-1)
                {
                    addresses = addresses.concat(",");
                }
                count++;

            }
            mail.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(addresses));
            mail.setSubject(theme);
            mail.setText(message);

            Transport.send(mail);
            return true;
        }
        catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean sendHtml(Set<String> recipients, String theme, String htmlMessage)
    {
        try
        {
            Message mail = new MimeMessage(session);
            mail.setFrom(new InternetAddress(senderUsername));
            String addresses = "";
            Integer count = 0;
            for (String recipient : recipients)
            {
                addresses = addresses.concat(recipient);
                if(count < recipients.size()-1)
                {
                    addresses = addresses.concat(",");
                }
                count++;

            }
            mail.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(addresses));

            mail.setSubject(theme);

            Multipart mp = new MimeMultipart();
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(htmlMessage, "text/html");
            mp.addBodyPart(htmlPart);
            mail.setContent(mp);

            Transport.send(mail);
            return true;
    }
    catch (MessagingException e) {
        throw new RuntimeException(e);
    }
    }
}
