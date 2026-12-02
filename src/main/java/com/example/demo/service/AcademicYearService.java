/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.stereotype.Service
 */
package com.example.demo.service;

import com.example.demo.entity.AcademicYear;
import com.example.demo.repo.AcademicYearRepo;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AcademicYearService {
    private final AcademicYearRepo academicYearRepo;

    public AcademicYearService(AcademicYearRepo academicYearRepo) {
        this.academicYearRepo = academicYearRepo;
    }

    public List<AcademicYear> getAllAcademicYears() {
        return this.academicYearRepo.findAll();
    }

    public AcademicYear getAcademicYearById(Long id) {
        return (AcademicYear)this.academicYearRepo.findById(id).orElseThrow(() -> new RuntimeException("Academic Year Not Found"));
    }

    public AcademicYear saveAcademicYear(AcademicYear academicYear) {
        return (AcademicYear)this.academicYearRepo.save(academicYear);
    }

    public void deleteAcademicYear(Long id) {
        this.academicYearRepo.deleteById(id);
    }
}
