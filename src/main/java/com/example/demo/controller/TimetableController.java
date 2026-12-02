package com.example.demo.controller;

import com.example.demo.dto.TimetableConfigDTO;
import com.example.demo.entity.ClassTimetable;
import com.example.demo.entity.Teacher;
import com.example.demo.entity.TimetableEntry;
import com.example.demo.entity.TimetableSubject;
import com.example.demo.repo.AcademicYearRepo;
import com.example.demo.repo.ClassTimetableRepo;
import com.example.demo.repo.TeacherRepo;
import com.example.demo.repo.TimetableEntryRepo;
import com.example.demo.repo.TimetableSubjectRepo;
import com.example.demo.service.TimetableGenerationService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/timetable")
public class TimetableController {

    private final AcademicYearRepo academicYearRepo;
    private final TeacherRepo teacherRepo;
    private final ClassTimetableRepo classTimetableRepo;
    private final TimetableSubjectRepo timetableSubjectRepo;
    private final TimetableEntryRepo timetableEntryRepo;
    private final TimetableGenerationService timetableGenerationService;

    public TimetableController(
            AcademicYearRepo academicYearRepo,
            TeacherRepo teacherRepo,
            ClassTimetableRepo classTimetableRepo,
            TimetableSubjectRepo timetableSubjectRepo,
            TimetableEntryRepo timetableEntryRepo,
            TimetableGenerationService timetableGenerationService) {
        this.academicYearRepo = academicYearRepo;
        this.teacherRepo = teacherRepo;
        this.classTimetableRepo = classTimetableRepo;
        this.timetableSubjectRepo = timetableSubjectRepo;
        this.timetableEntryRepo = timetableEntryRepo;
        this.timetableGenerationService = timetableGenerationService;
    }

    @GetMapping
    public String timetablePage(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        this.loadDropdowns(model);
        return "timetable";
    }

    private void loadDropdowns(Model model) {
        model.addAttribute("academicYears", this.academicYearRepo.findAll());
        model.addAttribute("teachers", this.teacherRepo.findAll());
    }

    @PostMapping("/configure")
    @Transactional
    public String saveConfiguration(
            @ModelAttribute TimetableConfigDTO form,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        try {
            if (form.getAcademicYear() == null || form.getAcademicYear().isBlank()
                    || form.getStandard() == null || form.getStandard().isBlank()
                    || form.getClassTeacherId() == null) {
                throw new RuntimeException("Please fill all class details.");
            }
            if (form.getSubjects() == null || form.getSubjects().isEmpty()) {
                throw new RuntimeException("Please add at least one subject.");
            }

            Teacher classTeacher = this.teacherRepo.findById(form.getClassTeacherId())
                    .orElseThrow(() -> new RuntimeException("Class Teacher not found."));

            long totalPeriods = 0L;
            int classTeacherSubjectCount = 0;

            for (TimetableConfigDTO.TimetableSubjectDTO dto : form.getSubjects()) {
                if (dto.getSubjectName() == null || dto.getSubjectName().isBlank()
                        || dto.getTeacherId() == null || dto.getWeeklyPeriods() <= 0) {
                    throw new RuntimeException("Please enter valid subject details.");
                }
                this.teacherRepo.findById(dto.getTeacherId())
                        .orElseThrow(() -> new RuntimeException("Subject Teacher not found."));

                totalPeriods += dto.getWeeklyPeriods();

                if (dto.isClassTeacherSubject()) {
                    classTeacherSubjectCount++;
                    if (!dto.getTeacherId().equals(classTeacher.getId())) {
                        throw new RuntimeException("Class Teacher Subject must be assigned to the selected Class Teacher.");
                    }
                }
            }

            if (totalPeriods != 48L) {
                throw new RuntimeException("Total weekly lectures must be 48. Current total: " + totalPeriods);
            }
            if (classTeacherSubjectCount != 1) {
                throw new RuntimeException("Select exactly one Class Teacher Subject.");
            }

            ClassTimetable classTimetable = this.classTimetableRepo
                    .findByAcademicYearAndStandard(form.getAcademicYear(), form.getStandard())
                    .orElseGet(() -> new ClassTimetable(form.getAcademicYear(), form.getStandard(), classTeacher));

            classTimetable.setClassTeacher(classTeacher);
            this.classTimetableRepo.save(classTimetable);

            this.timetableEntryRepo.deleteByClassTimetableId(classTimetable.getId());
            this.timetableSubjectRepo.deleteByClassTimetableId(classTimetable.getId());

            List<TimetableSubject> subjects = new ArrayList<>();
            for (TimetableConfigDTO.TimetableSubjectDTO dto : form.getSubjects()) {
                Teacher subjectTeacher = this.teacherRepo.findById(dto.getTeacherId())
                        .orElseThrow(() -> new RuntimeException("Teacher not found."));

                TimetableSubject subject = new TimetableSubject(
                        classTimetable,
                        dto.getSubjectName(),
                        false,
                        subjectTeacher,
                        dto.getWeeklyPeriods(),
                        dto.isClassTeacherSubject());
                subjects.add(subject);
            }

            this.timetableSubjectRepo.saveAll(subjects);
            redirectAttributes.addFlashAttribute("success", "Timetable configuration saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/timetable";
    }

    @PostMapping("/generate")
    public String generateTimetable(HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        try {
            this.timetableGenerationService.generateAllTimetables();
            redirectAttributes.addFlashAttribute("success", "All configured timetables generated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/timetable";
    }

    @GetMapping("/view")
    public String viewTimetable(
            @RequestParam(required = false) String viewType,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String standard,
            @RequestParam(required = false) Long teacherId,
            HttpSession session,
            Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        this.loadDropdowns(model);

        List<String> days = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday");
        List<Integer> periods = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);

        // Fixed: String key instead of CallSite
        Map<String, TimetableEntry> timetableGrid = new LinkedHashMap<>();

        model.addAttribute("days", days);
        model.addAttribute("periodNumbers", periods);
        model.addAttribute("viewType", viewType);

        if ("teacher".equals(viewType)) {
            if (teacherId == null) {
                model.addAttribute("error", "Please select a Teacher.");
                return "timetable";
            }
            Teacher teacher = this.teacherRepo.findById(teacherId)
                    .orElseThrow(() -> new RuntimeException("Teacher not found."));

            List<TimetableEntry> entries = this.timetableEntryRepo.findByTimetableSubjectTeacherId(teacherId);
            for (TimetableEntry entry : entries) {
                if (academicYear != null && !academicYear.isBlank()
                        && !academicYear.equals(entry.getClassTimetable().getAcademicYear())) {
                    continue;
                }
                String key = entry.getDayOfWeek() + "-" + entry.getPeriodNumber();
                timetableGrid.put(key, entry);
            }
            model.addAttribute("timetableTitle", "Teacher Timetable - " + teacher.getFullName());
        } else {
            if (academicYear == null || academicYear.isBlank() || standard == null || standard.isBlank()) {
                model.addAttribute("error", "Please select Academic Year and Standard.");
                return "timetable";
            }
            ClassTimetable classTimetable = this.classTimetableRepo
                    .findByAcademicYearAndStandard(academicYear, standard)
                    .orElse(null);

            if (classTimetable == null) {
                model.addAttribute("error", "Timetable configuration not found.");
                return "timetable";
            }

            List<TimetableEntry> entries = this.timetableEntryRepo
                    .findByClassTimetableIdOrderByDayOfWeekAscPeriodNumberAsc(classTimetable.getId());

            for (TimetableEntry entry : entries) {
                String key = entry.getDayOfWeek() + "-" + entry.getPeriodNumber();
                timetableGrid.put(key, entry);
            }
            model.addAttribute("timetableTitle", standard + " - " + academicYear);
        }

        model.addAttribute("timetableGrid", timetableGrid);
        model.addAttribute("academicYear", academicYear);
        model.addAttribute("standard", standard);
        model.addAttribute("teacherId", teacherId);
        return "timetable";
    }

    @PostMapping("/delete")
    @Transactional
    public String deleteTimetable(
            @RequestParam String academicYear,
            @RequestParam String standard,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        try {
            ClassTimetable classTimetable = this.classTimetableRepo
                    .findByAcademicYearAndStandard(academicYear, standard)
                    .orElse(null);

            if (classTimetable == null) {
                redirectAttributes.addFlashAttribute("error", "Timetable not found.");
                return "redirect:/admin/timetable";
            }

            Long timetableId = classTimetable.getId();
            this.timetableEntryRepo.deleteByClassTimetableId(timetableId);
            this.timetableSubjectRepo.deleteByClassTimetableId(timetableId);
            this.classTimetableRepo.delete(classTimetable);

            redirectAttributes.addFlashAttribute("success",
                    "Timetable deleted successfully for " + standard + " - " + academicYear);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Unable to delete timetable: " + e.getMessage());
        }
        return "redirect:/admin/timetable";
    }
}