/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.http.HttpSession
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.ModelAttribute
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.multipart.MultipartFile
 *  org.springframework.web.servlet.mvc.support.RedirectAttributes
 */
package com.example.demo.controller;

import com.example.demo.entity.Student;
import com.example.demo.service.StudentService;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping(value={"/admin/admission"})
public class StudentController {
    private final StudentService studentservice;

    public StudentController(StudentService studentservice) {
        this.studentservice = studentservice;
    }

    @GetMapping
    public String getAdmissionForm(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("student", (Object)new Student());
        return "AdmissionStudent";
    }

    @GetMapping(value={"/details/{id}"})
    public String viewStudentDetails(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("student", (Object)this.studentservice.getStudentById(id));
        return "StudentDetails";
    }

    @GetMapping(value={"/add"})
    public String showAdmissionStudent(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("student", (Object)new Student());
        return "AdmissionStudent";
    }

    @PostMapping(value={"/save"})
    public String saveStudent(@ModelAttribute Student student, @RequestParam(value="photoFile") MultipartFile photoFile, Model model, HttpSession session, RedirectAttributes redirectAttributes) throws IOException {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        if (photoFile.isEmpty()) {
            model.addAttribute("error", (Object)"\u0915\u0943\u092a\u092f\u093e \u0935\u093f\u0926\u094d\u092f\u093e\u0930\u094d\u0925\u094d\u092f\u093e\u091a\u093e \u092b\u094b\u091f\u094b \u0928\u093f\u0935\u0921\u093e.");
            model.addAttribute("student", (Object)student);
            return "AdmissionStudent";
        }
        if (photoFile.getSize() > 0x200000L) {
            model.addAttribute("error", (Object)"\u092b\u094b\u091f\u094b\u091a\u093e \u0906\u0915\u093e\u0930 2 MB \u092a\u0947\u0915\u094d\u0937\u093e \u0915\u092e\u0940 \u0905\u0938\u093e\u0935\u093e.");
            model.addAttribute("student", (Object)student);
            return "AdmissionStudent";
        }
        String originalName = photoFile.getOriginalFilename();
        if (originalName == null || !originalName.matches("(?i)^.+\\.(jpg|jpeg|png)$")) {
            model.addAttribute("error", (Object)"\u092b\u0915\u094d\u0924 JPG, JPEG \u0915\u093f\u0902\u0935\u093e PNG \u092b\u094b\u091f\u094b \u0928\u093f\u0935\u0921\u093e.");
            model.addAttribute("student", (Object)student);
            return "AdmissionStudent";
        }
        String contentType = photoFile.getContentType();
        if (contentType == null || !contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
            model.addAttribute("error", (Object)"\u0905\u0935\u0948\u0927 \u092b\u094b\u091f\u094b \u092b\u093e\u0907\u0932 \u0906\u0939\u0947.");
            model.addAttribute("student", (Object)student);
            return "AdmissionStudent";
        }
        String extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        String fileName = UUID.randomUUID().toString() + extension;
        Path uploadPath = Paths.get("uploads", "students").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath, new FileAttribute[0]);
        Path filePath = uploadPath.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadPath)) {
            model.addAttribute("error", (Object)"Invalid File Path.");
            model.addAttribute("student", (Object)student);
            return "AdmissionStudent";
        }
        photoFile.transferTo(filePath);
        student.setPhoto("/student-photos/" + fileName);
        this.studentservice.saveStudent(student);
        redirectAttributes.addFlashAttribute("success", (Object)"\u0935\u093f\u0926\u094d\u092f\u093e\u0930\u094d\u0925\u094d\u092f\u093e\u091a\u0940 \u092a\u094d\u0930\u0935\u0947\u0936 \u0928\u094b\u0902\u0926 \u092f\u0936\u0938\u094d\u0935\u0940 \u091d\u093e\u0932\u0940.");
        return "redirect:/admin/admission";
    }

    @GetMapping(value={"/edit/{id}"})
    public String editStudent(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("student", (Object)this.studentservice.getStudentById(id));
        return "AdmissionStudent";
    }

    @PostMapping(value={"/update/{id}"})
    public String updateStudent(@PathVariable Long id, @ModelAttribute Student updatedStudent, @RequestParam(value="photoFile", required=false) MultipartFile photoFile, Model model, HttpSession session, RedirectAttributes redirectAttributes) throws IOException {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        Student existingStudent = this.studentservice.getStudentById(id);
        if (photoFile != null && !photoFile.isEmpty()) {
            if (photoFile.getSize() > 0x200000L) {
                model.addAttribute("error", (Object)"\u092b\u094b\u091f\u094b\u091a\u093e \u0906\u0915\u093e\u0930 2 MB \u092a\u0947\u0915\u094d\u0937\u093e \u0915\u092e\u0940 \u0905\u0938\u093e\u0935\u093e.");
                model.addAttribute("student", (Object)existingStudent);
                return "AdmissionStudent";
            }
            String originalName = photoFile.getOriginalFilename();
            if (originalName == null || !originalName.matches("(?i)^.+\\.(jpg|jpeg|png)$")) {
                model.addAttribute("error", (Object)"\u092b\u0915\u094d\u0924 JPG, JPEG \u0915\u093f\u0902\u0935\u093e PNG \u092b\u094b\u091f\u094b \u0928\u093f\u0935\u0921\u093e.");
                model.addAttribute("student", (Object)existingStudent);
                return "AdmissionStudent";
            }
            String contentType = photoFile.getContentType();
            if (contentType == null || !contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
                model.addAttribute("error", (Object)"\u0905\u0935\u0948\u0927 \u092b\u094b\u091f\u094b \u092b\u093e\u0907\u0932 \u0906\u0939\u0947.");
                model.addAttribute("student", (Object)existingStudent);
                return "AdmissionStudent";
            }
            String extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            String fileName = UUID.randomUUID().toString() + extension;
            Path uploadPath = Paths.get("uploads", "students").toAbsolutePath().normalize();
            Files.createDirectories(uploadPath, new FileAttribute[0]);
            Path filePath = uploadPath.resolve(fileName).normalize();
            if (!filePath.startsWith(uploadPath)) {
                model.addAttribute("error", (Object)"Invalid File Path.");
                model.addAttribute("student", (Object)existingStudent);
                return "AdmissionStudent";
            }
            photoFile.transferTo(filePath);
            updatedStudent.setPhoto("/student-photos/" + fileName);
        }
        this.studentservice.updateStudent(id, updatedStudent);
        redirectAttributes.addFlashAttribute("success", (Object)"\u0935\u093f\u0926\u094d\u092f\u093e\u0930\u094d\u0925\u094d\u092f\u093e\u091a\u0940 \u092e\u093e\u0939\u093f\u0924\u0940 \u092f\u0936\u0938\u094d\u0935\u0940\u092a\u0923\u0947 Update \u091d\u093e\u0932\u0940.");
        return "redirect:/admin/admission";
    }

    @PostMapping(value={"/delete/{id}"})
    public String deleteStudent(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        this.studentservice.deleteStudent(id);
        redirectAttributes.addFlashAttribute("success", (Object)"\u0935\u093f\u0926\u094d\u092f\u093e\u0930\u094d\u0925\u094d\u092f\u093e\u091a\u0940 \u0928\u094b\u0902\u0926 Delete \u091d\u093e\u0932\u0940.");
        return "redirect:/admin/admission";
    }
}
