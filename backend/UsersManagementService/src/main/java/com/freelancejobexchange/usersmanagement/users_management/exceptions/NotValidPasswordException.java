package com.freelancejobexchange.usersmanagement.users_management.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST, reason = "User already exists")
public class NotValidPasswordException extends Exception
{
    public NotValidPasswordException()
    {
        super("Неверный пароль");
    }
}
