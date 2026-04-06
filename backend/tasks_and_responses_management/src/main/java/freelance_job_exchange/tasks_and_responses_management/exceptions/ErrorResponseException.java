package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class ErrorResponseException extends Exception {
    public ErrorResponseException() {
        super("Запрос был выполнен с ошибкой");
    }
    public ErrorResponseException(String message) {
        super(message);
    }
}
