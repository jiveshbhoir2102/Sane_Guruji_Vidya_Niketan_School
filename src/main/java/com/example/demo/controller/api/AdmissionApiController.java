package com.example.demo.controller.api;

import com.example.demo.entity.Student;
import com.example.demo.repo.AcademicYearRepo;
import com.example.demo.repo.StudentRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admissions")
@CrossOrigin(origins = "*")
public class AdmissionApiController {

    private final StudentRepo studentRepo;
    private final AcademicYearRepo academicYearRepo;

    // जुन्या Controller प्रमाणे फोटो अपलोड पाथ
    private final String UPLOAD_DIR = "src/main/resources/static/uploads/students/";

    public AdmissionApiController(StudentRepo studentRepo, AcademicYearRepo academicYearRepo) {
        this.studentRepo = studentRepo;
        this.academicYearRepo = academicYearRepo;
    }

    // 1. GET FORM METADATA (Academic Years & Marathi Standards Dropdown साठी)
    @GetMapping("/form-data")
    public ResponseEntity getAdmissionFormData() {
        Map<String, Object> response = new HashMap<>();
        response.put("academicYears", academicYearRepo.findAllByOrderByYearNameDesc());
        response.put("standards", Arrays.asList("५ वी", "६ वी", "७ वी", "८ वी", "९ वी", "१० वी"));
        return ResponseEntity.ok(response);
    }

    // 2. GET ALL ADMISSIONS (सर्व विद्यार्थ्यांची यादी)
    @GetMapping
    public ResponseEntity<List<Student>> getAllAdmissions() {
        return ResponseEntity.ok(studentRepo.findAll());
    }

    // 3. SAVE NEW ADMISSION (Multipart Form-Data: माहिती + ऐच्छिक फोटो)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveAdmission(
            @ModelAttribute Student student,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile) {

        try {
            if (student.getGR_No() == null || student.getGR_No().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "कृपया G.R. No. प्रविष्ट करा."));
            }

            String trimmedGrNo = student.getGR_No().trim();

            // Duplicate GR No check
            if (studentRepo.findStudentByGrNo(trimmedGrNo).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "हा G.R. No. आधीच नोंदवलेला आहे!"));
            }

            // Trim strings to avoid space mismatch
            student.setGR_No(trimmedGrNo);
            if (student.getAcademicYear() != null) {
                student.setAcademicYear(student.getAcademicYear().trim());
            }
            if (student.getStandard() != null) {
                student.setStandard(student.getStandard().trim());
            }

            // BirthDate वरून automatic Age calculate करा (जर युजरने टाकले नसेल तर)
            if (student.getBirthDate() != null && student.getAge() == 0) {
                int calculatedAge = Period.between(student.getBirthDate(), LocalDate.now()).getYears();
                student.setAge(calculatedAge);
            }

            // Admission Date default आजची ठेवा (जर रिकामी असेल तर)
            if (student.getAdmission_Date() == null) {
                student.setAdmission_Date(LocalDate.now());
            }

            // Photo Upload Handling
            if (photoFile != null && !photoFile.isEmpty()) {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String fileName = UUID.randomUUID().toString() + "_" + photoFile.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(photoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                student.setPhoto("/uploads/students/" + fileName);
            }

            Student savedStudent = studentRepo.save(student);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "विद्यार्थ्याची प्रवेश नोंद यशस्वीरित्या पूर्ण झाली!",
                    "student", savedStudent
            ));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "फोटो अपलोड करताना त्रुटी आली: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "माहिती सेव्ह करताना त्रुटी आली: " + e.getMessage()));
        }
    }
}