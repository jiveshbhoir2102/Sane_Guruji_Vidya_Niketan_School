/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.stereotype.Service
 */
package com.example.demo.service;

import com.example.demo.entity.LeavingCertificate;
import com.example.demo.repo.LeavingCertficateRepo;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class LeavingCertificateService {
    private final LeavingCertficateRepo leavingCertificateRepo;

    public LeavingCertificateService(LeavingCertficateRepo leavingCertificateRepo) {
        this.leavingCertificateRepo = leavingCertificateRepo;
    }

    public LeavingCertificate saveLC(LeavingCertificate lc) {
        LeavingCertificate saved = (LeavingCertificate)this.leavingCertificateRepo.save(lc);
        if (saved.getLcNumber() == null || saved.getLcNumber().isBlank()) {
            saved.setLcNumber("LC-" + saved.getId());
            saved = (LeavingCertificate)this.leavingCertificateRepo.save(saved);
        }
        return saved;
    }

    public void deleteLC(Long id) {
        this.leavingCertificateRepo.deleteById(id);
    }

    public Optional<LeavingCertificate> getLCById(Long id) {
        return this.leavingCertificateRepo.findById(id);
    }

    public List<LeavingCertificate> getAllLC() {
        return this.leavingCertificateRepo.findAll();
    }

    public LeavingCertificate getLCByGrNo(String grNo) {
        return this.leavingCertificateRepo.findByGrNo(grNo);
    }

    public boolean isLCExists(String grNo) {
        return this.leavingCertificateRepo.existsByGrNo(grNo);
    }
}
