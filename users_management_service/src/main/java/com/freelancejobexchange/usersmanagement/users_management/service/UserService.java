package com.freelancejobexchange.usersmanagement.users_management.service;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service("myUserService")
public class UserService implements UserDetailsService
{
    static final Logger logger = LoggerFactory.getLogger(UserService.class);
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
                return saveUser(user);
            }


        }
        else
        {
            logger.error("User " + user.getLogin() + " already exists");
            throw new ExistsUserException(user);
        }
    }

    public User saveUser(User user)
    {
        logger.info("User " + user.getLogin() + " successfully saved");
        userRepository.save(user);
        return user;
    }

    public User saveUserWithNewPassword(User user)
    {
        logger.info("User " + user.getLogin() + " successfully saved");
        //шифрование пароля в базе
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String encryptedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encryptedPassword);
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
            if(user.getRole().getRole().equals(role))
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

    public User getCurrentUser(Authentication authentication)
            throws UserNotFoundException
    {
        if (authentication != null)
        {
            User user = getUserById(UUID.fromString(authentication.getName()));
            if (user == null)
                throw new UserNotFoundException();
            return user;
        }
        else
            throw new UserNotFoundException();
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

    public User getUserById(UUID id)
    {
        User us = null;
        for(User u : getAllUsers())
        {
            if(u.getId().equals(id))
                us = u;
        }
        return us;
    }

    public User authUser(String login, String password)
            throws UserNotFoundException,
            NotValidPasswordException, BlockedUserException
    {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        User us = this.getUserByLogin(login);
        if (us == null)
        {
            logger.error("User " + login + " not found");
            throw new UserNotFoundException();
        }
        if(us.getIsBlocked() == true)
        {
            logger.error("User " + login + " is blocked");
            throw new BlockedUserException();
        }
        boolean isMatches = passwordEncoder.matches(password, us.getPassword());
        if (!isMatches)
        {
            logger.info("Invalid password to user " + login + " entered");
            throw new NotValidPasswordException();
        }
        else
        {
            logger.info(us.getLogin() + " successfully authentificated");
            return us;
        }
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
        resUser.setIsConfirmed(false);
        Role r = roleService.getByRoleName(userDTO.getRole());
        resUser.setRole(r);
        return resUser;
    }

    @Override
    public UserDetails loadUserByUsername(String s)
            throws UsernameNotFoundException
    {
        User user = getUserById(UUID.fromString(s));
        if (user == null) {
            logger.error("User not found");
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
        {
            logger.error("Blank fields in request");
            throw new BlankFieldException();
        }

    }
}
