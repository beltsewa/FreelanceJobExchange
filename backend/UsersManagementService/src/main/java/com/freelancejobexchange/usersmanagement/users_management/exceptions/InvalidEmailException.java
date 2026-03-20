package com.freelancejobexchange.usersmanagement.users_management.exceptions;

import com.freelancejobexchange.usersmanagement.users_management.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class InvalidEmailException extends Exception
{
    public InvalidEmailException()
    {
        super("Invalid email format");
    }
}
