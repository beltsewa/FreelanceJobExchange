package com.freelancejobexchange.usersmanagement.users_management.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Component
@Table(name = "Users")
public class User implements UserDetails
{
    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "login")
    private String login;

    @ManyToOne
    @JoinColumn(name = "role", referencedColumnName = "role_id")
    private Role role;

    @Column(name = "registration_date")
    private Date registrationDate;

    @Column(name = "is_blocked")
    private Boolean isBlocked;

    @Column(name = "email")
    private String email;

    @Column(name = "is_confirmed")
    private Boolean isConfirmed;

    @Column(name = "password")
    private String password;

    @Column(name = "profile_description")
    private String profileDescription;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Role role = getRole();
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(role);

        return authorities;
    }

    @Override
    public String getPassword()
    {
        return this.password;
    }

    @Override
    public String getUsername()
    {
        return id.toString();
    }

    @Override
    public boolean isAccountNonExpired()
    {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !isBlocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return isConfirmed;
    }
}
