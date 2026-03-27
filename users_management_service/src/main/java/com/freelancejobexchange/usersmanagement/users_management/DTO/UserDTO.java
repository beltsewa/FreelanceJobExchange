package com.freelancejobexchange.usersmanagement.users_management.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Date;
@AllArgsConstructor
@Builder
@Getter
@Setter
public class UserDTO
{
    @NotBlank(message = "Логин не может быть пустым полем или состоять только из пробелов.")
    private String login;
    @NotBlank(message = "Роль не может быть пустым полем или состоять только из пробелов.")
    private String role;
    @NotBlank(message = "Почта не может быть пустым полем или состоять только из пробелов.")
    private String email;
    @NotBlank(message = "Пароль не может быть пустым полем или состоять только из пробелов.")
    private String password;
}
