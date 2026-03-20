package com.freelancejobexchange.usersmanagement.users_management.exceptions;

public class AlreadyExistsEmailException extends Exception {
    public AlreadyExistsEmailException() {
        super("Пользовтаель с таким email уже существует");
    }
}
