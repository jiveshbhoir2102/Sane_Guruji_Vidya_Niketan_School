package com.example.demo.dto;

public class TimetableSubjectDTO {

    private String subjectName;
    private Long teacherId;
    private int weeklyPeriods;
    private boolean classTeacherSubject;

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public int getWeeklyPeriods() {
        return weeklyPeriods;
    }

    public void setWeeklyPeriods(int weeklyPeriods) {
        this.weeklyPeriods = weeklyPeriods;
    }

    public boolean isClassTeacherSubject() {
        return classTeacherSubject;
    }

    public void setClassTeacherSubject(boolean classTeacherSubject) {
        this.classTeacherSubject = classTeacherSubject;
    }
}