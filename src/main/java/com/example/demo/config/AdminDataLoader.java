/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.boot.CommandLineRunner
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 */
package com.example.demo.config;

import com.example.demo.config.PasswordConfig;
import com.example.demo.entity.Admin;
import com.example.demo.repo.AdminRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminDataLoader {
    @Bean
    CommandLineRunner createAdmin(AdminRepo repo, PasswordConfig config) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty()) {
                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPassword(config.passwordEncoder().encode((CharSequence)"Admin@123"));
                repo.save(admin);
                System.out.println("Admin Created Successfully!");
            }
        };
    }
}
