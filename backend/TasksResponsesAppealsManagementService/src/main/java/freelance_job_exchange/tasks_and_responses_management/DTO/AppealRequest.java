package freelance_job_exchange.tasks_and_responses_management.DTO;

import freelance_job_exchange.tasks_and_responses_management.entity.statuses.AppealStatus;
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
public class AppealRequest
{
    private UUID author;
    private String theme;
    private String description;
}
