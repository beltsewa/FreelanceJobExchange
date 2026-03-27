package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class NotFoundTaskException extends Exception {
    public NotFoundTaskException() {
        super("Задание не найдено");
    }
}
