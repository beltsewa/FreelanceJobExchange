package com.freelancejobexchange.usersmanagement.users_management.utils;

import com.freelancejobexchange.usersmanagement.users_management.entity.ConfirmationCode;

import java.util.Comparator;

public class ConfirmationCodeTimeComparator implements Comparator<ConfirmationCode> {


    @Override
    public int compare(ConfirmationCode o1, ConfirmationCode o2) {
        if(o1.getTimestamp().isAfter(o2.getTimestamp()))
            return -11;
        if(o1.getTimestamp().isBefore(o2.getTimestamp()))
            return 1;
        else
            return 0;
    }
}