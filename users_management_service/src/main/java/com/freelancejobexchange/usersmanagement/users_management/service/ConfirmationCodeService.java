package com.freelancejobexchange.usersmanagement.users_management.service;


import com.freelancejobexchange.usersmanagement.users_management.entity.ConfirmationCode;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.repository.ConfirmationCodeRepository;
import com.freelancejobexchange.usersmanagement.users_management.utils.ConfirmationCodeTimeComparator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@AllArgsConstructor
@Service
public class ConfirmationCodeService
{
    private final ConfirmationCodeRepository confirmationCodeRepository;
    private final UserService userService;

    public ConfirmationCode generateRandomConfirmationCode(User user)
    {
        Random rand = new Random();
        String code = "";
        for (int i = 0; i <= 3; i++) {
            int value = rand.nextInt(9);
            code += value;
        }
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Moscow"));
        ConfirmationCode cc = new ConfirmationCode(null, user, code, now);
        return cc;
    }

    public void saveCode(ConfirmationCode confirmationCode)
    {
        confirmationCodeRepository.save(confirmationCode);
    }

    public String getActualCodeToEmail(User user)
    {
        List<ConfirmationCode> codes = new ArrayList<>();
        for(ConfirmationCode c : confirmationCodeRepository.findAll())
        {
            if(c.getUser().equals(user))
                codes.add(c);
        }
        Collections.sort(codes, new ConfirmationCodeTimeComparator());
        ConfirmationCode actualCode = codes.get(0);
        return actualCode.getCode();
    }
}
