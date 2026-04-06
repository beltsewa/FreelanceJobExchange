package freelance_job_exchange.tasks_and_responses_management.DTO;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class AppealFirstRequestDTO
{
    private String theme;
    private String description;
}
