
 
package com.example.demo.controller;

import com.example.demo.entity.AcademicYear;
import com.example.demo.entity.Student;
import com.example.demo.repo.AcademicYearRepo;
import com.example.demo.repo.StudentRepo;
import com.example.demo.service.AcademicYearService;
import jakarta.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value={"/academic-years"})
public class AcademicController {
    private final AcademicYearRepo academicYearRepo;
    private final AcademicYearService academicYearservice;
    private final StudentRepo studentRepo;

    public AcademicController(AcademicYearRepo academicYearRepo, AcademicYearService academicYearservice, StudentRepo studentRepo) {
        this.academicYearRepo = academicYearRepo;
        this.academicYearservice = academicYearservice;
        this.studentRepo = studentRepo;
    }

    @GetMapping
    public String showAcademicYears(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("academicYears", this.academicYearRepo.findAllByOrderByYearNameDesc());
        return "AcademicYears";
    }

    @PostMapping(value={"/add"})
    public String addAcademicYear(@RequestParam String yearName, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        boolean exists = this.academicYearRepo.findAll().stream().anyMatch(y -> y.getYearName().equals(yearName.trim()));
        if (!exists && !yearName.trim().isEmpty()) {
            AcademicYear year = new AcademicYear();
            year.setYearName(yearName.trim());
            this.academicYearRepo.save(year);
        }
        return "redirect:/academic-years";
    }

    @GetMapping(value={"/{id}/standards"})
    public String showStandards(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        AcademicYear academicYear = this.academicYearservice.getAcademicYearById(id);
        model.addAttribute("academicYear", academicYear);
        // Admission form madhe asleli exact format vapra:
        List<String> standards = Arrays.asList("5 वी", "6 वी", "7 वी", "8 वी", "9 वी", "10 वी");
        model.addAttribute("standards", standards);
        return "Standards";
    }

    @GetMapping(value={"/{id}/standards/{standard}"})
    public String showStudentByStandard(@PathVariable Long id, @PathVariable String standard, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        AcademicYear academicYear = this.academicYearservice.getAcademicYearById(id);

        // 1. Year variations handle kara (e.g., "2026-27" ani "2026-2027")
        String year1 = academicYear.getYearName().trim(); // "2026-27"
        String year2 = year1;
        if (year1.matches("\\d{4}-\\d{2}")) {
            // "2026-27" -> "2026-2027" banva
            year2 = year1.substring(0, 5) + year1.substring(0, 2) + year1.substring(5);
        } else if (year1.matches("\\d{4}-\\d{4}")) {
            // "2026-2027" -> "2026-27" banva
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
        List<Student> students = this.studentRepo.findAll().stream()
                .filter(s -> s.getAcademicYear() != null &&
                        (s.getAcademicYear().trim().equals(y1) || s.getAcademicYear().trim().equals(y2)))
                .filter(s -> s.getStandard() != null &&
                        (s.getStandard().trim().equals(marathiStd) || s.getStandard().trim().equals(englishStd)))
                .toList();

        model.addAttribute("academicYear", academicYear);
        model.addAttribute("standard", standard);
        model.addAttribute("students", students);
        model.addAttribute("totalStudents", students.size());
        return "StudentList";
    }
}
