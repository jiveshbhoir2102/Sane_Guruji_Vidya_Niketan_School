package com.example.demo.controller.api;

import com.example.demo.entity.LeavingCertificate;
import com.example.demo.entity.Student;
import com.example.demo.repo.StudentRepo;
import com.example.demo.service.LeavingCertificateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/leaving-certificates")
@CrossOrigin(origins = "*")
public class LeavingCertificateApiController {

    private final StudentRepo studentRepo;
    private final LeavingCertificateService leavingCertificateService;

    public LeavingCertificateApiController(StudentRepo studentRepo, LeavingCertificateService leavingCertificateService) {
        this.studentRepo = studentRepo;
        this.leavingCertificateService = leavingCertificateService;
    }

    // 1. GET ALL LEAVING CERTIFICATES (सर्व दाखल्यांची यादी)
    @GetMapping
    public ResponseEntity<List<LeavingCertificate>> getAllLeavingCertificates() {
        return ResponseEntity.ok(leavingCertificateService.getAllLC());
    }

    // 2. SEARCH STUDENT BY GR NO (दाखला बनवण्यापूर्वी G.R. No. वरून विद्यार्थी शोधा)
    @GetMapping("/search/{grNo}")
    public ResponseEntity<?> searchStudentByGrNo(@PathVariable String grNo) {
        Optional<Student> optionalStudent = studentRepo.findAll().stream()
                .filter(s -> s.getGR_No() != null && s.getGR_No().trim().equalsIgnoreCase(grNo.trim()))
                .findFirst();

        if (optionalStudent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "विद्यार्थी सापडला नाही."));
        }

        Student student = optionalStudent.get();
        Map<String, Object> response = new HashMap<>();
        response.put("grNo", student.getGR_No());
        response.put("fullName", student.getFullName());
        response.put("fatherName", student.getFatherName());
        response.put("motherName", student.getMotherName());
        response.put("adharNo", student.getAdharNo());
        response.put("birthDate", student.getBirthDate());
        response.put("birthplace", student.getBirthplace());
        response.put("standard", student.getStandard());
        response.put("admissionDate", student.getAdmission_Date());
        response.put("penNo", student.getPEN_No());

        boolean exists = leavingCertificateService.isLCExists(grNo.trim());
        response.put("lcExists", exists);
        if (exists) {
            LeavingCertificate existingLC = leavingCertificateService.getLCByGrNo(grNo.trim());
            if (existingLC != null) {
                response.put("lcNumber", existingLC.getLcNumber());
                response.put("lcId", existingLC.getId());
            }
        }

        return ResponseEntity.ok(response);
    }

    // 3. CREATE / SAVE NEW LEAVING CERTIFICATE (नवीन दाखला तयार करा)
    @PostMapping
    public ResponseEntity<?> createLeavingCertificate(@RequestBody LeavingCertificate lc) {
        if (lc.getGrNo() == null || lc.getGrNo().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "कृपया विद्यार्थ्याचा G.R. No. प्रविष्ट करा."));
        }

        String trimmedGrNo = lc.getGrNo().trim();
        lc.setGrNo(trimmedGrNo);

        if (leavingCertificateService.isLCExists(trimmedGrNo)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "या G.R. No. चा शाळा सोडल्याचा दाखला आधीच तयार केलेला आहे!"));
        }

        try {
            LeavingCertificate savedLC = leavingCertificateService.saveLC(lc);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "शाळा सोडल्याचा दाखला यशस्वीरित्या तयार झाला!",
                    "lc", savedLC
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "दाखला सेव्ह करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 4. GET SINGLE LEAVING CERTIFICATE WITH STUDENT DETAILS (प्रिंट व पूर्ण माहितीसाठी)
    @GetMapping("/{id}")
    public ResponseEntity<?> getLeavingCertificateById(@PathVariable Long id) {
        Optional<LeavingCertificate> optionalLC = leavingCertificateService.getLCById(id);
        if (optionalLC.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "शाळा सोडल्याचा दाखला सापडला नाही."));
        }

        LeavingCertificate lc = optionalLC.get();
        Optional<Student> optionalStudent = studentRepo.findAll().stream()
                .filter(s -> s.getGR_No() != null && s.getGR_No().trim().equalsIgnoreCase(lc.getGrNo().trim()))
                .findFirst();

        Map<String, Object> response = new HashMap<>();
        response.put("lc", lc);
        response.put("student", optionalStudent.orElse(null));
        return ResponseEntity.ok(response);
    }

    // 5. UPDATE LEAVING CERTIFICATE (दाखला संपादित करा)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLeavingCertificate(@PathVariable Long id, @RequestBody LeavingCertificate formLC) {
        Optional<LeavingCertificate> optionalLC = leavingCertificateService.getLCById(id);
        if (optionalLC.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "शाळा सोडल्याचा दाखला सापडला नाही."));
        }

        try {
            LeavingCertificate existingLC = optionalLC.get();
            // मूळ grNo सुरक्षित ठेवला आहे
            existingLC.setUid(formLC.getUid());
            existingLC.setNationality(formLC.getNationality());
            existingLC.setMotherTongue(formLC.getMotherTongue());
            existingLC.setReligion(formLC.getReligion());
            existingLC.setCaste(formLC.getCaste());
            existingLC.setBirthTaluka(formLC.getBirthTaluka());
            existingLC.setBirthDistrict(formLC.getBirthDistrict());
            existingLC.setBirthState(formLC.getBirthState());
            existingLC.setBirthDateInWords(formLC.getBirthDateInWords());
            existingLC.setPreviousSchool(formLC.getPreviousSchool());
            existingLC.setAcademicProgress(formLC.getAcademicProgress());
            existingLC.setConduct(formLC.getConduct());
            existingLC.setLeavingDate(formLC.getLeavingDate());
            existingLC.setLastStandard(formLC.getLastStandard());
            existingLC.setLeavingReason(formLC.getLeavingReason());
            existingLC.setRemarks(formLC.getRemarks());
            existingLC.setIssueDate(formLC.getIssueDate());

            LeavingCertificate updatedLC = leavingCertificateService.saveLC(existingLC);
            return ResponseEntity.ok(Map.of(
                    "message", "दाखल्याची माहिती यशस्वीरित्या अपडेट झाली!",
                    "lc", updatedLC
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "दाखला अपडेट करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 6. DELETE LEAVING CERTIFICATE (दाखला डिलीट करा)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLeavingCertificate(@PathVariable Long id) {
        if (leavingCertificateService.getLCById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "शाळा सोडल्याचा दाखला सापडला नाही."));
        }

        leavingCertificateService.deleteLC(id);
        return ResponseEntity.ok(Map.of("message", "दाखल्याची नोंद यशस्वीरित्या डिलीट झाली!"));
    }
}