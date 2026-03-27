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
public class ResponseDTO
{
    private UUID appealId;
    private UUID taskId;
    private UUID authorId;
    private String comment;
}
