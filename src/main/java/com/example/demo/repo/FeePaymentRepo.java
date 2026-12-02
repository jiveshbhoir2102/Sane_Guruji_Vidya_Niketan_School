/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.stereotype.Repository
 */
package com.example.demo.repo;

import com.example.demo.entity.FeePayment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FeePaymentRepo
extends JpaRepository<FeePayment, Long> {
    public List<FeePayment> findByStudent_Studentid(long var1);

    public List<FeePayment> findByMonth(String var1);

    public List<FeePayment> findByStatus(String var1);

    @Query(value="SELECT COALESCE(SUM(f.paidAmount), 0) FROM FeePayment f")
    public Double getTotalRevenue();
}
