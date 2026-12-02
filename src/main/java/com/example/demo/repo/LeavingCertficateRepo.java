/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.example.demo.repo;

import com.example.demo.entity.LeavingCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeavingCertficateRepo
extends JpaRepository<LeavingCertificate, Long> {
    public boolean existsByGrNo(String var1);

    public LeavingCertificate findByGrNo(String var1);
}
