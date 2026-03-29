package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTOResponse;
import com.freelancejobexchange.usersmanagement.users_management.DTO.UserResponse;
import com.freelancejobexchange.usersmanagement.users_management.MyEmailSender;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController
{
    static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final MyEmailSender emailSender = new MyEmailSender();

    public UserController(@Qualifier("myUserService") UserService userService)
    {
        this.userService = userService;
    }

    //************************************* ИЗМЕНЕНИЕ ИНФОРМАЦИИ В ПРОФИЛЕ ПОЛЬЗОВАТЕЛЯ *************************************//
    @PutMapping("/editUserLogin")
    public ResponseEntity<?> editUserLogin(@RequestBody String newLogin, Authentication authentication)
            throws UserNotFoundException
    {

        String login = userService.getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setLogin(newLogin);
        userService.saveUser(us);
        logger.info("User " + login + " has been edit login to " + us.getLogin());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editUserEmail")
    public ResponseEntity<?> editUserEmail(@RequestBody String newEmail, Authentication authentication)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setEmail(newEmail);
        userService.saveUser(us);
        logger.info("User " + login + " has been edit email to " + newEmail);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editUserPassword")
    public ResponseEntity<?> editUserPassword(@RequestBody String newPassword, Authentication authentication)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setPassword(newPassword);
        userService.saveUser(us);
        logger.info("User " + login + " has been edit password");
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editUserProfileDescription")
    public ResponseEntity<?> editUserProfileDescription(@RequestBody String description, Authentication authentication)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        us.setProfileDescription(description);
        userService.saveUser(us);
        logger.info("User " + login + " has been edit description to " + us.getProfileDescription());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //************************************* ПОЛУЧЕНИЕ ИНФОРМАЦИИ О ПОЛЬЗОВАТЕЛЕ(-ЯХ) *************************************//

    @GetMapping("/getMyProfileInfoIfConfirmed")
    public ResponseEntity<?> getMyId(Authentication authentication)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        if(us.getIsConfirmed() == false)
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        return new ResponseEntity<>(new UserDTOResponse(us.getId(), us.getLogin(), us.getRole().getRole(), us.getEmail()), HttpStatus.OK);
    }

    @GetMapping("/getLoginById")
    public ResponseEntity<?> getLoginById(@RequestParam UUID id)
            throws UserNotFoundException
    {
        User us = userService.getUserById(id);
        if (us == null)
            throw new UserNotFoundException();
        return new ResponseEntity<>(us.getLogin(), HttpStatus.OK);
    }

    @GetMapping("/getUserEmailById")
    public ResponseEntity<?> getUserEmailById(Authentication authentication, @RequestParam UUID id)
            throws UserNotFoundException
    {
        User us = userService.getUserById(id);
        if (us == null)
            throw new UserNotFoundException();
        return new ResponseEntity<>(us.getEmail(), HttpStatus.OK);
    }

    @GetMapping("/getUserByLogin")
    public UserResponse getUserWithoutDetails(@RequestParam String login)
            throws UserNotFoundException
    {
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        logger.info("Request getUserByLoginWithoutDetails " + login + " successfully completed");
        return new UserResponse(us);
    }

    @GetMapping("/getMyProfileDetails")
    public User getUserWithDetails(Authentication authentication)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        logger.info("Request /getMyProfileDetails " + login + " successfully completed");
        return us;
    }

    @PutMapping("/blockUser")
    public ResponseEntity<?> blockUser(Authentication authentication, @RequestBody String comment, @RequestParam String login) throws UserNotFoundException {
        String authorLogin = userService.getCurrentUserLogin(authentication);
        User authorUser = userService.getUserByLogin(authorLogin);
        if (authorUser == null)
            throw new UserNotFoundException();
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        emailSender.sendNotificationAboutBlockToUser(us.getEmail(), comment);
        us.setIsBlocked(true);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    private static final String ROLE_CUSTOMER = "CUSTOMER";
    private static final String ROLE_CONTRACTOR = "CONTRACTOR";

    @GetMapping("/getAllCustomers")
    public ResponseEntity<?> getAllCustomers()
    {
        List<UserResponse> resCustomers = new ArrayList<>();
        List<User> customers = userService.getUsersByRole(ROLE_CUSTOMER);
        if(customers.size() == 0)
        {
            logger.info("Request /getAllCustomers successfully completed with code 204");
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        for(User user : customers)
        {
            resCustomers.add(new UserResponse(user));
        }
        logger.info("Request /getAllCustomers successfully completed");
        return new ResponseEntity(resCustomers, HttpStatus.OK);
    }

    @GetMapping("/getAllContractors")
    public ResponseEntity<?> getAllContractors()
    {
        List<UserResponse> resContractors = new ArrayList<>();
        List<User> contractors = userService.getUsersByRole(ROLE_CONTRACTOR);
        if(contractors.size() == 0)
        {
            logger.info("Request /getAllContractors successfully completed with code 204");
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        for(User user : contractors)
        {
            resContractors.add(new UserResponse(user));
        }
        logger.info("Request /getAllContractors successfully completed");
        return new ResponseEntity(resContractors, HttpStatus.OK);
    }

    //************************************* EXCEPTIONS HANDLERS *************************************//

    @ExceptionHandler(UserNotFoundException.class)
    private ResponseEntity<?>  handleUserNotFoundException(UserNotFoundException ex)
    {
        logger.error("No such user found");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    private ResponseEntity<?>  handleUserNotFoundException(Exception ex)
    {
        logger.error("Something error");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
