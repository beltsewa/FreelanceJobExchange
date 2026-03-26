package freelance_job_exchange.tasks_and_responses_management.repository;

import freelance_job_exchange.tasks_and_responses_management.entity.Response;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ResponseRepository extends JpaRepository<Response, UUID> {
}
