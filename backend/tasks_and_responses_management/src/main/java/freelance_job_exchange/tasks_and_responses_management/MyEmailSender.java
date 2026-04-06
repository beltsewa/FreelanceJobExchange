package freelance_job_exchange.tasks_and_responses_management;

import com.freelanceJobExchange.usersManagement.EmailSender;
import freelance_job_exchange.tasks_and_responses_management.DTO.AppealResponse;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseAppealDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseTaskDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.TaskResponse;
import freelance_job_exchange.tasks_and_responses_management.entity.Response;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmailSendErrorException;

public class MyEmailSender
{
    private void sendNotification(String email, String theme, String text) throws EmailSendErrorException {
        try
        {
            EmailSender es = new EmailSender();
            es.sendSimpleMessage(email, theme, text);
        } catch (Exception e) {
            throw new EmailSendErrorException(e.getMessage());
        }
    }

    public void sendMessageAboutBlockTask(String email) throws EmailSendErrorException {
        sendNotification(email, "Ваше задание было заблокировано", "Ваше задание, размещённое на площадке ProQuik было заблокировано администратором. Вы можете написать обращение по данному вопросу в случае несогласия с блокировкой");
    }

    public void sendMessageAboutNewResponseToTask(String email, ResponseTaskDTO response, String contractorName) throws EmailSendErrorException {
        sendNotification(email, "На ваше задание \"" + response.getTask().getName() + "\" откликнулся исполнитель!", "Исполнитель " + contractorName + " готов выполнить задание. С подробностями можете ознакомиться на сайте");
    }

    public void sendMessageAboutNewResponseToAppeal(String email, ResponseAppealDTO response) throws EmailSendErrorException {
        sendNotification(email, "На ваше обращение \"" + response.getAppeal().getTheme() + "\" пришел ответ от администратора!", response.getComment());
    }

    public void sendMessageAboutMarkingTaskResponseAsDone(String email, String taskName, String customerLogin) throws EmailSendErrorException {
        sendNotification(email, "Заказчик отметил ваш отклик выполненным! Договоритесь об оплате", "Заказчик " + customerLogin + " отметил ваш отклик на задание \"" + taskName + "\" как выполненный");
    }

    public void sendMessageAboutMarkingTaskResponseAsCancel(String email, String taskName, String customerLogin) throws EmailSendErrorException {
        sendNotification(email, "Заказчик отклонил ваш отклик.", "Заказчик " + customerLogin + " отклонил ваш отклик на задание \"" + taskName + "\"");
    }
}
