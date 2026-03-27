package com.freelancejobexchange.usersmanagement.users_management.DTO;

import jakarta.validation.constraints.*;
import lombok.*;



@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JwtRequestLogIn
{
    @NotBlank(message = "Логин не может быть пустым полем или состоять только из пробелов.")
    @NonNull
    private String login;

    @NotBlank(message = "Пароль не может быть пустым полем или состоять только из пробелов.")
    @NotNull
    private String password;
}
