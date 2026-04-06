package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class CanNotCloseResponseException extends Exception {
    public CanNotCloseResponseException() {
        super("Невозможно закрыть/отменить отклик");
    }
}
