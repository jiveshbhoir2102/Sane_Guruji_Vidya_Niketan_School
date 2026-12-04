package com.example.demo.controller.api;

import com.example.demo.entity.FeePayment;
import com.example.demo.entity.Student;
import com.example.demo.repo.StudentRepo;
import com.example.demo.service.FeePaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/fees")
@CrossOrigin(origins = "*")
public class FeesPaymentApiController {

    private final FeePaymentService feePaymentService;
    private final StudentRepo studentRepo;

    public FeesPaymentApiController(FeePaymentService feePaymentService, StudentRepo studentRepo) {
        this.feePaymentService = feePaymentService;
        this.studentRepo = studentRepo;
    }

    // 1. GET ALL FEE PAYMENTS (सर्व फी नोंदींची यादी)
    @GetMapping
    public ResponseEntity<List<FeePayment>> getAllFeePayments() {
        return ResponseEntity.ok(feePaymentService.getAllFeePayments());
    }

    // 2. GET SINGLE FEE PAYMENT BY ID (एका फी पावतीची माहिती)
    @GetMapping("/{feeId}")
    public ResponseEntity<?> getFeePaymentById(@PathVariable long feeId) {
        try {
            FeePayment feePayment = feePaymentService.getFeePaymentById(feeId);
            if (feePayment == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "फी पावती सापडली नाही."));
            }
            return ResponseEntity.ok(feePayment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "फी पावती सापडली नाही: " + e.getMessage()));
        }
    }

    // 3. FETCH STUDENT BY GR NO (फी भरण्यापूर्वी G.R. No. वरून विद्यार्थी शोधा)
    @GetMapping("/student-by-gr/{grNo}")
    public ResponseEntity<?> fetchStudentByGR(@PathVariable String grNo) {
        return studentRepo.findStudentByGrNo(grNo.trim())
                .<ResponseEntity<?>>map(student -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("studentId", student.getStudentid());
                    response.put("grNo", student.getGR_No());
                    response.put("fullName", student.getFullName());
                    response.put("standard", student.getStandard());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "या G.R. No. चा विद्यार्थी सापडला नाही.")));
    }

    // 4. SAVE NEW FEE PAYMENT (नवीन फी जमा करा)
    @PostMapping
    public ResponseEntity<?> saveFeePayment(
            @RequestBody FeePayment feePayment,
            @RequestParam(value = "studentId", required = false) Long studentIdParam) {

        try {
            Long targetStudentId = (studentIdParam != null)
                    ? studentIdParam
                    : (feePayment.getStudent() != null ? (long) feePayment.getStudent().getStudentid() : null);

            if (targetStudentId == null || targetStudentId == 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "कृपया studentId प्रविष्ट करा."));
            }

            Optional<Student> optionalStudent = studentRepo.findById(targetStudentId);
            if (optionalStudent.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "विद्यार्थी सापडला नाही."));
            }

            feePayment.setStudent(optionalStudent.get());
            FeePayment savedFee = feePaymentService.saveFeePayment(feePayment);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "फी नोंद यशस्वीरित्या जमा झाली!",
                    "feePayment", savedFee
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "फी सेव्ह करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 5. UPDATE FEE PAYMENT (फी पावती संपादित करा)
    @PutMapping("/{feeId}")
    public ResponseEntity<?> updateFeePayment(
            @PathVariable long feeId,
            @RequestBody FeePayment feePayment,
            @RequestParam(value = "studentId", required = false) Long studentIdParam) {

        try {
            Long targetStudentId = (studentIdParam != null)
                    ? studentIdParam
                    : (feePayment.getStudent() != null ? (long) feePayment.getStudent().getStudentid() : null);

            if (targetStudentId != null && targetStudentId != 0) {
                Optional<Student> optionalStudent = studentRepo.findById(targetStudentId);
                if (optionalStudent.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "विद्यार्थी सापडला नाही."));
                }
                feePayment.setStudent(optionalStudent.get());
            }

            feePaymentService.updateFeePayment(feeId, feePayment);
            FeePayment updated = feePaymentService.getFeePaymentById(feeId);

            return ResponseEntity.ok(Map.of(
                    "message", "फी माहिती यशस्वीरित्या अपडेट झाली!",
                    "feePayment", updated
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "फी अपडेट करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 6. DELETE FEE PAYMENT (फी नोंद डिलीट करा)
    @DeleteMapping("/{feeId}")
    public ResponseEntity<?> deleteFeePayment(@PathVariable long feeId) {
        try {
            feePaymentService.deleteFeePayment(feeId);
            return ResponseEntity.ok(Map.of("message", "फी नोंद यशस्वीरित्या डिलीट झाली!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "फी डिलीट करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 7. FILTER FEES BY STUDENT ID (एका विद्यार्थ्याची सर्व फी)
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<FeePayment>> getFeesByStudent(@PathVariable long studentId) {
        return ResponseEntity.ok(feePaymentService.getFeesByStudentId(studentId));
    }

    // 8. FILTER FEES BY MONTH (महिन्यानुसार फी यादी)
    @GetMapping("/month")
    public ResponseEntity<List<FeePayment>> getFeesByMonth(@RequestParam String month) {
        return ResponseEntity.ok(feePaymentService.getFeesByMonth(month));
    }

    // 9. FILTER FEES BY STATUS (स्थितीनुसार फी यादी - उदा. Paid / Pending)
    @GetMapping("/status")
    public ResponseEntity<List<FeePayment>> getFeesByStatus(@RequestParam String status) {
        return ResponseEntity.ok(feePaymentService.getFeesByStatus(status));
    }
}