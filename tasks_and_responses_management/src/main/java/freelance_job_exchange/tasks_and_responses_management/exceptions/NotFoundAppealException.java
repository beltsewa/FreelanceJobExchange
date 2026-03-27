package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class NotFoundAppealException extends Exception {
    public NotFoundAppealException() {
        super("Обращение не найдено");
    }
}
