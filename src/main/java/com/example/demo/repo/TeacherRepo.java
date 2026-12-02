/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.stereotype.Repository
 */
package com.example.demo.repo;

import com.example.demo.entity.Teacher;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherRepo
extends JpaRepository<Teacher, Long> {
    @Query(value="SELECT t FROM Teacher t WHERE MONTH(t.birthDate) = MONTH(CURRENT_DATE) AND DAY(t.birthDate) = DAY(CURRENT_DATE)")
    public List<Teacher> findTeachersWithBirthdayToday();
}
