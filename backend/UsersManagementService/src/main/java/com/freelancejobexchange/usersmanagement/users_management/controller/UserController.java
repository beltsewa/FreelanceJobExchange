package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserResponse;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")

public class UserController
{
    private final UserService userService;

    public UserController(@Qualifier("myUserService") UserService userService)
    {
        this.userService = userService;
    }


    //************************************* ТЕСТОВЫЙ ЗАПРОС НА ПОЛЧЕНИЕ ЛОГИНА ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ *************************************//
    @GetMapping(value = "/username")
    @ResponseBody
    public String currentUserName(Authentication authentication) {

        if (authentication != null)
            return authentication.getName();
        else
            return "";
    }


    //************************************* ИЗМЕНЕНИЕ ИНФОРМАЦИИ В ПРОФИЛЕ ПОЛЬЗОВАТЕЛЯ *************************************//
    @PutMapping("/editUserLogin")
    public ResponseEntity<?> editUserLogin(@RequestBody String newLogin, Authentication authentication)
            throws UserNotFoundException
    {
        String login = getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setLogin(newLogin);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editUserEmail")
    public ResponseEntity<?> editUserEmail(@RequestBody String newEmail, Authentication authentication)
            throws UserNotFoundException
    {
        String login = getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setEmail(newEmail);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editUserPassword")
    public ResponseEntity<?> editUserPassword(@RequestBody String newPassword, Authentication authentication)
            throws UserNotFoundException
    {
        String login = getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setPassword(newPassword);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editUserProfileDescription")
    public ResponseEntity<?> editUserProfileDescription(@RequestBody String description, Authentication authentication)
            throws UserNotFoundException
    {
        String login = getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setProfileDescription(description);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //************************************* ПОЛУЧЕНИЕ ИНФОРМАЦИИ О ПОЛЬЗОВАТЕЛЕ(-ЯХ) *************************************//
    @GetMapping("/getUserByLogin")
    public UserResponse getUserWithoutDetails(@RequestParam String login)
            throws UserNotFoundException
    {
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        return new UserResponse(us);
    }

    @GetMapping("/getUserByLoginDetail")
    public User getUserWithDetails(@RequestParam String login)
            throws UserNotFoundException
    {
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        return us;
    }

    @GetMapping("/getAllUsers")
    public ResponseEntity<?> getAllUsersResponse()
    {
        List<User> users = userService.getAllUsers();
        List<UserResponse> userResponses = new ArrayList<>();
        for (User user : users)
        {
            userResponses.add(new UserResponse(user));
        }
        if (userResponses.size() == 0)
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(userResponses, HttpStatus.OK);
    }


    @GetMapping("/getUserIdByLogin")
    public UUID getUserIdByLogin(@RequestParam String login)
    {
        return userService.getUserByLogin(login).getId();
    }

    private static final String ROLE_CUSTOMER = "CUSTOMER";
    private static final String ROLE_CONTRACTOR = "CONTRACTOR";

    @GetMapping("/getAllCustomers")
    public ResponseEntity<?> getAllCustomers()
    {
        List<UserResponse> resCustomers = new ArrayList<>();
        List<User> customers = userService.getUsersByRole(ROLE_CUSTOMER);
        if(customers.size() == 0)
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        for(User user : customers)
        {
            resCustomers.add(new UserResponse(user));
        }
        return new ResponseEntity(resCustomers, HttpStatus.OK);
    }

    @GetMapping("/getAllContractors")
    public ResponseEntity<?> getAllContractors()
    {
        List<UserResponse> resContractors = new ArrayList<>();
        List<User> contractors = userService.getUsersByRole(ROLE_CONTRACTOR);
        if(contractors.size() == 0)
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        for(User user : contractors)
        {
            resContractors.add(new UserResponse(user));
        }
        return new ResponseEntity(resContractors, HttpStatus.OK);
    }

    private String getCurrentUserLogin(Authentication authentication)
            throws UserNotFoundException
    {
        if (authentication != null)
            return authentication.getName();
        else
            throw new UserNotFoundException();
    }

    //************************************* EXCEPTIONS HANDLERS *************************************//

    @ExceptionHandler(UserNotFoundException.class)
    private ResponseEntity<?>  handleUserNotFoundException(UserNotFoundException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }
}
