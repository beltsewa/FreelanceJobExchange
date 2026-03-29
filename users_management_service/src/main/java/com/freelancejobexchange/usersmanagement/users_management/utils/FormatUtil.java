package com.freelancejobexchange.usersmanagement.users_management.utils;

public class FormatUtil
{
    public static String deleteExtraWhitespaces(String rowString)
    {
        String resString = rowString;
        while(resString.indexOf("  ") > 0)
        {
            resString = resString.replace("  ", " ");
        }
        resString = resString.trim();
        return resString;
    }
    public static String deleteAllWhitespaces(String rowString)
    {
        String resString = rowString;
        while(resString.indexOf(" ") > 0)
        {
            resString = resString.replace(" ", "");
        }
        resString = resString.trim();
        return resString;
    }
}
