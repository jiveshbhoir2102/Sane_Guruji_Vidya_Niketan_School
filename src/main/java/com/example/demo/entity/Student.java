/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 */
package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Student {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long Studentid;
    private String photo;
    @Column(unique=true, nullable=false)
    private String GR_No;
    private String fullName;
    private String fatherName;
    private String motherName;
    private LocalDate birthDate;
    private int age;
    private String academicYear;
    private String adharNo;
    private String birthplace;
    private String birthDistrict;
    private String address;
    private String standard;
    private LocalDate Admission_Date;
    private String PEN_No;

    public Long getStudentid() {
        return this.Studentid;
    }

    public void setStudentid(Long studentid) {
        this.Studentid = studentid;
    }

    public String getPhoto() {
        return this.photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getGR_No() {
        return this.GR_No;
    }

    public void setGR_No(String GR_No) {
        this.GR_No = GR_No;
    }

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFatherName() {
        return this.fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getMotherName() {
        return this.motherName;
    }

    public void setMotherName(String motherName) {
        this.motherName = motherName;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public int getAge() {
        return this.age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getAcademicYear() {
        return this.academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getAdharNo() {
        return this.adharNo;
    }

    public void setAdharNo(String adharNo) {
        this.adharNo = adharNo;
    }

    public String getBirthplace() {
        return this.birthplace;
    }

    public void setBirthplace(String birthplace) {
        this.birthplace = birthplace;
    }

    public String getBirthDistrict() {
        return this.birthDistrict;
    }

    public void setBirthDistrict(String birthDistrict) {
        this.birthDistrict = birthDistrict;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getStandard() {
        return this.standard;
    }

    public void setStandard(String standard) {
        this.standard = standard;
    }

    public LocalDate getAdmission_Date() {
        return this.Admission_Date;
    }

    public void setAdmission_Date(LocalDate admission_Date) {
        this.Admission_Date = admission_Date;
    }

    public String getPEN_No() {
        return this.PEN_No;
    }

    public void setPEN_No(String PEN_No) {
        this.PEN_No = PEN_No;
    }
}
