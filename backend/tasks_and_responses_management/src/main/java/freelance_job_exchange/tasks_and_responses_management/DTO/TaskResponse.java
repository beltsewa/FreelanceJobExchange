package freelance_job_exchange.tasks_and_responses_management.DTO;

import freelance_job_exchange.tasks_and_responses_management.entity.Appeal;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.AppealStatus;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.TaskStatus;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class TaskResponse
{
    private UUID id;
    private String name;
    private String author;
    private String description;
    private Date publicationDate;
    private Double cost;
}
