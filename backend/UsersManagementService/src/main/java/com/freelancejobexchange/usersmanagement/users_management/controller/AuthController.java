package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelancejobexchange.usersmanagement.users_management.DTO.JwtRequestLogIn;
import com.freelancejobexchange.usersmanagement.users_management.DTO.JwtResponse;
import com.freelancejobexchange.usersmanagement.users_management.DTO.UserDTO;
import com.freelancejobexchange.usersmanagement.users_management.config.JwtTokenUtil;
import com.freelancejobexchange.usersmanagement.users_management.exceptions.*;
import com.freelancejobexchange.usersmanagement.users_management.model.User;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authentification")
public class AuthController
{
    private final JwtTokenUtil jwtTokenUtil;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public AuthController(@Qualifier("myUserService") UserService userService,
                          JwtTokenUtil jwtTokenUtil,
                          AuthenticationManager authenticationManager) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/login")
    public ResponseEntity<?> createAuthToken(@RequestBody JwtRequestLogIn authRequest) throws Exception
    {
        User us = authenticate(authRequest.getLogin(), authRequest.getPassword());
        String token = null;
        if(us != null)
            token = jwtTokenUtil.generateToken(us);
        else
            throw new UserNotFoundException();
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping("/register")
    private ResponseEntity<?> register(@RequestBody UserDTO userDTO) throws ExistsUserException, RoleNotFoundException, InvalidEmailException, CannotRegisterUserWithSuchRole, AlreadyExistsEmailException {
        User us = tryRegister(userDTO);
        if (us != null)
        {
            String token = jwtTokenUtil.generateToken(us);
            return ResponseEntity.ok(new JwtResponse(token));
        }
        else
            return new ResponseEntity("Ошибка регистрации", HttpStatus.BAD_REQUEST);
    }

    //Аутентификация
    private User authenticate(String username, String password) throws UserNotFoundException, NotValidPasswordException
    {
       User isAuth = userService.authUser(username, password);
       return isAuth;
    }

    private User tryRegister(UserDTO user) throws ExistsUserException, RoleNotFoundException, InvalidEmailException, CannotRegisterUserWithSuchRole, AlreadyExistsEmailException {
        User retUser = userService.ToUserWhenCreating(user);
        if (retUser != null)
        {
            userService.addUser(retUser);
            return retUser;
        }
        else
            return null;
    }

    //*************************************  TEST REQUESTS *************************************//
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
        return new ResponseEntity<>("Роль не найдена", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AlreadyExistsEmailException.class)
    private ResponseEntity<?> handleAlreadyExistsEmailException(AlreadyExistsEmailException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    private ResponseEntity<?>  handleUserNotFoundException(UserNotFoundException ex)
    {
        return new ResponseEntity<>("Пользователь не найден", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CannotRegisterUserWithSuchRole.class)
    private ResponseEntity<?>  handleCannotRegisterUserWithSuchRole(CannotRegisterUserWithSuchRole ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ExistsUserException.class)
    private ResponseEntity<?>  handleExistsUserException(ExistsUserException ex)
    {
        return new ResponseEntity<>("Пользователь уже существует", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidEmailException.class)
    private ResponseEntity<?>  handleInvalidEmailException(InvalidEmailException ex)
    {
        return new ResponseEntity<>("Неверный формат почты", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotValidPasswordException.class)
    private ResponseEntity<?>  handleNotValidPasswordException(NotValidPasswordException ex)
    {
        return new ResponseEntity<>("Неверный пароль", HttpStatus.LOCKED);
    }
}
