package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@RequiredArgsConstructor
public class TaskResponseRequest
{
    private UUID taskId;
    private String comment;
}

