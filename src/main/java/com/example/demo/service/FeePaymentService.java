/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.example.demo.service;

import com.example.demo.entity.FeePayment;
import com.example.demo.repo.FeePaymentRepo;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeePaymentService {
    @Autowired
    private FeePaymentRepo feePaymentRepo;

    public FeePayment saveFeePayment(FeePayment feePayment) {
        this.calculateRemainingAmount(feePayment);
        this.updateFeeStatus(feePayment);
        return (FeePayment)this.feePaymentRepo.save(feePayment);
    }

    public List<FeePayment> getAllFeePayments() {
        return this.feePaymentRepo.findAll();
    }

    public FeePayment getFeePaymentById(long feeId) {
        return this.feePaymentRepo.findById(feeId).orElse(null);
    }

    public FeePayment updateFeePayment(long feeId, FeePayment updatedFee) {
        FeePayment existingFee = this.feePaymentRepo.findById(feeId).orElse(null);
        if (existingFee == null) {
            return null;
        }
        existingFee.setStudent(updatedFee.getStudent());
        existingFee.setMonth(updatedFee.getMonth());
        existingFee.setTotalFees(updatedFee.getTotalFees());
        existingFee.setPaidAmount(updatedFee.getPaidAmount());
        existingFee.setPaymentDate(updatedFee.getPaymentDate());
        this.calculateRemainingAmount(existingFee);
        this.updateFeeStatus(existingFee);
        return (FeePayment)this.feePaymentRepo.save(existingFee);
    }

    public void deleteFeePayment(long feeId) {
        this.feePaymentRepo.deleteById(feeId);
    }

    public List<FeePayment> getFeesByStudentId(long studentId) {
        return this.feePaymentRepo.findByStudent_Studentid(studentId);
    }

    public List<FeePayment> getFeesByMonth(String month) {
        return this.feePaymentRepo.findByMonth(month);
    }

    public List<FeePayment> getFeesByStatus(String status) {
        return this.feePaymentRepo.findByStatus(status);
    }

    public void calculateRemainingAmount(FeePayment feePayment) {
        BigDecimal total = feePayment.getTotalFees();
        BigDecimal paid = feePayment.getPaidAmount();
        feePayment.setRemainingAmount(total.subtract(paid));
    }

    public void updateFeeStatus(FeePayment feePayment) {
        BigDecimal total = feePayment.getTotalFees();
        BigDecimal paid = feePayment.getPaidAmount();
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            feePayment.setStatus("Pending");
        } else if (paid.compareTo(total) >= 0) {
            feePayment.setStatus("Paid");
        } else {
            feePayment.setStatus("Partial");
        }
    }
}
