package com.freelancejobexchange.usersmanagement.users_management.exceptions;

public class BlockedUserException extends Exception {
    public BlockedUserException() {
        super("Пользователь заблокирован");
    }
}
