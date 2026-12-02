/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.stereotype.Service
 */
package com.example.demo.service;

import com.example.demo.entity.Student;
import com.example.demo.repo.StudentRepo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepo studentrepo;

    public StudentService(StudentRepo studentrepo) {
        this.studentrepo = studentrepo;
    }

    private void setAcademicYear(Student student) {
        LocalDate admissionDate = student.getAdmission_Date();
        if (admissionDate != null) {
            int year = admissionDate.getYear();
            if (admissionDate.getMonthValue() >= 6) {
                student.setAcademicYear(year + "-" + (year + 1));
            } else {
                student.setAcademicYear(year - 1 + "-" + year);
            }
        }
    }

    public Student saveStudent(Student student) {
        this.setAcademicYear(student);
        return (Student)this.studentrepo.save(student);
    }

    public List<Student> getStudentsByStandard(String standard) {
        return this.studentrepo.findByStandard(standard);
    }

    public List<Student> getAllStudents() {
        return this.studentrepo.findAll();
    }

    public Student getStudentById(Long id) {
        return (Student)this.studentrepo.findById(id).orElseThrow(() -> new RuntimeException("\u0935\u093f\u0926\u094d\u092f\u093e\u0930\u094d\u0925\u0940 \u0938\u093e\u092a\u0921\u0932\u093e \u0928\u093e\u0939\u0940!"));
    }

    public Student updateStudent(Long id, Student updatedStudent) {
        Student student = this.getStudentById(id);
        student.setFullName(updatedStudent.getFullName());
        student.setBirthDate(updatedStudent.getBirthDate());
        student.setFatherName(updatedStudent.getFatherName());
        student.setMotherName(updatedStudent.getMotherName());
        student.setAge(updatedStudent.getAge());
        student.setGR_No(updatedStudent.getGR_No());
        student.setStandard(updatedStudent.getStandard());
        student.setAdmission_Date(updatedStudent.getAdmission_Date());
        this.setAcademicYear(student);
        student.setBirthplace(updatedStudent.getBirthplace());
        student.setAddress(updatedStudent.getAddress());
        student.setAdharNo(updatedStudent.getAdharNo());
        student.setPEN_No(updatedStudent.getPEN_No());
        if (updatedStudent.getPhoto() != null && !updatedStudent.getPhoto().isEmpty()) {
            student.setPhoto(updatedStudent.getPhoto());
        }
        return (Student)this.studentrepo.save(student);
    }

    public void deleteStudent(Long id) {
        this.studentrepo.deleteById(id);
    }
}
