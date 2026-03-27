package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TaskRequest
{
    private String name;
    private UUID author;
    private String description;
    private Double cost;
}
