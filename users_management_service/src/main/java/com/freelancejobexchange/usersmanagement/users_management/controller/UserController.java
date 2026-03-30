package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTOResponse;
import com.freelancejobexchange.usersmanagement.users_management.DTO.UserResponse;
import com.freelancejobexchange.usersmanagement.users_management.MyEmailSender;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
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
    @Operation(summary = "Изменение логина", description = "Тело запроса - логин. Требуется авторизация")
    @PutMapping("/editUserLogin")
    public ResponseEntity<?> editUserLogin(@RequestBody String newLogin, Authentication authentication)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        author.setLogin(newLogin);
        userService.saveUser(author);
        logger.info("User " + author.getLogin() + " has been edit login to " + newLogin);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Изменение почты", description = "Тело запроса - почта. Требуется авторизация. При изменении почты слетает подтвеждённость аккаунта и его снова нужно подтверждать")
    @PutMapping("/editUserEmail")
    public ResponseEntity<?> editUserEmail(@RequestBody String newEmail, Authentication authentication)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        author.setEmail(newEmail);
        author.setIsConfirmed(false);
        userService.saveUser(author);
        logger.info("User " + author.getLogin() + " has been edit email to " + newEmail);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Изменение пароля", description = "Тело запроса - пароль. Требуется авторизация")
    @PutMapping("/editUserPassword")
    public ResponseEntity<?> editUserPassword(@RequestBody String newPassword, Authentication authentication)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        author.setPassword(newPassword);
        userService.saveUserWithNewPassword(author);
        logger.info("User " + author.getLogin() + " has been edit password");
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Изменение описания профиля", description = "Тело запроса - описание профиля. Требуется авторизация")
    @PutMapping("/editUserProfileDescription")
    public ResponseEntity<?> editUserProfileDescription(@RequestBody String description, Authentication authentication)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        author.setProfileDescription(description);
        userService.saveUser(author);
        logger.info("User " + author.getLogin() + " has been edit description to " + author.getProfileDescription());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //************************************* ПОЛУЧЕНИЕ ИНФОРМАЦИИ О ПОЛЬЗОВАТЕЛЕ(-ЯХ) *************************************//

    @Operation(summary = "Поулчение информации о пользователе без деталей если его аккаунт подтверждён", description = "Требуется атворизация. Используется для связи сервисов")
    @GetMapping("/getMyProfileInfoIfConfirmed")
    public ResponseEntity<?> getMyId(Authentication authentication)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        if(author.getIsConfirmed() == false)
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        return new ResponseEntity<>(new UserDTOResponse(author.getId(), author.getLogin(), author.getRole().getRole(), author.getEmail()), HttpStatus.OK);
    }

    @Operation(summary = "Поулчение логина пользователя по его id", description = "Параметр - id. Используется для связи сервисов")
    @GetMapping("/getLoginById")
    public ResponseEntity<?> getLoginById(@RequestParam UUID id)
            throws UserNotFoundException
    {
        User us = userService.getUserById(id);
        if (us == null)
            throw new UserNotFoundException();
        return new ResponseEntity<>(us.getLogin(), HttpStatus.OK);
    }

    @Operation(summary = "Поулчение почты пользователя по его id", description = "Параметр - id. Используется для связи сервисов")
    @GetMapping("/getUserEmailById")
    public ResponseEntity<?> getUserEmailById(Authentication authentication, @RequestParam UUID id)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        User us = userService.getUserById(id);
        if (us == null)
            throw new UserNotFoundException();
        return new ResponseEntity<>(us.getEmail(), HttpStatus.OK);
    }

    @Operation(summary = "Полулчение пользователя без деталей по логину", description = "Параметр - логин")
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

    @Operation(summary = "Получение деталей профиля текущего пользоватлея", description = "Требуется авторизация аккаунтом")
    @GetMapping("/getMyProfileDetails")
    public User getUserWithDetails(Authentication authentication)
            throws UserNotFoundException
    {
        User author = userService.getCurrentUser(authentication);
        logger.info("Request /getMyProfileDetails " + author.getLogin() + " successfully completed");
        return author;
    }

    @Operation(summary = "Блокировка пользователя", description = "Требуется аккаунт с ролью ADMIN")
    @PutMapping("/blockUser")
    public ResponseEntity<?> blockUser(Authentication authentication, @RequestBody String comment, @RequestParam String login) throws UserNotFoundException {
        User author = userService.getCurrentUser(authentication);
        if(!author.getRole().getRole().equals("ADMIN"))
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        emailSender.sendNotificationAboutBlockToUser(us.getEmail(), comment);
        us.setIsBlocked(true);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Разблокировка пользователя", description = "Требуется аккаунт с ролью ADMIN")
    @PutMapping("/unblockUser")
    public ResponseEntity<?> unblockUser(Authentication authentication, @RequestBody String comment, @RequestParam String login) throws UserNotFoundException {
        User author = userService.getCurrentUser(authentication);
        if(!author.getRole().getRole().equals("ADMIN"))
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        emailSender.sendNotificationAboutUnblockToUser(us.getEmail(), comment);
        us.setIsBlocked(false);
        userService.saveUser(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    private static final String ROLE_CUSTOMER = "CUSTOMER";
    private static final String ROLE_CONTRACTOR = "CONTRACTOR";

    @Operation(summary = "Получение всех заказчиков", description = "Доступно для всех пользователей")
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

    @Operation(summary = "Получение всех исполнителей", description = "Доступно для всех пользователей")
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
