/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.ModelAttribute
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.example.demo.controller;

import com.example.demo.entity.BonafideCertificate;
import com.example.demo.entity.LeavingCertificate;
import com.example.demo.entity.Student;
import com.example.demo.repo.BonafideCertificateRepo;
import com.example.demo.repo.LeavingCertficateRepo;
import com.example.demo.repo.StudentRepo;
import com.example.demo.util.DateToWordsConverter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/admin/bonafide"})
public class BonafideCertificateController {
    private final BonafideCertificateRepo bonafideRepo;
    private final StudentRepo studentRepo;
    private final LeavingCertficateRepo lcRepo;

    public BonafideCertificateController(BonafideCertificateRepo bonafideRepo, StudentRepo studentRepo, LeavingCertficateRepo lcRepo) {
        this.bonafideRepo = bonafideRepo;
        this.studentRepo = studentRepo;
        this.lcRepo = lcRepo;
    }

    @GetMapping
    public String list(Model model) {
        List list = this.bonafideRepo.findAll();
        model.addAttribute("bonafideList", (Object)list);
        System.out.println("Total Bonafide Certificates: " + list.size());
        return "BonafideList";
    }

    @GetMapping(value={"/fetch/{grNo}"})
    @ResponseBody
    public Map<String, Object> fetchStudent(@PathVariable String grNo) {
        Student student = this.studentRepo.findStudentByGrNo(grNo).orElseThrow(() -> new RuntimeException("Student not found"));
        LeavingCertificate lc = this.lcRepo.findByGrNo(grNo);
        HashMap<String, Object> data = new HashMap<String, Object>();
        data.put("grNo", student.getGR_No());
        data.put("studentName", student.getFullName());
        data.put("birthDate", student.getBirthDate());
        data.put("birthplace", student.getBirthplace());
        data.put("photo", student.getPhoto());
        data.put("standard", student.getStandard());
        data.put("caste", lc != null ? lc.getCaste() : "");
        return data;
    }

    @PostMapping(value={"/save"})
    public String save(@ModelAttribute BonafideCertificate bonafide) {
        if (bonafide.getIssueDate() == null) {
            bonafide.setIssueDate(LocalDate.now());
        }
        this.bonafideRepo.save(bonafide);
        return "redirect:/admin/bonafide";
    }

    @GetMapping(value={"/view/{id}"})
    public String view(@PathVariable Long id, Model model) {
        BonafideCertificate bonafide = (BonafideCertificate)this.bonafideRepo.findById(id).orElseThrow(() -> new RuntimeException("Certificate not found"));
        model.addAttribute("bonafide", (Object)bonafide);
        Student student = this.studentRepo.findStudentByGrNo(bonafide.getGrNo()).orElse(null);
        model.addAttribute("studentStandard", (Object)(student != null ? student.getStandard() : ""));
        model.addAttribute("birthDateWords", (Object)DateToWordsConverter.convert(bonafide.getBirthDate()));
        return "BonafideView";
    }

    @PostMapping(value={"/update/{id}"})
    public String updateBonafide(@PathVariable Long id, @ModelAttribute BonafideCertificate bonafide) {
        BonafideCertificate existing = (BonafideCertificate)this.bonafideRepo.findById(id).orElseThrow(() -> new RuntimeException("Certificate not found"));
        existing.setGrNo(bonafide.getGrNo());
        existing.setStudentName(bonafide.getStudentName());
        existing.setBirthDate(bonafide.getBirthDate());
        existing.setCaste(bonafide.getCaste());
        existing.setBirthplace(bonafide.getBirthplace());
        existing.setIssueDate(bonafide.getIssueDate());
        existing.setPhoto(bonafide.getPhoto());
        this.bonafideRepo.save(existing);
        return "redirect:/admin/bonafide";
    }

    @PostMapping(value={"/delete/{id}"})
    public String delete(@PathVariable Long id) {
        this.bonafideRepo.deleteById(id);
        return "redirect:/admin/bonafide";
    }

    @GetMapping(value={"/print/{id}"})
    public String print(@PathVariable Long id, Model model) {
        BonafideCertificate bonafide = (BonafideCertificate)this.bonafideRepo.findById(id).orElseThrow(() -> new RuntimeException("Certificate not found"));
        model.addAttribute("bonafide", (Object)bonafide);
        Student student = this.studentRepo.findStudentByGrNo(bonafide.getGrNo()).orElse(null);
        model.addAttribute("studentStandard", (Object)(student != null ? student.getStandard() : ""));
        model.addAttribute("birthDateWords", (Object)DateToWordsConverter.convert(bonafide.getBirthDate()));
        model.addAttribute("autoPrint", (Object)true);
        return "BonafideView";
    }
}
