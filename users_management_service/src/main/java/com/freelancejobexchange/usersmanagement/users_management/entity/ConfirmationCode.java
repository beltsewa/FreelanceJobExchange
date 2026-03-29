package com.freelancejobexchange.usersmanagement.users_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "ConfirmationCodes")
public class ConfirmationCode
{
    @Id
    @Column(name = "confirmation_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @ManyToOne
    @JoinColumn(name = "user", referencedColumnName = "user_id")
    private User user;
    @Column(name = "role", unique=true)
    private String code;
    @Column(name="date")
    private LocalDateTime timestamp;
}
