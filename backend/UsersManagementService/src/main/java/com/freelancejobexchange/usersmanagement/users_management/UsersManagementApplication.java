package com.freelancejobexchange.usersmanagement.users_management;

import com.freelancejobexchange.usersmanagement.users_management.DTO.RoleDTO;
import com.freelancejobexchange.usersmanagement.users_management.controller.RoleController;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.repository.RoleRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.UUID;

@SpringBootApplication
@AllArgsConstructor
public class UsersManagementApplication
{
    static final Logger logger =
            LoggerFactory.getLogger(UsersManagementApplication.class);

    public static void main(String[] args)
    {
        SpringApplication.run(UsersManagementApplication.class, args);
        logger.info("Application started");
    }
}
