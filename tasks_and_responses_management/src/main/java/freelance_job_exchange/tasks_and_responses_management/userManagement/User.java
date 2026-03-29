package freelance_job_exchange.tasks_and_responses_management.userManagement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class User
{
    private UUID id;
    private String login;
    private String role;
    private String email;
}
