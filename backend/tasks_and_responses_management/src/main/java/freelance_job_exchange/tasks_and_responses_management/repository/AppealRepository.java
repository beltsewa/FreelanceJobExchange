package freelance_job_exchange.tasks_and_responses_management.repository;

import freelance_job_exchange.tasks_and_responses_management.entity.Appeal;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AppealRepository extends JpaRepository<Appeal, UUID>{
}
