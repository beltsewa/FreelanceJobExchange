package com.freelancejobexchange.usersmanagement.users_management.repository;

import com.freelancejobexchange.usersmanagement.users_management.entity.ConfirmationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ConfirmationCodeRepository extends JpaRepository<ConfirmationCode, UUID>
{
}
