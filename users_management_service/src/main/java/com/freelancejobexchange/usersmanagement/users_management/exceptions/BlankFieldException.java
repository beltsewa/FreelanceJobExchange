package com.freelancejobexchange.usersmanagement.users_management.exceptions;

public class BlankFieldException extends Exception {
    public BlankFieldException() {
        super("Поле не может быть пустым");
    }
}
