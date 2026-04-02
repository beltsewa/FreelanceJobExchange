package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class EmailSendErrorException extends Exception {
    public EmailSendErrorException(String message) {
        super("Ошибка отправки email: " + message);
    }
}
