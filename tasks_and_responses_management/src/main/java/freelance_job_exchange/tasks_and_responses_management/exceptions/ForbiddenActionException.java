package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class ForbiddenActionException extends Exception {
    public ForbiddenActionException() {
        super("Ошибка прав доступа");
    }
    public ForbiddenActionException(String message) {
        super(message);
    }
}
