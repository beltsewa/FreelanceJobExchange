package com.freelancejobexchange.usersmanagement.users_management.service;


import com.freelancejobexchange.usersmanagement.users_management.exceptions.RoleNotFoundException;
import com.freelancejobexchange.usersmanagement.users_management.handle.Response;
import com.freelancejobexchange.usersmanagement.users_management.handle.ResponseCode;
import com.freelancejobexchange.usersmanagement.users_management.entity.Role;
import com.freelancejobexchange.usersmanagement.users_management.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService
{
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository)
    {
        this.roleRepository = roleRepository;
    }

    public Response tryToAddRole(Role role)
    {
        try
        {
            roleRepository.save(role);
            return new Response(ResponseCode.ok, "Role added");
        }
        catch (Exception ex)
        {
            return new Response(ResponseCode.error, ex.getMessage());
        }
    }

    public List<Role> getAllRoles()
    {
        return roleRepository.findAll();
    }

    public Role getByRoleName(String name) throws RoleNotFoundException {
        Role resRole = null;
        for (Role role : this.getAllRoles())
        {
            if (role.getRole().equals(name.toUpperCase()))
            {
                resRole = role;
            }
        }
        if (resRole == null)
            throw new RoleNotFoundException();
        return resRole;
    }
}
