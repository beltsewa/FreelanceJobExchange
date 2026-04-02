package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ResponseTaskDTO
{
    private UUID id;
    private TaskResponse task;
    private UUID authorId;
    private String comment;
}
