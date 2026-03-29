package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.*;

import java.util.UUID;
@RequiredArgsConstructor
@Getter
@Setter
public class ResponseDTO
{
    private UUID appealId;
    private UUID taskId;
    private UUID authorId;
    private String comment;
}
