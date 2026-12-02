/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.ResponseEntity
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.ModelAttribute
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.example.demo.controller;

import com.example.demo.entity.FeePayment;
import com.example.demo.entity.Student;
import com.example.demo.repo.StudentRepo;
import com.example.demo.service.FeePaymentService;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class FeesPaymentController {
    @Autowired
    private FeePaymentService feePaymentService;
    @Autowired
    private StudentRepo studentRepo;

    @GetMapping(value={"/fees"})
    public String feesPage(Model model) {
        model.addAttribute("feePayment", (Object)new FeePayment());
        model.addAttribute("feePayments", this.feePaymentService.getAllFeePayments());
        model.addAttribute("students", (Object)this.studentRepo.findAll());
        return "Fees";
    }

    @PostMapping(value={"/saveFeePayment"})
    public String saveFeePayment(@ModelAttribute FeePayment feePayment, @RequestParam Long studentId) {
        Student student = (Student)this.studentRepo.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));
        feePayment.setStudent(student);
        this.feePaymentService.saveFeePayment(feePayment);
        return "redirect:/fees";
    }

    @GetMapping(value={"/feePaymentList"})
    public String getAllFeePayments(Model model) {
        model.addAttribute("feePayments", this.feePaymentService.getAllFeePayments());
        return "FeePaymentHistory";
    }

    @GetMapping(value={"/editFeePayment/{feeId}"})
    public String editFeePayment(@PathVariable long feeId, Model model) {
        FeePayment feePayment = this.feePaymentService.getFeePaymentById(feeId);
        model.addAttribute("feePayment", (Object)feePayment);
        model.addAttribute("feePayments", this.feePaymentService.getAllFeePayments());
        return "Fees";
    }

    @PostMapping(value={"/updateFeePayment/{feeId}"})
    public String updateFeePayment(@PathVariable long feeId, @ModelAttribute FeePayment feePayment, @RequestParam Long studentId) {
        Student student = (Student)this.studentRepo.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));
        feePayment.setStudent(student);
        this.feePaymentService.updateFeePayment(feeId, feePayment);
        return "redirect:/fees";
    }

    @GetMapping(value={"/fetchStudentByGR"})
    @ResponseBody
    public ResponseEntity<?> fetchStudentByGR(@RequestParam String grNo) {
        return this.studentRepo.findStudentByGrNo(grNo.trim()).map(student -> {
            HashMap<String, Object> response = new HashMap<String, Object>();
            response.put("studentId", student.getStudentid());
            response.put("grNo", student.getGR_No());
            response.put("fullName", student.getFullName());
            response.put("standard", student.getStandard());
            return ResponseEntity.ok(response);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(value={"/deleteFeePayment/{feeId}"})
    public String deleteFeePayment(@PathVariable long feeId) {
        this.feePaymentService.deleteFeePayment(feeId);
        return "redirect:/fees";
    }

    @GetMapping(value={"/studentFees/{studentId}"})
    public String getFeesByStudent(@PathVariable long studentId, Model model) {
        model.addAttribute("feePayments", this.feePaymentService.getFeesByStudentId(studentId));
        return "FeePaymentHistory";
    }

    @GetMapping(value={"/monthFees"})
    public String getFeesByMonth(@RequestParam String month, Model model) {
        model.addAttribute("feePayments", this.feePaymentService.getFeesByMonth(month));
        return "FeePaymentHistory";
    }

    @GetMapping(value={"/statusFees"})
    public String getFeesByStatus(@RequestParam String status, Model model) {
        model.addAttribute("feePayments", this.feePaymentService.getFeesByStatus(status));
        return "FeePaymentHistory";
    }
}
