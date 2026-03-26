package com.freelancejobexchange.usersmanagement.users_management;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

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
