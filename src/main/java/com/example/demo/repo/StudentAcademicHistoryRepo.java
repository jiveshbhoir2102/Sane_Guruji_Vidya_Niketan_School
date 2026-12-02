/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.example.demo.repo;

import com.example.demo.entity.StudentAcademicHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentAcademicHistoryRepo
extends JpaRepository<StudentAcademicHistory, Long> {
    public List<StudentAcademicHistory> findByAcademicYear_IdAndStandardOrderByStudent_FullNameAsc(Long var1, String var2);
}
