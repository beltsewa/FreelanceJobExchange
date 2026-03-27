package com.freelancejobexchange.usersmanagement.users_management.exceptions;

public class InvalidEmailException extends Exception
{
    public InvalidEmailException()
    {
        super("Неверный формат почты");
    }
}
