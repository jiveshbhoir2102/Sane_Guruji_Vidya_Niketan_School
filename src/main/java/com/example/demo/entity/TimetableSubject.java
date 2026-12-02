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
 */
package com.example.demo.entity;

import com.example.demo.entity.ClassTimetable;
import com.example.demo.entity.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="timetable_subject")
public class TimetableSubject {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name="class_timetable_id", nullable=false)
    private ClassTimetable classTimetable;
    @Column(nullable=false)
    private String subjectName;
    @ManyToOne
    @JoinColumn(name="teacher_id", nullable=false)
    private Teacher teacher;
    private boolean nonTeachingSubject;
    @Column(nullable=false)
    private int weeklyPeriods;
    @Column(nullable=false)
    private boolean classTeacherSubject = false;

    public TimetableSubject() {
    }

    public TimetableSubject(ClassTimetable classTimetable, String subjectName, boolean nonTeachingSubject, Teacher teacher, int weeklyPeriods, boolean classTeacherSubject) {
        this.classTimetable = classTimetable;
        this.subjectName = subjectName;
        this.teacher = teacher;
        this.nonTeachingSubject = nonTeachingSubject;
        this.weeklyPeriods = weeklyPeriods;
        this.classTeacherSubject = classTeacherSubject;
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

    public String getSubjectName() {
        return this.subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Teacher getTeacher() {
        return this.teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public int getWeeklyPeriods() {
        return this.weeklyPeriods;
    }

    public void setWeeklyPeriods(int weeklyPeriods) {
        this.weeklyPeriods = weeklyPeriods;
    }

    public boolean isClassTeacherSubject() {
        return this.classTeacherSubject;
    }

    public void setClassTeacherSubject(boolean classTeacherSubject) {
        this.classTeacherSubject = classTeacherSubject;
    }

    public boolean isNonTeachingSubject() {
        return this.nonTeachingSubject;
    }

    public void setNonTeachingSubject(boolean nonTeachingSubject) {
        this.nonTeachingSubject = nonTeachingSubject;
    }
}
