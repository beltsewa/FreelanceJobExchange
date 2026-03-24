package com.freelancejobexchange.usersmanagement.users_management.DTO;

import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Builder
@Getter
@Setter
public class UserResponse
{
    public UserResponse(User user)
    {
        this.login = user.getLogin();
        this.email = user.getEmail();
        this.role = user.getRole().getRole();
        this.profileDescription = user.getProfileDescription();
    }
    private String profileDescription;
    private String login;
    private String role;
    private String email;
}
