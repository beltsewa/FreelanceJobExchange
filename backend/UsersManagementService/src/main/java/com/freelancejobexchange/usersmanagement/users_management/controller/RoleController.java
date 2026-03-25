package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelancejobexchange.usersmanagement.users_management.config.JwtTokenUtil;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.service.RoleService;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/roles")
@AllArgsConstructor
public class RoleController
{
}
