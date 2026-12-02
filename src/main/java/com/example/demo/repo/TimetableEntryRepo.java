/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.example.demo.repo;

import com.example.demo.entity.TimetableEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TimetableEntryRepo
extends JpaRepository<TimetableEntry, Long> {
    public List<TimetableEntry> findByClassTimetableIdOrderByDayOfWeekAscPeriodNumberAsc(Long var1);

    public List<TimetableEntry> findByTimetableSubjectTeacherId(Long var1);

    public void deleteByClassTimetableId(Long var1);
}
