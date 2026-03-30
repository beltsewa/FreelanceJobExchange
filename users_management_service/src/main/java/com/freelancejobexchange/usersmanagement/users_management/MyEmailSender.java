package com.freelancejobexchange.usersmanagement.users_management;


import com.freelanceJobExchange.usersManagement.EmailSender;

public class MyEmailSender {
    private void sendNotification(String email, String theme, String text) {
        EmailSender es = new EmailSender();
        es.sendSimpleMessage(email, theme, text);
    }

    public void sendNotificationAboutBlockToUser(String email, String comment)
    {
        sendNotification(email, "Вы были заблокированы на площадке ProQuik", "Вы были заблокированы администратором площадки. Комментарий администратора: \"" + comment + "\"");
    }

    public void sendNotificationAboutUnblockToUser(String email, String comment)
    {
        sendNotification(email, "Вы были разблокированы на площадке ProQuik", "");
    }
}