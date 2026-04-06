package freelance_job_exchange.tasks_and_responses_management.exceptions;

public class CanNotCreateTaskResponseException extends Exception {
    public CanNotCreateTaskResponseException() {
        super("Id исполнителя и задания обязательно должны быть указаны при создании отклика на задание");
    }
}
