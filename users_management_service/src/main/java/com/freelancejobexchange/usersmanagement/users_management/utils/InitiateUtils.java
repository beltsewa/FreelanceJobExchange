package com.freelancejobexchange.usersmanagement.users_management.utils;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.service.RoleService;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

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
//        roleService.tryToAddRole(new Role(null, "SERVER"));

        UserDTO user = new UserDTO("admin", "ADMIN", "admin@gmail.com", "admin123");
        if(userService.getUserByLogin(user.getLogin()) == null)
        {
            User us = userService.ToUserWhenCreating(user);
            us.setIsConfirmed(true);
            userService.addUser(us);

        }

        UserDTO user1 = new UserDTO("customer", "CUSTOMER", "customer@gmail.com", "customer123");
        if(userService.getUserByLogin(user1.getLogin()) == null)
        {
            User us1 = userService.ToUserWhenCreating(user1);
            us1.setIsConfirmed(true);
            userService.addUser(us1);

        }

        UserDTO user2 = new UserDTO("contractor", "CONTRACTOR", "contractor@gmail.com", "contractor123");
        if(userService.getUserByLogin(user2.getLogin()) == null)
        {
            User us2 = userService.ToUserWhenCreating(user2);
            us2.setIsConfirmed(true);
            userService.addUser(us2);

        }

//        UserDTO userServer = new UserDTO("server", "SERVER", "server@", "03$@p3b9ruh34jnjnyt76$V&%%^IUjhbw4kjref");
//        if(userService.getUserByLogin(userServer.getLogin()) == null)
//        {
//            User us = userService.ToUserWhenCreating(userServer);
//            us.setIsConfirmed(true);
//            userService.addUser(us);
//
//        }

    }
}