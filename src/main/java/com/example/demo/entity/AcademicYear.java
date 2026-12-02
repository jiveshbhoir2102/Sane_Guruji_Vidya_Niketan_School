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

@Entity
public class AcademicYear {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long aid;
    @Column(nullable=false, unique=true)
    private String yearName;

    public AcademicYear() {
    }

    public AcademicYear(Long aid, String yearName) {
        this.aid = aid;
        this.yearName = yearName;
    }

    public Long getId() {
        return this.aid;
    }

    public void setId(Long id) {
        this.aid = id;
    }

    public String getYearName() {
        return this.yearName;
    }

    public void setYearName(String yearName) {
        this.yearName = yearName;
    }
}
