package com.freelancejobexchange.usersmanagement.users_management.exceptions;

public class CannotRegisterUserWithSuchRole extends Exception {
    public CannotRegisterUserWithSuchRole() {
        super("Невозможно зарегистрировать пользователя с такой ролью");
    }
}
