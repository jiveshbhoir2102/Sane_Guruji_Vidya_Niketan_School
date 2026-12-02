/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 */
package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Teacher {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String photo;
    private String fullName;
    private LocalDate birthDate;
    private String education;
    private String designation;
    private String bloodGroup;
    private LocalDate joiningDate;
    private LocalDate retirementDate;
    private String aadhaarNumber;
    private String panNumber;
    private String shalarthId;
    private String mobileNumber;

    public Teacher() {
    }

    public Teacher(Long id, String photo, String fullName, LocalDate birthDate, String education, String designation, String bloodGroup, LocalDate joiningDate, LocalDate retirementDate, String aadhaarNumber, String panNumber, String shalarthId, String mobileNumber) {
        this.id = id;
        this.photo = photo;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.education = education;
        this.designation = designation;
        this.bloodGroup = bloodGroup;
        this.joiningDate = joiningDate;
        this.retirementDate = retirementDate;
        this.aadhaarNumber = aadhaarNumber;
        this.panNumber = panNumber;
        this.shalarthId = shalarthId;
        this.mobileNumber = mobileNumber;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoto() {
        return this.photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getDesignation() {
        return this.designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getBloodGroup() {
        return this.bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public LocalDate getJoiningDate() {
        return this.joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public LocalDate getRetirementDate() {
        return this.retirementDate;
    }

    public void setRetirementDate(LocalDate retirementDate) {
        this.retirementDate = retirementDate;
    }

    public String getAadhaarNumber() {
        return this.aadhaarNumber;
    }

    public void setAadhaarNumber(String aadhaarNumber) {
        this.aadhaarNumber = aadhaarNumber;
    }

    public String getPanNumber() {
        return this.panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public String getShalarthId() {
        return this.shalarthId;
    }

    public void setShalarthId(String shalarthId) {
        this.shalarthId = shalarthId;
    }

    public String getMobileNumber() {
        return this.mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getEducation() {
        return this.education;
    }

    public void setEducation(String education) {
        this.education = education;
    }
}
