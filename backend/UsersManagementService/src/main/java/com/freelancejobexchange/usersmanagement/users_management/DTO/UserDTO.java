package com.freelancejobexchange.usersmanagement.users_management.DTO;

import com.freelancejobexchange.usersmanagement.users_management.model.User;
import lombok.*;

import java.util.Date;
@AllArgsConstructor
@Builder
@Getter
@Setter
public class UserDTO
{
    private String login;
    private String role;
    private String email;
    private String password;
}
