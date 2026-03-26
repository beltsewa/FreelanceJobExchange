package freelance_job_exchange.tasks_and_responses_management.entity;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.ResponseStatus;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "Responses")
public class Response implements Serializable
{
    @Id
    @Column(name = "response_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "appeal_id")
    private Appeal appeal;

    @Column(name = "task_id")
    private Task task;

    @Column(name = "contractor_id")
    private UUID authorId;

    @Column(name = "publication_date")
    private Date publicationDate;

    @Column(name = "comment")
    private String comment;

    @Column(name = "status")
    private ResponseStatus status;
}
