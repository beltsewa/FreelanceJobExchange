package com.freelancejobexchange.usersmanagement.users_management.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "User not found")
public class UserNotFoundException extends Exception {
    public UserNotFoundException()
    {
        super("Пользователь не найден");
    }
}
