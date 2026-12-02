package com.example.demo.controller;



import com.example.demo.entity.Student;
import com.example.demo.repo.AcademicYearRepo;
import com.example.demo.repo.StudentRepo;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admissions")
public class AdmissionController {

    private final StudentRepo studentRepo;
    private final AcademicYearRepo academicYearRepo;

    // Photo upload folder path
    private final String UPLOAD_DIR = "src/main/resources/static/uploads/students/";

    public AdmissionController(StudentRepo studentRepo, AcademicYearRepo academicYearRepo) {
        this.studentRepo = studentRepo;
        this.academicYearRepo = academicYearRepo;
    }

    // 1. Admission Form dakhavnyasathi
    @GetMapping
    public String showAdmissionForm(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        model.addAttribute("student", new Student());
        model.addAttribute("academicYears", academicYearRepo.findAllByOrderByYearNameDesc());

        // AcademicController madhe asleli exact Marathi standards list
        List<String> standards = Arrays.asList("५ वी", "६ वी", "७ वी", "८ वी", "९ वी", "१० वी");
        model.addAttribute("standards", standards);

        return "Admissions"; // Tumchya HTML file che naav (e.g. Admissions.html)
    }

    // 2. Student Admission Save karnyasathi
    @PostMapping("/save")
    public String saveAdmission(
            @ModelAttribute("student") Student student,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        // Duplicate GR No check
        if (studentRepo.findStudentByGrNo(student.getGR_No().trim()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "हा G.R. No. आधीच नोंदवलेला आहे!");
            return "redirect:/admissions";
        }

        try {
            // Trim strings to avoid space mismatch
            student.setGR_No(student.getGR_No().trim());
            if (student.getAcademicYear() != null) {
                student.setAcademicYear(student.getAcademicYear().trim());
            }
            if (student.getStandard() != null) {
                student.setStandard(student.getStandard().trim());
            }

            // BirthDate varun automatic Age calculate kara (jar user ne takle nasel tar)
            if (student.getBirthDate() != null && student.getAge() == 0) {
                int calculatedAge = Period.between(student.getBirthDate(), LocalDate.now()).getYears();
                student.setAge(calculatedAge);
            }

            // Admission Date default aajchi theva (jar empty asel tar)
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

            studentRepo.save(student);
            redirectAttributes.addFlashAttribute("success", "विद्यार्थ्याची प्रवेश नोंद यशस्वीरित्या पूर्ण झाली!");

        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "फोटो अपलोड करताना त्रुटी आली: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "माहिती सेव्ह करताना त्रुटी आली: " + e.getMessage());
        }

        return "redirect:/admissions";
    }
}