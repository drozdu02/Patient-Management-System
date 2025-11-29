package com.pms.authservice.repository;

import com.pms.authservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    User findByEmail (String email);
    boolean existsByEmail (String email);
}
