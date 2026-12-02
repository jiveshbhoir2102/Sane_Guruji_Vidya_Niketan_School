/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.example.demo.repo;

import com.example.demo.entity.AcademicYear;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicYearRepo
extends JpaRepository<AcademicYear, Long> {
    public List<AcademicYear> findAllByOrderByYearNameDesc();
}
