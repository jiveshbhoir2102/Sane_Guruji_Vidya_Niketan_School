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

import com.example.demo.entity.Teacher;
import com.example.demo.service.TeacherService;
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
@RequestMapping(value={"/admin/teachers"})
public class TeacherController {
    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String getAllTeachers(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("teachers", this.teacherService.getAllTeachers());
        return "TeacherList";
    }

    @GetMapping(value={"/details/{id}"})
    public String getTeacherDetails(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("teacher", (Object)this.teacherService.getTeacherById(id));
        return "TeacherDetails";
    }

    @GetMapping(value={"/add"})
    public String showAddTeacherForm(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("teacher", (Object)new Teacher());
        return "AddTeacher";
    }

    @PostMapping(value={"/save"})
    public String saveTeacher(@ModelAttribute Teacher teacher, @RequestParam(value="photoFile") MultipartFile photoFile, Model model, HttpSession session) throws IOException {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        if (photoFile.isEmpty()) {
            model.addAttribute("error", (Object)"\u0915\u0943\u092a\u092f\u093e \u0936\u093f\u0915\u094d\u0937\u0915\u093e\u0902\u091a\u093e \u092b\u094b\u091f\u094b \u0928\u093f\u0935\u0921\u093e.");
            return "AddTeacher";
        }
        if (photoFile.getSize() > 0x200000L) {
            model.addAttribute("error", (Object)"\u092b\u094b\u091f\u094b\u091a\u093e \u0906\u0915\u093e\u0930 2 MB \u092a\u0947\u0915\u094d\u0937\u093e \u0915\u092e\u0940 \u0905\u0938\u093e\u0935\u093e.");
            return "AddTeacher";
        }
        String originalName = photoFile.getOriginalFilename();
        if (originalName == null || !originalName.matches("(?i)^.+\\.(jpg|jpeg|png)$")) {
            model.addAttribute("error", (Object)"\u092b\u0915\u094d\u0924 JPG, JPEG \u0915\u093f\u0902\u0935\u093e PNG \u092b\u094b\u091f\u094b \u0928\u093f\u0935\u0921\u093e.");
            return "AddTeacher";
        }
        String contentType = photoFile.getContentType();
        if (contentType == null || !contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
            model.addAttribute("error", (Object)"\u0905\u0935\u0948\u0927 \u092b\u094b\u091f\u094b \u092b\u093e\u0907\u0932 \u0906\u0939\u0947.");
            return "AddTeacher";
        }
        String extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        String fileName = UUID.randomUUID().toString() + extension;
        Path uploadPath = Paths.get("uploads", "teachers").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath, new FileAttribute[0]);
        Path filePath = uploadPath.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadPath)) {
            model.addAttribute("error", (Object)"Invalid File Path.");
            return "AddTeacher";
        }
        photoFile.transferTo(filePath);
        teacher.setPhoto("/teacher-photos/" + fileName);
        this.teacherService.saveTeacher(teacher);
        return "redirect:/admin/teachers";
    }

    @PostMapping(value={"/update/{id}"})
    public String updateTeacher(@PathVariable Long id, @ModelAttribute Teacher teacher, @RequestParam(value="photoFile", required=false) MultipartFile photoFile, HttpSession session, RedirectAttributes redirectAttributes) throws IOException {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        if (photoFile != null && !photoFile.isEmpty()) {
            if (photoFile.getSize() > 0x200000L) {
                redirectAttributes.addFlashAttribute("error", (Object)"\u092b\u094b\u091f\u094b 2 MB \u092a\u0947\u0915\u094d\u0937\u093e \u0915\u092e\u0940 \u0905\u0938\u093e\u0935\u093e.");
                return "redirect:/admin/teachers";
            }
            String originalName = photoFile.getOriginalFilename();
            if (originalName == null || !originalName.matches("(?i)^.+\\.(jpg|jpeg|png)$")) {
                redirectAttributes.addFlashAttribute("error", (Object)"\u092b\u0915\u094d\u0924 JPG, JPEG \u0915\u093f\u0902\u0935\u093e PNG \u092b\u094b\u091f\u094b \u0928\u093f\u0935\u0921\u093e.");
                return "redirect:/admin/teachers";
            }
            String contentType = photoFile.getContentType();
            if (contentType == null || !contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
                redirectAttributes.addFlashAttribute("error", (Object)"\u0905\u0935\u0948\u0927 \u092b\u094b\u091f\u094b \u092b\u093e\u0907\u0932 \u0906\u0939\u0947.");
                return "redirect:/admin/teachers";
            }
            String extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            String fileName = UUID.randomUUID().toString() + extension;
            Path uploadPath = Paths.get("uploads", "teachers").toAbsolutePath().normalize();
            Files.createDirectories(uploadPath, new FileAttribute[0]);
            Path filePath = uploadPath.resolve(fileName).normalize();
            if (!filePath.startsWith(uploadPath)) {
                redirectAttributes.addFlashAttribute("error", (Object)"\u0905\u0935\u0948\u0927 \u092b\u093e\u0907\u0932 \u092a\u0925.");
                return "redirect:/admin/teachers";
            }
            photoFile.transferTo(filePath);
            teacher.setPhoto("/teacher-photos/" + fileName);
        }
        this.teacherService.updateTeacher(id, teacher);
        redirectAttributes.addFlashAttribute("success", (Object)"\u0936\u093f\u0915\u094d\u0937\u0915\u093e\u0902\u091a\u0940 \u092e\u093e\u0939\u093f\u0924\u0940 \u092f\u0936\u0938\u094d\u0935\u0940\u0930\u0940\u0924\u094d\u092f\u093e \u0905\u092a\u0921\u0947\u091f \u091d\u093e\u0932\u0940.");
        return "redirect:/admin/teachers";
    }

    @PostMapping(value={"/delete/{id}"})
    public String deleteTeacher(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        this.teacherService.deleteTeacher(id);
        redirectAttributes.addFlashAttribute("success", (Object)"\u0936\u093f\u0915\u094d\u0937\u0915\u093e\u091a\u0940 \u0928\u094b\u0902\u0926 Delete \u091d\u093e\u0932\u0940.");
        return "redirect:/admin/teachers";
    }
}
