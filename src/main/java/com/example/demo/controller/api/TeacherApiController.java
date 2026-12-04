package com.example.demo.controller.api;

import com.example.demo.entity.Teacher;
import com.example.demo.service.TeacherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/teachers")
@CrossOrigin(origins = "*")
public class TeacherApiController {

    private final TeacherService teacherService;

    public TeacherApiController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    // 1. GET ALL TEACHERS
    @GetMapping
    public ResponseEntity<List<Teacher>> getAllTeachers() {
        return ResponseEntity.ok(this.teacherService.getAllTeachers());
    }

    // 2. GET TEACHER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getTeacherById(@PathVariable Long id) {
        Teacher teacher = this.teacherService.getTeacherById(id);
        if (teacher == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "शिक्षक सापडले नाहीत (Teacher not found)"));
        }
        return ResponseEntity.ok(teacher);
    }

    // 3. ADD NEW TEACHER WITH PHOTO (Multipart Form-Data)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addTeacher(
            @ModelAttribute Teacher teacher,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile) {
        try {
            if (photoFile == null || photoFile.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "कृपया शिक्षकांचा फोटो निवडा."));
            }

            String validationError = validatePhoto(photoFile);
            if (validationError != null) {
                return ResponseEntity.badRequest().body(Map.of("error", validationError));
            }

            String savedPhotoUrl = savePhotoFile(photoFile);
            teacher.setPhoto(savedPhotoUrl);

            Teacher savedTeacher = this.teacherService.saveTeacher(teacher);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTeacher);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "फोटो अपलोड करताना तांत्रिक अडचण आली: " + e.getMessage()));
        }
    }

    // 4. UPDATE TEACHER WITH OPTIONAL PHOTO
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateTeacher(
            @PathVariable Long id,
            @ModelAttribute Teacher teacher,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile) {
        try {
            if (photoFile != null && !photoFile.isEmpty()) {
                String validationError = validatePhoto(photoFile);
                if (validationError != null) {
                    return ResponseEntity.badRequest().body(Map.of("error", validationError));
                }

                String savedPhotoUrl = savePhotoFile(photoFile);
                teacher.setPhoto(savedPhotoUrl);
            }

            Teacher updatedTeacher = this.teacherService.updateTeacher(id, teacher);
            return ResponseEntity.ok(Map.of(
                    "message", "शिक्षकांची माहिती यशस्वीरित्या अपडेट झाली.",
                    "teacher", updatedTeacher
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "फोटो अपडेट करताना अडचण आली: " + e.getMessage()));
        }
    }

    // 5. DELETE TEACHER
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTeacher(@PathVariable Long id) {
        this.teacherService.deleteTeacher(id);
        return ResponseEntity.ok(Map.of("message", "शिक्षकाची नोंद Delete झाली."));
    }

    // --- Helper Methods (फोटो तपासणी व सेव्ह करण्यासाठी) ---

    private String validatePhoto(MultipartFile photoFile) {
        if (photoFile.getSize() > 2097152L) { // 2 MB
            return "फोटोचा आकार 2 MB पेक्षा कमी असावा.";
        }
        String originalName = photoFile.getOriginalFilename();
        if (originalName == null || !originalName.matches("(?i)^.+\\.(jpg|jpeg|png)$")) {
            return "फक्त JPG, JPEG किंवा PNG फोटो निवडा.";
        }
        String contentType = photoFile.getContentType();
        if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
            return "अवैध फोटो फाईल आहे.";
        }
        return null;
    }

    private String savePhotoFile(MultipartFile photoFile) throws IOException {
        String originalName = photoFile.getOriginalFilename();
        String extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        String fileName = UUID.randomUUID().toString() + extension;

        Path uploadPath = Paths.get("uploads", "teachers").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadPath)) {
            throw new IllegalArgumentException("अवैध फाईल पथ (Invalid File Path).");
        }

        photoFile.transferTo(filePath);
        return "/teacher-photos/" + fileName;
    }
}