package com.example.demo.controller.api;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/timetable")
@CrossOrigin(origins = "*")
public class TimeTableApiController {

    private final AcademicYearRepo academicYearRepo;
    private final TeacherRepo teacherRepo;
    private final ClassTimetableRepo classTimetableRepo;
    private final TimetableSubjectRepo timetableSubjectRepo;
    private final TimetableEntryRepo timetableEntryRepo;
    private final TimetableGenerationService timetableGenerationService;

    public TimeTableApiController(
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

    // 1. GET FORM / DROPDOWN METADATA (शैक्षणिक वर्षे, शिक्षक, दिवस व तासिका)
    @GetMapping("/metadata")
    public ResponseEntity getTimetableMetadata() {
        Map<String, Object> data = new HashMap<>();
        data.put("academicYears", academicYearRepo.findAll());
        data.put("teachers", teacherRepo.findAll());
        data.put("standards", List.of("५ वी", "६ वी", "७ वी", "८ वी", "९ वी", "१० वी"));
        data.put("days", List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"));
        data.put("periodNumbers", List.of(1, 2, 3, 4, 5, 6, 7, 8, 9));
        return ResponseEntity.ok(data);
    }

    // 2. GET ALL CONFIGURED CLASS TIMETABLES (सर्व कॉन्फिगर केलेले वर्ग)
    @GetMapping("/configurations")
    public ResponseEntity<List<ClassTimetable>> getAllConfigurations() {
        return ResponseEntity.ok(classTimetableRepo.findAll());
    }

    // 3. SAVE TIMETABLE CONFIGURATION (वेळापत्रक विषय व शिक्षक कॉन्फिगर करा)
    @PostMapping("/configure")
    @Transactional
    public ResponseEntity<?> saveConfiguration(@RequestBody TimetableConfigDTO form) {
        try {
            if (form.getAcademicYear() == null || form.getAcademicYear().isBlank()
                    || form.getStandard() == null || form.getStandard().isBlank()
                    || form.getClassTeacherId() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "कृपया शैक्षणिक वर्ष, इयत्ता आणि वर्गशिक्षक निवडा."));
            }
            if (form.getSubjects() == null || form.getSubjects().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "कृपया किमान एक विषय जोडा."));
            }

            Teacher classTeacher = teacherRepo.findById(form.getClassTeacherId())
                    .orElseThrow(() -> new RuntimeException("Class Teacher सापडला नाही."));

            long totalPeriods = 0L;
            int classTeacherSubjectCount = 0;

            for (TimetableConfigDTO.TimetableSubjectDTO dto : form.getSubjects()) {
                if (dto.getSubjectName() == null || dto.getSubjectName().isBlank()
                        || dto.getTeacherId() == null || dto.getWeeklyPeriods() <= 0) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "सर्व विषयांची नावे, शिक्षक आणि तासिका अचूक भरा."));
                }

                teacherRepo.findById(dto.getTeacherId())
                        .orElseThrow(() -> new RuntimeException("Subject Teacher सापडला नाही."));

                totalPeriods += dto.getWeeklyPeriods();

                if (dto.isClassTeacherSubject()) {
                    classTeacherSubjectCount++;
                    if (!dto.getTeacherId().equals(classTeacher.getId())) {
                        return ResponseEntity.badRequest()
                                .body(Map.of("error", "वर्गशिक्षकाचा मुख्य विषय निवडलेल्या वर्गशिक्षकालाच नेमलेला असावा."));
                    }
                }
            }

            if (totalPeriods != 48L) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "आठवड्याच्या एकूण तासिका 48 असणे आवश्यक आहे. सध्याची बेरीज: " + totalPeriods));
            }
            if (classTeacherSubjectCount != 1) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "फक्त एकच वर्गशिक्षक विषय (Class Teacher Subject) निवडा."));
            }

            ClassTimetable classTimetable = classTimetableRepo
                    .findByAcademicYearAndStandard(form.getAcademicYear().trim(), form.getStandard().trim())
                    .orElseGet(() -> new ClassTimetable(
                            form.getAcademicYear().trim(),
                            form.getStandard().trim(),
                            classTeacher));

            classTimetable.setClassTeacher(classTeacher);
            classTimetableRepo.save(classTimetable);

            timetableEntryRepo.deleteByClassTimetableId(classTimetable.getId());
            timetableSubjectRepo.deleteByClassTimetableId(classTimetable.getId());

            List<TimetableSubject> subjects = new ArrayList<>();
            for (TimetableConfigDTO.TimetableSubjectDTO dto : form.getSubjects()) {
                Teacher subjectTeacher = teacherRepo.findById(dto.getTeacherId())
                        .orElseThrow(() -> new RuntimeException("Teacher सापडला नाही."));

                TimetableSubject subject = new TimetableSubject(
                        classTimetable,
                        dto.getSubjectName().trim(),
                        false,
                        subjectTeacher,
                        dto.getWeeklyPeriods(),
                        dto.isClassTeacherSubject());
                subjects.add(subject);
            }

            List<TimetableSubject> savedSubjects = timetableSubjectRepo.saveAll(subjects);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "वेळापत्रक कॉन्फिगरेशन यशस्वीरित्या सेव्ह झाले!",
                    "classTimetable", classTimetable,
                    "subjects", savedSubjects
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // 4. GENERATE ALL TIMETABLES (सर्व वर्गांचे वेळापत्रक आपोआप तयार करा)
    @PostMapping("/generate")
    public ResponseEntity<?> generateTimetable() {
        try {
            timetableGenerationService.generateAllTimetables();
            return ResponseEntity.ok(Map.of(
                    "message", "सर्व कॉन्फिगर केलेल्या वर्गांचे वेळापत्रक यशस्वीरित्या तयार झाले!"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "वेळापत्रक तयार करताना त्रुटी आली: " + e.getMessage()));
        }
    }

    // 5. VIEW TIMETABLE (वर्गनिहाय किंवा शिक्षकनिहाय वेळापत्रक पहा)
    @GetMapping("/view")
    public ResponseEntity<?> viewTimetable(
            @RequestParam(defaultValue = "class") String viewType,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String standard,
            @RequestParam(required = false) Long teacherId) {

        Map<String, TimetableEntry> timetableGrid = new LinkedHashMap<>();
        Map<String, Object> response = new HashMap<>();
        response.put("viewType", viewType);

        if ("teacher".equalsIgnoreCase(viewType)) {
            if (teacherId == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "कृपया शिक्षक (teacherId) निवडा."));
            }

            Optional<Teacher> optionalTeacher = teacherRepo.findById(teacherId);
            if (optionalTeacher.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "शिक्षक सापडला नाही."));
            }

            Teacher teacher = optionalTeacher.get();
            List<TimetableEntry> entries = timetableEntryRepo.findByTimetableSubjectTeacherId(teacherId);

            for (TimetableEntry entry : entries) {
                if (academicYear != null && !academicYear.isBlank()
                        && !academicYear.trim().equals(entry.getClassTimetable().getAcademicYear())) {
                    continue;
                }
                String key = entry.getDayOfWeek() + "-" + entry.getPeriodNumber();
                timetableGrid.put(key, entry);
            }

            response.put("timetableTitle", "Teacher Timetable - " + teacher.getFullName());
            response.put("teacher", teacher);
            response.put("timetableGrid", timetableGrid);
            return ResponseEntity.ok(response);

        } else {
            if (academicYear == null || academicYear.isBlank() || standard == null || standard.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "कृपया शैक्षणिक वर्ष (academicYear) आणि इयत्ता (standard) निवडा."));
            }

            Optional<ClassTimetable> optionalClassTimetable = classTimetableRepo
                    .findByAcademicYearAndStandard(academicYear.trim(), standard.trim());

            if (optionalClassTimetable.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "या वर्गाचे वेळापत्रक कॉन्फिगरेशन सापडले नाही."));
            }

            ClassTimetable classTimetable = optionalClassTimetable.get();
            List<TimetableEntry> entries = timetableEntryRepo
                    .findByClassTimetableIdOrderByDayOfWeekAscPeriodNumberAsc(classTimetable.getId());

            for (TimetableEntry entry : entries) {
                String key = entry.getDayOfWeek() + "-" + entry.getPeriodNumber();
                timetableGrid.put(key, entry);
            }

            response.put("timetableTitle", standard.trim() + " - " + academicYear.trim());
            response.put("classTimetable", classTimetable);
            response.put("timetableGrid", timetableGrid);
            return ResponseEntity.ok(response);
        }
    }

    // 6. DELETE TIMETABLE (वेळापत्रक व कॉन्फिगरेशन डिलीट करा)
    @DeleteMapping
    @Transactional
    public ResponseEntity<?> deleteTimetable(
            @RequestParam String academicYear,
            @RequestParam String standard) {

        Optional<ClassTimetable> optionalClassTimetable = classTimetableRepo
                .findByAcademicYearAndStandard(academicYear.trim(), standard.trim());

        if (optionalClassTimetable.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "वेळापत्रक सापडले नाही."));
        }

        try {
            ClassTimetable classTimetable = optionalClassTimetable.get();
            Long timetableId = classTimetable.getId();

            timetableEntryRepo.deleteByClassTimetableId(timetableId);
            timetableSubjectRepo.deleteByClassTimetableId(timetableId);
            classTimetableRepo.delete(classTimetable);

            return ResponseEntity.ok(Map.of(
                    "message", standard.trim() + " - " + academicYear.trim() + " चे वेळापत्रक यशस्वीरित्या डिलीट झाले!"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "वेळापत्रक डिलीट करताना त्रुटी आली: " + e.getMessage()));
        }
    }
}