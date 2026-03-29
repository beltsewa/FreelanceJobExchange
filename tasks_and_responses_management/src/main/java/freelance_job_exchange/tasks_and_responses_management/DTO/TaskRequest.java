package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.*;

import java.util.Date;
import java.util.UUID;
//@AllArgsConstructor
@NoArgsConstructor
//@RequiredArgsConstructor
@Getter
@Setter
public class TaskRequest
{
    private String name;
    private UUID author = null;
    private String description;
    private Double cost;
}
