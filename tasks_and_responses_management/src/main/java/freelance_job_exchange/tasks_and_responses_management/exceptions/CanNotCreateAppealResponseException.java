package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class CanNotCreateAppealResponseException extends Exception {
    public CanNotCreateAppealResponseException() {
        super("Id обращения обязательно должно быть указано при создании отклика на обращение");
    }
}
