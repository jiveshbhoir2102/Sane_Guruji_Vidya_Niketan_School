/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.example.demo.repo;

import com.example.demo.entity.Admin;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepo
extends JpaRepository<Admin, Long> {
    public Optional<Admin> findByUsername(String var1);
}
