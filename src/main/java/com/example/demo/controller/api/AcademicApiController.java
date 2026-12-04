package com.example.demo.controller.api;

import com.example.demo.entity.AcademicYear;
import com.example.demo.entity.Student;
import com.example.demo.repo.AcademicYearRepo;
import com.example.demo.repo.StudentRepo;
import com.example.demo.service.AcademicYearService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/academic-years")
@CrossOrigin(origins = "*")
public class AcademicApiController {

    private final AcademicYearRepo academicYearRepo;
    private final AcademicYearService academicYearService;
    private final StudentRepo studentRepo;

    public AcademicApiController(AcademicYearRepo academicYearRepo, AcademicYearService academicYearService, StudentRepo studentRepo) {
        this.academicYearRepo = academicYearRepo;
        this.academicYearService = academicYearService;
        this.studentRepo = studentRepo;
    }

    // 1. GET ALL ACADEMIC YEARS (सर्व शैक्षणिक वर्षांची यादी)
    @GetMapping
    public ResponseEntity<List<AcademicYear>> getAllAcademicYears() {
        return ResponseEntity.ok(academicYearRepo.findAllByOrderByYearNameDesc());
    }

    // 2. ADD NEW ACADEMIC YEAR (नवीन शैक्षणिक वर्ष जोडा)
    @PostMapping
    public ResponseEntity<?> addAcademicYear(@RequestBody Map<String, String> request) {
        String yearName = request.get("yearName");

        if (yearName == null || yearName.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "कृपया शैक्षणिक वर्ष (yearName) प्रविष्ट करा."));
        }

        String trimmedYear = yearName.trim();
        boolean exists = academicYearRepo.findAll().stream()
                .anyMatch(y -> y.getYearName() != null && y.getYearName().trim().equals(trimmedYear));

        if (exists) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "हे शैक्षणिक वर्ष आधीच अस्तित्वात आहे!"));
        }

        AcademicYear year = new AcademicYear();
        year.setYearName(trimmedYear);
        AcademicYear savedYear = academicYearRepo.save(year);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "शैक्षणिक वर्ष यशस्वीरित्या जोडले गेले!",
                "academicYear", savedYear
        ));
    }

    // 3. GET STANDARDS FOR AN ACADEMIC YEAR (दिलेल्या शैक्षणिक वर्षातील सर्व इयत्ता)
    @GetMapping("/{id}/standards")
    public ResponseEntity<?> getStandardsByAcademicYear(@PathVariable Long id) {
        try {
            AcademicYear academicYear = academicYearService.getAcademicYearById(id);
            if (academicYear == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "शैक्षणिक वर्ष सापडले नाही."));
            }

            List<String> standards = Arrays.asList("५ वी", "६ वी", "७ वी", "८ वी", "९ वी", "१० वी");

            Map<String, Object> response = new HashMap<>();
            response.put("academicYear", academicYear);
            response.put("standards", standards);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "शैक्षणिक वर्ष सापडले नाही: " + e.getMessage()));
        }
    }

    // 4. GET STUDENTS BY ACADEMIC YEAR & STANDARD (वर्गनिहाय विद्यार्थ्यांची यादी)
    @GetMapping("/{id}/standards/{standard}")
    public ResponseEntity<?> getStudentsByStandard(@PathVariable Long id, @PathVariable String standard) {
        try {
            AcademicYear academicYear = academicYearService.getAcademicYearById(id);
            if (academicYear == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "शैक्षणिक वर्ष सापडले नाही."));
            }

            // 1. Year variations handle kara (e.g., "2026-27" ani "2026-2027")
            String year1 = academicYear.getYearName().trim();
            String year2 = year1;
            if (year1.matches("\\d{4}-\\d{2}")) {
                year2 = year1.substring(0, 5) + year1.substring(0, 2) + year1.substring(5);
            } else if (year1.matches("\\d{4}-\\d{4}")) {
                year2 = year1.substring(0, 5) + year1.substring(7);
            }

            // 2. Standard variations handle kara (Marathi & English digits)
            String marathiStd = standard
                    .replace("10", "१०").replace("1", "१").replace("2", "२")
                    .replace("3", "३").replace("4", "४").replace("5", "५")
                    .replace("6", "६").replace("7", "७").replace("8", "८").replace("9", "९")
                    .trim();

            String englishStd = standard
                    .replace("१०", "10").replace("१", "1").replace("२", "2")
                    .replace("३", "3").replace("४", "4").replace("५", "5")
                    .replace("६", "6").replace("७", "7").replace("८", "8").replace("९", "9")
                    .trim();

            // 3. Database madhun matching students filter kara
            final String y1 = year1;
            final String y2 = year2;
            List<Student> students = studentRepo.findAll().stream()
                    .filter(s -> s.getAcademicYear() != null &&
                            (s.getAcademicYear().trim().equals(y1) || s.getAcademicYear().trim().equals(y2)))
                    .filter(s -> s.getStandard() != null &&
                            (s.getStandard().trim().equals(marathiStd) || s.getStandard().trim().equals(englishStd)))
                    .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("academicYear", academicYear);
            response.put("standard", standard);
            response.put("totalStudents", students.size());
            response.put("students", students);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "विद्यार्थी माहिती मिळवताना त्रुटी आली: " + e.getMessage()));
        }
    }
}