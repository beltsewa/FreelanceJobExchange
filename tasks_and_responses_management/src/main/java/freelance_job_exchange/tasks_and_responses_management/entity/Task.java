package freelance_job_exchange.tasks_and_responses_management.entity;

import freelance_job_exchange.tasks_and_responses_management.entity.statuses.TaskStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "Tasks")
public class Task implements Serializable
{
    @Id
    @Column(name = "task_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "publication_date")
    private Date publicationDate;

    @Column(name = "status")
    private TaskStatus status;

    @Column(name = "is_blocked")
    private Boolean isBlocked;

    @Column(name = "cost")
    private Double cost;
}
