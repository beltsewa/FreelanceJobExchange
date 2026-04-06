package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.*;

import java.util.Date;
import java.util.UUID;
//@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TaskRequest
{
    private String name;
    private UUID author = null;
    private String description;
    private Double cost;

    public TaskRequest(String name, String description, double cost)
    {
        this.name = name;
        this.description = description;
        this.cost = cost;
    }
}
