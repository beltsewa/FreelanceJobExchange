package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class UnavaibleServerException extends Exception {
    public UnavaibleServerException() {
        super("Сервер недоступен");
    }
}
