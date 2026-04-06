package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.UUID;
@Getter
@Setter
@RequiredArgsConstructor
public class AppealResponseRequest
{
    private UUID appealId;
    private String comment;
}
