package com.careercopilot.userservice.repository;

import com.careercopilot.userservice.entity.user;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<user, Long> {
    boolean existsByPhone(String phone);
}