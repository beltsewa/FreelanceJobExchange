package com.freelancejobexchange.usersmanagement.users_management.exceptions;

import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST, reason = "User already exists")
public class ExistsUserException extends Exception
{
    public ExistsUserException(User user)
    {
        super("Пользователь " + user.getLogin() + " уже существует");
    }
}
