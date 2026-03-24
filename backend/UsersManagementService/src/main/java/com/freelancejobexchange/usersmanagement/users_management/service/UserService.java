package com.freelancejobexchange.usersmanagement.users_management.service;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    public User addUser(User user)
            throws ExistsUserException,
            InvalidEmailException,
            CannotRegisterUserWithSuchRole,
            AlreadyExistsEmailException,
            BlankFieldException {
        checkFields(user.getLogin(), user.getPassword(), user.getRole().getRole(), user.getEmail());
        if(user.getRole().getRole().toUpperCase().equals("ADMIN"))
            throw new CannotRegisterUserWithSuchRole();
        //проверка уникальности логина пользователя
        String login = user.getLogin();
        //Если не существует пользователя с таким логином
        if(getUserByLogin(login) == null)
        {
            //если существует пользователя  стакой почтой
            String email = user.getEmail();
            if (getUserByEmail(email) != null)
                throw new AlreadyExistsEmailException();
            //если формат почты не соответсвует валидному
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

    public User saveUser(User user)
    {
        userRepository.save(user);
        return user;
    }

    public List<User> getAllUsers()
    {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(String role)
    {
        List<User> customers = new ArrayList<>();
        for (User user : getAllUsers())
        {
            if(user.getRole().getRole().equals(role)
                    //&& !user.getIsBlocked()
            )
                customers.add(user);
        }
        return customers;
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
            NotValidPasswordException, BlockedUserException
    {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        User us = this.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        if(us.getIsBlocked() == true)
            throw new BlockedUserException();
        boolean isMatches = passwordEncoder.matches(password, us.getPassword());
        if (!isMatches)
            throw new NotValidPasswordException();
        else
            return us;
    }

    public User ToUserWhenCreating(UserDTO userDTO)
            throws RoleNotFoundException,
            BlankFieldException
    {
        checkFields(userDTO.getLogin(), userDTO.getPassword(), userDTO.getRole(), userDTO.getEmail());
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
    public UserDetails loadUserByUsername(String s)
            throws UsernameNotFoundException
    {
        User user = getUserByLogin(s);
        if (user == null) {
            throw new UsernameNotFoundException("Пользователь не найден");
        }
        return user;
    }

    private void checkFields(String login, String password, String role, String email)
            throws BlankFieldException
    {
        if(login == null || login.trim().equals("") ||
                email == null || email.trim().equals("") ||
                role == null || role.trim().equals("") ||
                password == null || password.trim().equals(""))
            throw new BlankFieldException();
    }
}
