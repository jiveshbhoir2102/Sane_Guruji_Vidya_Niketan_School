package com.example.demo.controller.api;

import com.example.demo.config.Standardconfig;
import com.example.demo.entity.Admin;
import com.example.demo.repo.AdminRepo;
import com.example.demo.repo.FeePaymentRepo;
import com.example.demo.repo.StudentRepo;
import com.example.demo.repo.TeacherRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminApiController {

    private final AdminRepo adminRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private StudentRepo studentRepo;

    @Autowired
    private TeacherRepo teacherRepo;

    @Autowired
    private FeePaymentRepo feepaymentRepo;

    public AdminApiController(AdminRepo adminRepo, BCryptPasswordEncoder passwordEncoder) {
        this.adminRepo = adminRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. ADMIN LOGIN API
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required"));
        }

        Admin admin = this.adminRepo.findByUsername(username).orElse(null);

        if (admin != null && this.passwordEncoder.matches(password, admin.getPassword())) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Login successful");
            response.put("adminId", admin.getId()); // जर Admin entity मध्ये getId() नसेल तर ही ओळ काढून टाका
            response.put("username", admin.getUsername());
            
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("status", "error", "message", "Invalid Username or Password!"));
    }

    // 2. DASHBOARD STATS API
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> dashboardData = new HashMap<>();

        dashboardData.put("birthdayTeachers", this.teacherRepo.findTeachersWithBirthdayToday());
        dashboardData.put("totalStudents", this.studentRepo.count());
        dashboardData.put("totalTeachers", this.teacherRepo.count());
        
        Object revenue = this.feepaymentRepo.getTotalRevenue();
        dashboardData.put("totalRevenue", revenue != null ? revenue : 0);
        
        dashboardData.put("totalClasses", Standardconfig.getTotalClasses());

        return ResponseEntity.ok(dashboardData);
    }

    // 3. ADMIN LOGOUT API
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of("status", "success", "message", "Logged out successfully"));
    }
}