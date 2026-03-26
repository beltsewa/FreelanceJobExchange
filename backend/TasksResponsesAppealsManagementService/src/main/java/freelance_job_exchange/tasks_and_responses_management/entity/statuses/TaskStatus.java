package freelance_job_exchange.tasks_and_responses_management.entity.statuses;

public enum TaskStatus
{
    SEARCHING_CONTRACTORS, //публично открыто
    CLOSED, //закрыто (выполнено либо снято с публикации)
    DRAFT //в черновиках автора, не видно никому кроме него
}
