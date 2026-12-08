package com.shakthi.converter.repository;

import com.shakthi.converter.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser,Long> {
    Optional<AppUser> findByApiKey(String apiKey);
}
