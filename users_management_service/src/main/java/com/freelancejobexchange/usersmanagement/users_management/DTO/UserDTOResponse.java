package com.freelancejobexchange.usersmanagement.users_management.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserDTOResponse {
    private UUID id;
    private String login;
    private String role;
    private String email;
}
