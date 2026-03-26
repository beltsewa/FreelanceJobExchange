package freelance_job_exchange.tasks_and_responses_management.entity;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.AppealStatus;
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
@Table(name = "Appeals")
public class Appeal implements Serializable
{
    @Id
    @Column(name = "appeal_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "author_id")
    private UUID author;

    @Column(name = "theme")
    private String theme;

    @Column(name = "description")
    private String description;

    @Column(name = "publication_date")
    private Date publicationDate;

    @Column(name = "status")
    private AppealStatus status;
}
