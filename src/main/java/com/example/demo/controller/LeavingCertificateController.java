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
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.example.demo.controller;

import com.example.demo.entity.LeavingCertificate;
import com.example.demo.entity.Student;
import com.example.demo.repo.StudentRepo;
import com.example.demo.service.LeavingCertificateService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/admin/leaving-certificate"})
public class LeavingCertificateController {
    private final StudentRepo studentRepo;
    private final LeavingCertificateService leavingCertificateService;

    public LeavingCertificateController(StudentRepo studentRepo, LeavingCertificateService leavingCertificateService) {
        this.studentRepo = studentRepo;
        this.leavingCertificateService = leavingCertificateService;
    }

    @GetMapping
    public String showLCList(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("lcList", this.leavingCertificateService.getAllLC());
        return "CertificateList";
    }

    @GetMapping(value={"/new"})
    public String showNewLCForm(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("lc", (Object)new LeavingCertificate());
        model.addAttribute("savedLC", (Object)false);
        return "LeavingCertificate";
    }

    @GetMapping(value={"/search/{grNo}"})
    @ResponseBody
    public Map<String, Object> searchStudent(@PathVariable String grNo, HttpSession session) {
        LeavingCertificate existingLC;
        HashMap<String, Object> response = new HashMap<String, Object>();
        if (session.getAttribute("admin") == null) {
            response.put("error", "Unauthorized");
            return response;
        }
        Optional<Student> optionalStudent = this.studentRepo.findAll().stream().filter(s -> s.getGR_No() != null && s.getGR_No().equalsIgnoreCase(grNo)).findFirst();
        if (optionalStudent.isEmpty()) {
            response.put("error", "\u0935\u093f\u0926\u094d\u092f\u093e\u0930\u094d\u0925\u0940 \u0938\u093e\u092a\u0921\u0932\u093e \u0928\u093e\u0939\u0940.");
            return response;
        }
        Student student = optionalStudent.get();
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
        boolean exists = this.leavingCertificateService.isLCExists(grNo);
        response.put("lcExists", exists);
        if (exists && (existingLC = this.leavingCertificateService.getLCByGrNo(grNo)) != null) {
            response.put("lcNumber", existingLC.getLcNumber());
        }
        return response;
    }

    @PostMapping(value={"/save"})
    public String saveLC(@ModelAttribute(value="lc") LeavingCertificate lc, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        if (lc.getGrNo() == null || lc.getGrNo().isBlank()) {
            return "redirect:/admin/leaving-certificate/new";
        }
        if (this.leavingCertificateService.isLCExists(lc.getGrNo())) {
            return "redirect:/admin/leaving-certificate/new?exists";
        }
        LeavingCertificate savedLC = this.leavingCertificateService.saveLC(lc);
        return "redirect:/admin/leaving-certificate/view/" + savedLC.getId();
    }

    @GetMapping(value={"/view/{id}"})
    public String viewLC(@PathVariable Long id, @RequestParam(defaultValue="false") boolean print, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        Optional<LeavingCertificate> optionalLC = this.leavingCertificateService.getLCById(id);
        if (optionalLC.isEmpty()) {
            return "redirect:/admin/leaving-certificate";
        }
        LeavingCertificate lc = optionalLC.get();
        Optional<Student> optionalStudent = this.studentRepo.findAll().stream().filter(s -> s.getGR_No() != null && s.getGR_No().equalsIgnoreCase(lc.getGrNo())).findFirst();
        if (optionalStudent.isEmpty()) {
            return "redirect:/admin/leaving-certificate";
        }
        model.addAttribute("lc", (Object)lc);
        model.addAttribute("student", (Object)optionalStudent.get());
        model.addAttribute("savedLC", (Object)true);
        model.addAttribute("autoPrint", (Object)print);
        return "LeavingCertificate";
    }

    @PostMapping(value={"/delete/{id}"})
    public String deleteLC(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        this.leavingCertificateService.deleteLC(id);
        return "redirect:/admin/leaving-certificate";
    }

    @PostMapping(value={"/update/{id}"})
    public String updateLC(@PathVariable Long id, @ModelAttribute(value="lc") LeavingCertificate formLC, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        LeavingCertificate existingLC = this.leavingCertificateService.getLCById(id).orElseThrow(() -> new RuntimeException("LC not found"));
        String existingGrNo = existingLC.getGrNo();
        existingLC.setGrNo(existingGrNo);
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
        this.leavingCertificateService.saveLC(existingLC);
        return "redirect:/admin/leaving-certificate";
    }
}
