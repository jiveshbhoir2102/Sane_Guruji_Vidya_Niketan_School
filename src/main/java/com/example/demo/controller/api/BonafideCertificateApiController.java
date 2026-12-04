package com.example.demo.controller.api;

import com.example.demo.entity.BonafideCertificate;
import com.example.demo.entity.LeavingCertificate;
import com.example.demo.entity.Student;
import com.example.demo.repo.BonafideCertificateRepo;
import com.example.demo.repo.LeavingCertficateRepo;
import com.example.demo.repo.StudentRepo;
import com.example.demo.util.DateToWordsConverter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bonafide")
@CrossOrigin(origins = "*")
public class BonafideCertificateApiController {

    private final BonafideCertificateRepo bonafideRepo;
    private final StudentRepo studentRepo;
    private final LeavingCertficateRepo lcRepo;

    public BonafideCertificateApiController(
            BonafideCertificateRepo bonafideRepo,
            StudentRepo studentRepo,
            LeavingCertficateRepo lcRepo) {
        this.bonafideRepo = bonafideRepo;
        this.studentRepo = studentRepo;
        this.lcRepo = lcRepo;
    }

    // 1. GET ALL BONAFIDE CERTIFICATES (सर्व बोनाफाईड दाखल्यांची यादी)
    @GetMapping
    public ResponseEntity<List<BonafideCertificate>> getAllBonafideCertificates() {
        return ResponseEntity.ok(bonafideRepo.findAll());
    }

    // 2. FETCH STUDENT BY GR NO (दाखला बनवण्यापूर्वी G.R. No. वरून विद्यार्थी व जात शोधा)
    @GetMapping("/fetch/{grNo}")
    public ResponseEntity<?> fetchStudentByGrNo(@PathVariable String grNo) {
        Optional<Student> optionalStudent = studentRepo.findStudentByGrNo(grNo.trim());
        if (optionalStudent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "या G.R. No. चा विद्यार्थी सापडला नाही."));
        }

        Student student = optionalStudent.get();
        LeavingCertificate lc = lcRepo.findByGrNo(grNo.trim());

        Map<String, Object> data = new HashMap<>();
        data.put("grNo", student.getGR_No());
        data.put("studentName", student.getFullName());
        data.put("birthDate", student.getBirthDate());
        data.put("birthplace", student.getBirthplace());
        data.put("photo", student.getPhoto());
        data.put("standard", student.getStandard());
        data.put("caste", (lc != null && lc.getCaste() != null) ? lc.getCaste() : "");

        return ResponseEntity.ok(data);
    }

    // 3. SAVE NEW BONAFIDE CERTIFICATE (नवीन बोनाफाईड दाखला सेव्ह करा)
    @PostMapping
    public ResponseEntity<?> saveBonafideCertificate(@RequestBody BonafideCertificate bonafide) {
        if (bonafide.getGrNo() == null || bonafide.getGrNo().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "कृपया विद्यार्थ्याचा G.R. No. प्रविष्ट करा."));
        }

        String trimmedGr = bonafide.getGrNo().trim();
        bonafide.setGrNo(trimmedGr);

        if (bonafide.getIssueDate() == null) {
            bonafide.setIssueDate(LocalDate.now());
        }

        // जर फॉर्ममधून जात पाठवली नसेल तर LC मधून तपासणे
        if (bonafide.getCaste() == null || bonafide.getCaste().isBlank()) {
            LeavingCertificate lc = lcRepo.findByGrNo(trimmedGr);
            if (lc != null && lc.getCaste() != null) {
                bonafide.setCaste(lc.getCaste());
            }
        }

        try {
            BonafideCertificate saved = bonafideRepo.save(bonafide);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "बोनाफाईड सर्टिफिकेट यशस्वीरित्या सेव्ह झाले!",
                    "bonafide", saved
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "दाखला सेव्ह करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 4. GET SINGLE BONAFIDE WITH STANDARD & BIRTHDATE IN WORDS (प्रिंट व पूर्ण माहितीसाठी)
    @GetMapping("/{id}")
    public ResponseEntity<?> getBonafideById(@PathVariable Long id) {
        Optional<BonafideCertificate> optionalBonafide = bonafideRepo.findById(id);
        if (optionalBonafide.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "बोनाफाईड सर्टिफिकेट सापडले नाही."));
        }

        BonafideCertificate bonafide = optionalBonafide.get();
        Student student = (bonafide.getGrNo() != null)
                ? studentRepo.findStudentByGrNo(bonafide.getGrNo().trim()).orElse(null)
                : null;

        // जर bonafide मध्ये caste रिकामी असेल तर LC मधून मिळवा
        String caste = bonafide.getCaste();
        if ((caste == null || caste.isBlank()) && bonafide.getGrNo() != null) {
            LeavingCertificate lc = lcRepo.findByGrNo(bonafide.getGrNo().trim());
            if (lc != null) {
                caste = lc.getCaste();
                bonafide.setCaste(caste);
            }
        }

        String birthDateWords = (bonafide.getBirthDate() != null)
                ? DateToWordsConverter.convert(bonafide.getBirthDate())
                : "";

        Map<String, Object> response = new HashMap<>();
        response.put("bonafide", bonafide);
        response.put("studentStandard", student != null ? student.getStandard() : "");
        response.put("birthDateWords", birthDateWords);

        return ResponseEntity.ok(response);
    }

    // 5. UPDATE BONAFIDE CERTIFICATE (बोनाफाईड दाखला संपादित करा)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBonafideCertificate(
            @PathVariable Long id,
            @RequestBody BonafideCertificate bonafide) {

        Optional<BonafideCertificate> optionalExisting = bonafideRepo.findById(id);
        if (optionalExisting.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "बोनाफाईड सर्टिफिकेट सापडले नाही."));
        }

        try {
            BonafideCertificate existing = optionalExisting.get();
            existing.setGrNo(bonafide.getGrNo());
            existing.setStudentName(bonafide.getStudentName());
            existing.setBirthDate(bonafide.getBirthDate());
            existing.setCaste(bonafide.getCaste());
            existing.setBirthplace(bonafide.getBirthplace());
            existing.setIssueDate(bonafide.getIssueDate());
            existing.setPhoto(bonafide.getPhoto());

            BonafideCertificate updated = bonafideRepo.save(existing);
            return ResponseEntity.ok(Map.of(
                    "message", "बोनाफाईड सर्टिफिकेट यशस्वीरित्या अपडेट झाले!",
                    "bonafide", updated
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "दाखला अपडेट करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 6. DELETE BONAFIDE CERTIFICATE (बोनाफाईड दाखला डिलीट करा)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBonafideCertificate(@PathVariable Long id) {
        if (!bonafideRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "बोनाफाईड सर्टिफिकेट सापडले नाही."));
        }

        bonafideRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "बोनाफाईड सर्टिफिकेट यशस्वीरित्या डिलीट झाले!"));
    }
}