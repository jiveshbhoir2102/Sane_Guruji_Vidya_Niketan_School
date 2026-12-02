/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.example.demo.repo;

import com.example.demo.entity.ClassTimetable;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassTimetableRepo
extends JpaRepository<ClassTimetable, Long> {
    public Optional<ClassTimetable> findByAcademicYearAndStandard(String var1, String var2);

    public List<ClassTimetable> findByAcademicYear(String var1);
}
