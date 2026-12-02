/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 */
package com.example.demo.entity;

import com.example.demo.entity.ClassTimetable;
import com.example.demo.entity.TimetableSubject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name="timetable_entry", uniqueConstraints={@UniqueConstraint(columnNames={"class_timetable_id", "day_of_week", "period_number"})})
public class TimetableEntry {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name="class_timetable_id", nullable=false)
    private ClassTimetable classTimetable;
    @ManyToOne
    @JoinColumn(name="timetable_subject_id", nullable=false)
    private TimetableSubject timetableSubject;
    @Column(name="day_of_week", nullable=false)
    private String dayOfWeek;
    @Column(name="period_number", nullable=false)
    private int periodNumber;

    public TimetableEntry() {
    }

    public TimetableEntry(ClassTimetable classTimetable, TimetableSubject timetableSubject, String dayOfWeek, int periodNumber) {
        this.classTimetable = classTimetable;
        this.timetableSubject = timetableSubject;
        this.dayOfWeek = dayOfWeek;
        this.periodNumber = periodNumber;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ClassTimetable getClassTimetable() {
        return this.classTimetable;
    }

    public void setClassTimetable(ClassTimetable classTimetable) {
        this.classTimetable = classTimetable;
    }

    public TimetableSubject getTimetableSubject() {
        return this.timetableSubject;
    }

    public void setTimetableSubject(TimetableSubject timetableSubject) {
        this.timetableSubject = timetableSubject;
    }

    public String getDayOfWeek() {
        return this.dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getPeriodNumber() {
        return this.periodNumber;
    }

    public void setPeriodNumber(int periodNumber) {
        this.periodNumber = periodNumber;
    }
}
