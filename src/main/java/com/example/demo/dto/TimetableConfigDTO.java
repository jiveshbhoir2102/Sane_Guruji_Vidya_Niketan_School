/*
 * Decompiled with CFR 0.152.
 */
package com.example.demo.dto;

import java.util.ArrayList;
import java.util.List;

public class TimetableConfigDTO {
    private String academicYear;
    private String standard;
    private Long classTeacherId;
    private List<TimetableSubjectDTO> subjects = new ArrayList<TimetableSubjectDTO>();

    public String getAcademicYear() {
        return this.academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getStandard() {
        return this.standard;
    }

    public void setStandard(String standard) {
        this.standard = standard;
    }

    public Long getClassTeacherId() {
        return this.classTeacherId;
    }

    public void setClassTeacherId(Long classTeacherId) {
        this.classTeacherId = classTeacherId;
    }

    public List<TimetableSubjectDTO> getSubjects() {
        return this.subjects;
    }

    public void setSubjects(List<TimetableSubjectDTO> subjects) {
        this.subjects = subjects;
    }

    public static class TimetableSubjectDTO {
        private String subjectName;
        private Long teacherId;
        private int weeklyPeriods;
        private boolean classTeacherSubject;

        public String getSubjectName() {
            return this.subjectName;
        }

        public void setSubjectName(String subjectName) {
            this.subjectName = subjectName;
        }

        public Long getTeacherId() {
            return this.teacherId;
        }

        public void setTeacherId(Long teacherId) {
            this.teacherId = teacherId;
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
    }
}
