package freelance_job_exchange.tasks_and_responses_management;

import com.freelanceJobExchange.usersManagement.EmailSender;
import freelance_job_exchange.tasks_and_responses_management.DTO.AppealResponse;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseAppealDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseTaskDTO;
import freelance_job_exchange.tasks_and_responses_management.entity.Response;

public class MyEmailSender
{
    private void sendNotification(String email, String theme, String text)
    {
        EmailSender es = new EmailSender();
        es.sendSimpleMessage(email, theme, text);
    }

    public void sendMessageAboutBlockTask(String email)
    {
        sendNotification(email, "Ваше задание было заблокировано", "Ваше задание, размещённое на площадке ProQuik было заблокировано администратором. Вы можете написать обращение по данному вопросу в случае несогласия с блокировкой");
    }

    public void sendMessageAboutNewResponseToTask(String email, ResponseTaskDTO response, String contractorName)
    {
        sendNotification(email, "На ваше задание \"" + response.getTask().getName() + "\" откликнулся исполнитель!", "Исполнитель " + contractorName + " готов выполнить задание. С подробностями можете ознакомиться на сайте");
    }

    public void sendMessageAboutNewResponseToAppeal(String email, ResponseAppealDTO response)
    {
        sendNotification(email, "На ваше обращение \"" + response.getAppeal().getTheme() + "\" пришел ответ от администратора!", response.getComment());
    }
}
