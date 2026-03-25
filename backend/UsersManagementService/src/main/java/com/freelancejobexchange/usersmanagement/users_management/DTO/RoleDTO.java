package com.freelancejobexchange.usersmanagement.users_management.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//import javax.validation.constraints.NotBlank;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoleDTO
{
//    @NotBlank(message = "Роль не может быть пустым полем или состоять только из пробелов.")
    private String role;
}
