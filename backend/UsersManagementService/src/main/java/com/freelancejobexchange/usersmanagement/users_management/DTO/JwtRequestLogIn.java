package com.freelancejobexchange.usersmanagement.users_management.DTO;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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
