package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class NotFoundResponseException extends Exception {
    public NotFoundResponseException() {
        super("Ответ/отклик не найдено");
    }
}
