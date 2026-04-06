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
public class AppealResponse
{
    private UUID id;
    private String author;
    private String theme;
    private String description;
    private Date publicationDate;
}
