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
public class LeavingCertificate {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, nullable=false)
    private String grNo;
    private String uid;
    private String surname;
    private String nationality;
    private String motherTongue;
    private String religion;
    private String caste;
    private String subCaste;
    private String birthTaluka;
    private String birthDistrict;
    private String birthState;
    private String birthCountry;
    private String birthDateInWords;
    private String previousSchool;
    private String previousSchoolStandard;
    private String academicProgress;
    private String conduct;
    private LocalDate leavingDate;
    private String lastStandard;
    private String studyingSince;
    private String leavingReason;
    private String remarks;
    private String lcNumber;
    private LocalDate issueDate;
    private String examinerName;
    private String clerkName;
    private String headmasterName;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGrNo() {
        return this.grNo;
    }

    public void setGrNo(String grNo) {
        this.grNo = grNo;
    }

    public String getUid() {
        return this.uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getSurname() {
        return this.surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getNationality() {
        return this.nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getMotherTongue() {
        return this.motherTongue;
    }

    public void setMotherTongue(String motherTongue) {
        this.motherTongue = motherTongue;
    }

    public String getReligion() {
        return this.religion;
    }

    public void setReligion(String religion) {
        this.religion = religion;
    }

    public String getCaste() {
        return this.caste;
    }

    public void setCaste(String caste) {
        this.caste = caste;
    }

    public String getSubCaste() {
        return this.subCaste;
    }

    public void setSubCaste(String subCaste) {
        this.subCaste = subCaste;
    }

    public String getBirthTaluka() {
        return this.birthTaluka;
    }

    public void setBirthTaluka(String birthTaluka) {
        this.birthTaluka = birthTaluka;
    }

    public String getBirthDistrict() {
        return this.birthDistrict;
    }

    public void setBirthDistrict(String birthDistrict) {
        this.birthDistrict = birthDistrict;
    }

    public String getBirthState() {
        return this.birthState;
    }

    public void setBirthState(String birthState) {
        this.birthState = birthState;
    }

    public String getBirthCountry() {
        return this.birthCountry;
    }

    public void setBirthCountry(String birthCountry) {
        this.birthCountry = birthCountry;
    }

    public String getBirthDateInWords() {
        return this.birthDateInWords;
    }

    public void setBirthDateInWords(String birthDateInWords) {
        this.birthDateInWords = birthDateInWords;
    }

    public String getPreviousSchool() {
        return this.previousSchool;
    }

    public void setPreviousSchool(String previousSchool) {
        this.previousSchool = previousSchool;
    }

    public String getPreviousSchoolStandard() {
        return this.previousSchoolStandard;
    }

    public void setPreviousSchoolStandard(String previousSchoolStandard) {
        this.previousSchoolStandard = previousSchoolStandard;
    }

    public String getAcademicProgress() {
        return this.academicProgress;
    }

    public void setAcademicProgress(String academicProgress) {
        this.academicProgress = academicProgress;
    }

    public String getConduct() {
        return this.conduct;
    }

    public void setConduct(String conduct) {
        this.conduct = conduct;
    }

    public LocalDate getLeavingDate() {
        return this.leavingDate;
    }

    public void setLeavingDate(LocalDate leavingDate) {
        this.leavingDate = leavingDate;
    }

    public String getLastStandard() {
        return this.lastStandard;
    }

    public void setLastStandard(String lastStandard) {
        this.lastStandard = lastStandard;
    }

    public String getStudyingSince() {
        return this.studyingSince;
    }

    public void setStudyingSince(String studyingSince) {
        this.studyingSince = studyingSince;
    }

    public String getLeavingReason() {
        return this.leavingReason;
    }

    public void setLeavingReason(String leavingReason) {
        this.leavingReason = leavingReason;
    }

    public String getRemarks() {
        return this.remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getLcNumber() {
        return this.lcNumber;
    }

    public void setLcNumber(String lcNumber) {
        this.lcNumber = lcNumber;
    }

    public LocalDate getIssueDate() {
        return this.issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public String getExaminerName() {
        return this.examinerName;
    }

    public void setExaminerName(String examinerName) {
        this.examinerName = examinerName;
    }

    public String getClerkName() {
        return this.clerkName;
    }

    public void setClerkName(String clerkName) {
        this.clerkName = clerkName;
    }

    public String getHeadmasterName() {
        return this.headmasterName;
    }

    public void setHeadmasterName(String headmasterName) {
        this.headmasterName = headmasterName;
    }
}
