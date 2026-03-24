package com.freelancejobexchange.usersmanagement.users_management.DTO;

import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Builder
@Getter
@Setter
@Schema(description = "Сущность пользователя")
public class UserResponse
{
    public UserResponse(User user)
    {
        this.login = user.getLogin();
        this.email = user.getEmail();
        this.role = user.getRole().getRole();
        this.profileDescription = user.getProfileDescription();
    }
    @Schema(description = "Описание профиля пользователя")
    private String profileDescription;
    @Schema(description = "Логин пользователя")
    private String login;
    @Schema(description = "Роль пользователя", example = "CUSTOMER")
    private String role;
    @Schema(description = "Email пользователя", example = "testEmail@gmail.com")
    private String email;
}
