package com.freelancejobexchange.usersmanagement.users_management.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "Role not found")
public class RoleNotFoundException extends Exception {
    public RoleNotFoundException() {
        super("Такой роли не найдено");
    }
}
