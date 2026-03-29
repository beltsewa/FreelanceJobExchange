package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelanceJobExchange.usersManagement.EmailSender;
import com.freelancejobexchange.usersmanagement.users_management.DTO.JwtRequestLogIn;
import com.freelancejobexchange.usersmanagement.users_management.DTO.JwtResponse;
import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.config.JwtTokenUtil;
import com.freelancejobexchange.usersmanagement.users_management.entity.ConfirmationCode;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.entity.User;
import com.freelancejobexchange.usersmanagement.users_management.service.ConfirmationCodeService;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import com.freelancejobexchange.usersmanagement.users_management.utils.FormatUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authentification")
public class AuthController
{
    private final JwtTokenUtil jwtTokenUtil;
    private final UserService userService;
    private final ConfirmationCodeService confirmationCodeService;
    private final AuthenticationManager authenticationManager;
    static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    public AuthController(@Qualifier("myUserService") UserService userService,
                          JwtTokenUtil jwtTokenUtil,
                          AuthenticationManager authenticationManager,
                          ConfirmationCodeService confirmationCodeService)
    {
        this.jwtTokenUtil = jwtTokenUtil;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.confirmationCodeService = confirmationCodeService;
    }

    //************************************* ПОДТВЕРЖДЕНИЕ ПОЧТЫ *************************************//
    @Operation(summary = "Подтвердить адрес электронной почты", description = "Тело запроса - код из письма. Требуется авторизация")
    @PutMapping("/confirmUserEmail")
    public ResponseEntity<?> confirmUserEmail(Authentication authentication, @RequestBody String code)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        code = code.replace("\n", "");
        code = code.replace("\"", "");
        code = FormatUtil.deleteAllWhitespaces(code);
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        if(isConfirmationCodeRight(us, code))
        {
            us.setIsConfirmed(true);
            userService.saveUser(us);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        else
            return new ResponseEntity<>("Неверный код подтверждения", HttpStatus.NOT_FOUND);

    }

    @Operation(summary = "Отправить письмо с кодом подтверждения", description = "Требуется авторизация")
    @PostMapping("/sendConfirmEmail")
    public ResponseEntity<?> sendConfirmEmail(Authentication authentication)
            throws UserNotFoundException
    {
        String login = userService.getCurrentUserLogin(authentication);
        logger.info("Request /sendConfirmEmail");
        User us = userService.getUserByLogin(login);
        if (us == null)
            throw new UserNotFoundException();
        sendEmailMessageConfirmation(us);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //************************************* РЕГИСТРАЦИЯ И АВТОРИЗАЦИЯ *************************************//

    @Operation(summary = "Авторизация", description = "Доступно для всех пользователей")
    @PostMapping("/login")
    public ResponseEntity<?> createAuthToken(@RequestBody JwtRequestLogIn authRequest)
            throws Exception
    {
        User us = authenticate(authRequest.getLogin(), authRequest.getPassword());
        String token = null;
        if(us != null)
            token = jwtTokenUtil.generateToken(us);
        else
            throw new UserNotFoundException();
        logger.info("User was authorized");
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @Operation(summary = "Регситрация", description = "Доступна для всех пользователей")
    @PostMapping("/register")
    private ResponseEntity<?> register(@RequestBody UserDTO userDTO)
            throws ExistsUserException,
            RoleNotFoundException,
            InvalidEmailException,
            CannotRegisterUserWithSuchRole,
            AlreadyExistsEmailException,
            BlankFieldException
    {
        User us = tryRegister(userDTO);
        if(us.getRole().getRole().toUpperCase().equals("ADMIN") || us.getRole().getRole().toUpperCase().equals("SERVER"))
        {
            logger.info("It is forbidden save user with role ADMIN or another");
            throw new CannotRegisterUserWithSuchRole();
        }
        if (us != null)
        {
            String token = jwtTokenUtil.generateToken(us);
            logger.info("User " + us.getLogin() + " has been registered");
            return ResponseEntity.ok(new JwtResponse(token));
        }
        else
            logger.error("User was not registered");
            return new ResponseEntity("Ошибка регистрации", HttpStatus.BAD_REQUEST);
    }

    //************************************* ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ АВТОРИЗАЦИИ И РЕГИСТРАЦИИ *************************************//
    private User authenticate(String username, String password)
            throws UserNotFoundException,
            NotValidPasswordException,
            BlockedUserException
    {
       User isAuth = userService.authUser(username, password);
       logger.info("Try to authentificate " + username);
       return isAuth;
    }

    private User tryRegister(UserDTO user)
            throws ExistsUserException,
            RoleNotFoundException,
            InvalidEmailException,
            CannotRegisterUserWithSuchRole,
            AlreadyExistsEmailException,
            BlankFieldException
    {
        User retUser = userService.ToUserWhenCreating(user);
        if (retUser != null) {
            userService.addUser(retUser);
            logger.info(retUser.getLogin() + " has been registered");
            return retUser;
        }
        logger.info("User was not registered");
        return null;
    }

    private void sendEmailMessageConfirmation(User user)
    {
        ConfirmationCode code = confirmationCodeService.generateRandomConfirmationCode(user);
        confirmationCodeService.saveCode(code);
        EmailSender es = new EmailSender();
        es.sendSimpleMessage(user.getEmail(), "Регистрация на портале ProQuik", "Вы зарегистрировались на фриланс-бирже ProQuik. код подтверждения - " + code.getCode());
    }

    private Boolean isConfirmationCodeRight(User user, String code)
    {
        if(confirmationCodeService.getActualCodeToEmail(user).equals(code))
            return true;
        return false;
    }

    //************************************* ТЕСТОВЫЕ ЗАПРОСЫ *************************************//
    @GetMapping("/admin")
    public ResponseEntity<?> helloAdmin()
    {
        return new ResponseEntity<>("Hello, admin!", HttpStatus.OK);
    }

    @GetMapping("/customer")
    public ResponseEntity<?> helloCustomer()
    {
        return new ResponseEntity<>("Hello, customer!", HttpStatus.OK);
    }

    @GetMapping("/contractor")
    public ResponseEntity<?> helloContractor()
    {
        return new ResponseEntity<>("Hello, contractor!", HttpStatus.OK);
    }

    //************************************* EXCEPTIONS HANDLERS *************************************//
    @ExceptionHandler(RoleNotFoundException.class)
    private ResponseEntity<?> handleRoleNotFoundException(RoleNotFoundException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BlankFieldException.class)
    private ResponseEntity<?> handleBlankFieldException(BlankFieldException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AlreadyExistsEmailException.class)
    private ResponseEntity<?> handleAlreadyExistsEmailException(AlreadyExistsEmailException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    private ResponseEntity<?> handleUserNotFoundException(UserNotFoundException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CannotRegisterUserWithSuchRole.class)
    private ResponseEntity<?> handleCannotRegisterUserWithSuchRole(CannotRegisterUserWithSuchRole ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ExistsUserException.class)
    private ResponseEntity<?> handleExistsUserException(ExistsUserException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidEmailException.class)
    private ResponseEntity<?> handleInvalidEmailException(InvalidEmailException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotValidPasswordException.class)
    private ResponseEntity<?> handleNotValidPasswordException(NotValidPasswordException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.LOCKED);
    }

    @ExceptionHandler(BlockedUserException.class)
    private ResponseEntity<?> handleBlockedUserException(BlockedUserException ex)
    {
        logger.error(ex.getMessage());
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.LOCKED);
    }
}
