package com.freelancejobexchange.usersmanagement.users_management.exceptions;

import com.freelancejobexchange.usersmanagement.users_management.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST, reason = "User already exists")
public class NotValidPasswordException extends Exception
{
    public NotValidPasswordException()
    {
        super("Not valid password");
    }
}
