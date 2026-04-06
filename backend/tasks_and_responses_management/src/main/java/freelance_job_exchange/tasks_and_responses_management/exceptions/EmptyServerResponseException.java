package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class EmptyServerResponseException extends Exception {
    public EmptyServerResponseException() {
        super("Запрос к стороннему сервису вернул пустой ответ");
    }
}
