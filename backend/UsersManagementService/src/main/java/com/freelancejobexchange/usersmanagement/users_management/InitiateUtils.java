package com.freelancejobexchange.usersmanagement.users_management;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.service.RoleService;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.UUID;

@AllArgsConstructor
@Service
public class InitiateUtils implements CommandLineRunner {

    private final RoleService roleService;
    private final UserService userService;

    @Override
    public void run(String... args) throws Exception
    {
        roleService.tryToAddRole(new Role(null, "CUSTOMER"));
        roleService.tryToAddRole(new Role(null, "ADMIN"));
        roleService.tryToAddRole(new Role(null, "CONTRACTOR"));

        UserDTO user = new UserDTO("admin", "ADMIN", "admin@gmail.com", "123admin");
        if(userService.getUserByLogin(user.getLogin()) == null)
        {
            User us = userService.ToUserWhenCreating(user);
            userService.addUser(us);

        }

    }
}