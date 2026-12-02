/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.http.HttpSession
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.example.demo.controller;

import com.example.demo.config.Standardconfig;
import com.example.demo.entity.Admin;
import com.example.demo.repo.AdminRepo;
import com.example.demo.repo.FeePaymentRepo;
import com.example.demo.repo.StudentRepo;
import com.example.demo.repo.TeacherRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {
    private final AdminRepo adminRepo;
    @Autowired
    private StudentRepo studentRepo;
    @Autowired
    private TeacherRepo teacherRepo;
    @Autowired
    private FeePaymentRepo feepaymentRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminController(AdminRepo adminRepo, BCryptPasswordEncoder passwordEncoder) {
        this.adminRepo = adminRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping(value={"/admin/login"})
    public String loginPage() {
        return "Login";
    }

    @PostMapping(value={"/admin/login"})
    public String login(@RequestParam(value="username") String username, @RequestParam(value="password") String password, HttpSession session, Model model) {
        Admin admin = this.adminRepo.findByUsername(username).orElse(null);
        if (admin != null && this.passwordEncoder.matches((CharSequence)password, admin.getPassword())) {
            session.setAttribute("admin", (Object)admin.getUsername());
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("error", (Object)"Invalid Username or Password!");
        return "Login";
    }

    @GetMapping(value={"/admin/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("adminName", session.getAttribute("admin"));
        model.addAttribute("birthdayTeachers", this.teacherRepo.findTeachersWithBirthdayToday());
        model.addAttribute("totalStudents", (Object)this.studentRepo.count());
        model.addAttribute("totalTeachers", (Object)this.teacherRepo.count());
        model.addAttribute("totalRevenue", (Object)this.feepaymentRepo.getTotalRevenue());
        model.addAttribute("totalClasses", (Object)Standardconfig.getTotalClasses());
        return "AdminDashboard";
    }

    @GetMapping(value={"/admin/logout"})
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
