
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
                student.setAcademicYear((year - 1) + "-" + year);
            }
        }
    }

    public Student saveStudent(Student student) {

        this.setAcademicYear(student);

        return this.studentrepo.save(student);
    }

    public List<Student> getStudentsByStandard(String standard) {
        return this.studentrepo.findByStandard(standard);
    }

    public List<Student> getAllStudents() {
        return this.studentrepo.findAll();
    }

    public Student getStudentById(Long id) {

        return this.studentrepo.findById(id)
                .orElseThrow(() -> new RuntimeException("विद्यार्थी सापडला नाही!"));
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

        student.setBirthplace(updatedStudent.getBirthplace());

        // Birth District Update
        student.setBirthDistrict(updatedStudent.getBirthDistrict());

        student.setAddress(updatedStudent.getAddress());
        student.setAdharNo(updatedStudent.getAdharNo());
        student.setPEN_No(updatedStudent.getPEN_No());

        // Preserve existing photo if no new photo is uploaded
        if (updatedStudent.getPhoto() != null
                && !updatedStudent.getPhoto().isEmpty()) {

            student.setPhoto(updatedStudent.getPhoto());
        }

        this.setAcademicYear(student);

        return this.studentrepo.save(student);
    }

    public void deleteStudent(Long id) {
        this.studentrepo.deleteById(id);
    }
}
