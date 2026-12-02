/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.stereotype.Service
 */
package com.example.demo.service;

import com.example.demo.entity.Teacher;
import com.example.demo.repo.TeacherRepo;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TeacherService {
    private final TeacherRepo teacherrepo;

    public TeacherService(TeacherRepo teacherrepo) {
        this.teacherrepo = teacherrepo;
    }

    public Teacher saveTeacher(Teacher teacher) {
        return (Teacher)this.teacherrepo.save(teacher);
    }

    public List<Teacher> getAllTeachers() {
        return this.teacherrepo.findAll();
    }

    public Teacher getTeacherById(Long id) {
        return (Teacher)this.teacherrepo.findById(id).orElseThrow(() -> new RuntimeException("\u0936\u093f\u0915\u094d\u0937\u0915 \u0938\u093e\u092a\u0921\u0932\u093e \u0928\u093e\u0939\u0940!"));
    }

    public Teacher updateTeacher(Long id, Teacher updatedTeacher) {
        Teacher teacher = this.getTeacherById(id);
        teacher.setFullName(updatedTeacher.getFullName());
        teacher.setBirthDate(updatedTeacher.getBirthDate());
        teacher.setDesignation(updatedTeacher.getDesignation());
        teacher.setEducation(updatedTeacher.getEducation());
        teacher.setBloodGroup(updatedTeacher.getBloodGroup());
        teacher.setJoiningDate(updatedTeacher.getJoiningDate());
        teacher.setRetirementDate(updatedTeacher.getRetirementDate());
        teacher.setAadhaarNumber(updatedTeacher.getAadhaarNumber());
        teacher.setPanNumber(updatedTeacher.getPanNumber());
        teacher.setShalarthId(updatedTeacher.getShalarthId());
        teacher.setMobileNumber(updatedTeacher.getMobileNumber());
        if (updatedTeacher.getPhoto() != null && !updatedTeacher.getPhoto().isEmpty()) {
            teacher.setPhoto(updatedTeacher.getPhoto());
        }
        return (Teacher)this.teacherrepo.save(teacher);
    }

    public void deleteTeacher(Long id) {
        this.teacherrepo.deleteById(id);
    }
}
