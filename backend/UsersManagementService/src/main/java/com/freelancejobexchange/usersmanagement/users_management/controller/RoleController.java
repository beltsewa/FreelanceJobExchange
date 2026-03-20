package com.freelancejobexchange.usersmanagement.users_management.controller;

import com.freelancejobexchange.usersmanagement.users_management.DTO.RoleDTO;
import com.freelancejobexchange.usersmanagement.users_management.handle.Response;

import com.freelancejobexchange.usersmanagement.users_management.model.Role;
import com.freelancejobexchange.usersmanagement.users_management.service.RoleService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/roles")
@AllArgsConstructor
public class RoleController
{
    private final RoleService roleService;

    @PostMapping ("/addRole")
    public Response postRole(@RequestBody Role role)
    {
        return roleService.tryToAddRole(role);
    }

    @GetMapping("/getAllRoles")
    public List<Role> getAllRoles()
    {
        return roleService.getAllRoles();
    }
    private UUID generateUUID()
    {
        return java.util.UUID.randomUUID();
    }
}
