package com.freelancejobexchange.usersmanagement.users_management.service;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.model.Role;
import com.freelancejobexchange.usersmanagement.users_management.model.User;
import com.freelancejobexchange.usersmanagement.users_management.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
@Service("myUserService")
public class UserService implements UserDetailsService
{
    private final UserRepository userRepository;
    private final RoleService roleService;


    private final String MAIL_REGEX =
            "^\\w+([\\.-]?\\w+)*@\\w+([\\.-]?\\w+)*(\\.\\w{2,3})+$";

    public User addUser(User user) throws ExistsUserException, InvalidEmailException, CannotRegisterUserWithSuchRole, AlreadyExistsEmailException {
        if(user.getRole().getRole().equals("ADMIN"))
            throw new CannotRegisterUserWithSuchRole();
        //проверка уникальности логина пользователя
        if(getUserByLogin(user.getLogin()) == null)
        {
            if (getUserByEmail(user.getEmail()) != null)
                throw new AlreadyExistsEmailException();
            if (!user.getEmail().matches(MAIL_REGEX))
                throw new InvalidEmailException();
            else
            {
                //шифрование пароля в базе
                PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                String encryptedPassword = passwordEncoder.encode(user.getPassword());
                user.setPassword(encryptedPassword);
                userRepository.save(user);
            }
            return user;
        }
        else
            throw new ExistsUserException(user);
    }

    public List<User> getAllUsers()
    {
        return userRepository.findAll();
    }

    public User getUserByLogin(String login)
    {
        User resUser = null;
        for (User user : this.getAllUsers())
        {
            if (user.getLogin().equals(login))
            {
                resUser = user;
            }
        }
        return resUser;
    }

    public User getUserByEmail(String email)
    {
        User resUser = null;
        for (User user : this.getAllUsers())
        {
            if (user.getEmail().equals(email))
            {
                resUser = user;
            }
        }
        return resUser;
    }

    public User authUser(String login, String password)
            throws UserNotFoundException,
            NotValidPasswordException
    {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//        String encryptedPassword = passwordEncoder.encode(password);

        User us = this.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        boolean isMatches = passwordEncoder.matches(password, us.getPassword());
        if (!isMatches)
            throw new NotValidPasswordException();
        else
            return us;
    }

    public User ToUserWhenCreating(UserDTO userDTO) throws RoleNotFoundException {
        User resUser = new User();
        resUser.setLogin(userDTO.getLogin());
        resUser.setEmail(userDTO.getEmail());
        resUser.setPassword(userDTO.getPassword());
        resUser.setIsBlocked(false);
        resUser.setRegistrationDate(new Date());
        Role r = roleService.getByRoleName(userDTO.getRole());
        resUser.setRole(r);
        return resUser;
    }


    @Override
    public UserDetails loadUserByUsername(String s) throws UsernameNotFoundException {
        User user = getUserByLogin(s);
        if (user == null) {
            throw new UsernameNotFoundException("Could not find user");
        }

        return user;

    }

}
