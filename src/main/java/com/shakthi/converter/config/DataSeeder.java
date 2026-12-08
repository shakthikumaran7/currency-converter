package com.shakthi.converter.config;

import com.shakthi.converter.entity.AppUser;
import com.shakthi.converter.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final AppUserRepository userRepository;

    public DataSeeder(AppUserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args){
        userRepository.save(new AppUser("shakthi", "test-key-123"));
        userRepository.save(new AppUser("friend","key-456"));
    }
}
