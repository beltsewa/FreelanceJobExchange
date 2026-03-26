package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class InvalidResponseException extends Exception {
    public InvalidResponseException() {
        super("Невозможно создать такой отклик");
    }
}
