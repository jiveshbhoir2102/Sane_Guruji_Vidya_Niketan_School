
package com.example.demo.service;

import com.example.demo.entity.ClassTimetable;
import com.example.demo.entity.Teacher;
import com.example.demo.entity.TimetableEntry;
import com.example.demo.entity.TimetableSubject;

import com.example.demo.repo.ClassTimetableRepo;
import com.example.demo.repo.TimetableEntryRepo;
import com.example.demo.repo.TimetableSubjectRepo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TimetableGenerationService {

    private final ClassTimetableRepo classTimetableRepo;
    private final TimetableSubjectRepo timetableSubjectRepo;
    private final TimetableEntryRepo timetableEntryRepo;

    private final Random random = new Random();

    private static final LinkedHashMap<String, Integer> DAYS = new LinkedHashMap<>();

    public TimetableGenerationService(
            ClassTimetableRepo classTimetableRepo,
            TimetableSubjectRepo timetableSubjectRepo,
            TimetableEntryRepo timetableEntryRepo) {

        this.classTimetableRepo = classTimetableRepo;
        this.timetableSubjectRepo = timetableSubjectRepo;
        this.timetableEntryRepo = timetableEntryRepo;
    }

    @Transactional
    public void generateAllTimetables() {

        List<ClassTimetable> classes = classTimetableRepo.findAll();

        if (classes.isEmpty()) {
            throw new RuntimeException("Please configure at least one Standard.");
        }

        Map<ClassTimetable, List<TimetableSubject>> subjectMap = new LinkedHashMap<>();

        for (ClassTimetable timetable : classes) {

            List<TimetableSubject> subjects =
                    timetableSubjectRepo.findByClassTimetableId(timetable.getId());

            validateSubjects(timetable, subjects);

            subjectMap.put(timetable, subjects);
        }

        List<TimetableEntry> generatedEntries =
                createSchedule(classes, subjectMap);

        for (ClassTimetable timetable : classes) {
            timetableEntryRepo.deleteByClassTimetableId(timetable.getId());
        }

        timetableEntryRepo.saveAll(generatedEntries);
    }

    private void validateSubjects(
            ClassTimetable timetable,
            List<TimetableSubject> subjects) {

        if (subjects == null || subjects.isEmpty()) {
            throw new RuntimeException(
                    "Subjects not configured for Standard: " + timetable.getStandard());
        }

        long totalPeriods = subjects.stream()
                .mapToLong(TimetableSubject::getWeeklyPeriods)
                .sum();

        if (totalPeriods != 48L) {
            throw new RuntimeException(
                    "Total weekly periods must be 48 for Standard: "
                    + timetable.getStandard()
                    + ". Current periods: " + totalPeriods);
        }

        List<TimetableSubject> classTeacherSubjects = subjects.stream()
                .filter(TimetableSubject::isClassTeacherSubject)
                .collect(Collectors.toList());

        if (classTeacherSubjects.size() != 1) {
            throw new RuntimeException(
                    "Exactly one Class Teacher Subject is required for Standard: "
                    + timetable.getStandard());
        }

        TimetableSubject fixedSubject = classTeacherSubjects.get(0);

        if (fixedSubject.getWeeklyPeriods() < 6) {
            throw new RuntimeException(
                    "Class Teacher Subject must have at least 6 periods: "
                    + timetable.getStandard());
        }

        if (isNonTeachingSubject(fixedSubject)) {
            throw new RuntimeException(
                    "PT or Drawing cannot be selected as Class Teacher Subject.");
        }

        if (fixedSubject.getTeacher() == null
                || timetable.getClassTeacher() == null
                || !fixedSubject.getTeacher().getId()
                        .equals(timetable.getClassTeacher().getId())) {

            throw new RuntimeException(
                    "Class Teacher Subject must be assigned to the Class Teacher: "
                    + timetable.getStandard());
        }

        int nonTeachingPeriods = 0;

        for (TimetableSubject subject : subjects) {

            if (subject.getSubjectName() == null
                    || subject.getSubjectName().isBlank()
                    || subject.getWeeklyPeriods() <= 0) {

                throw new RuntimeException(
                        "Invalid subject details for Standard: "
                        + timetable.getStandard());
            }

            if (subject.getTeacher() == null) {
                throw new RuntimeException(
                        "Teacher not assigned for Subject: "
                        + subject.getSubjectName());
            }

            if (isNonTeachingSubject(subject)) {
                nonTeachingPeriods += subject.getWeeklyPeriods();
            }
        }

        if (nonTeachingPeriods > 18) {
            throw new RuntimeException(
                    "PT and Drawing together cannot exceed 18 weekly periods for Standard: "
                    + timetable.getStandard());
        }
    }

    private boolean isNonTeachingSubject(TimetableSubject subject) {

        String name = subject.getSubjectName()
                .trim()
                .toLowerCase(Locale.ROOT);

        String normalized = name.replaceAll("[^a-z0-9]", "");

        return normalized.equals("pt")
                || normalized.equals("physicaltraining")
                || normalized.equals("physicaleducation")
                || normalized.equals("drawing")
                || name.contains("चित्रकला")
                || name.contains("क्रीडा");
    }

    private List<TimetableEntry> createSchedule(
            List<ClassTimetable> classes,
            Map<ClassTimetable, List<TimetableSubject>> subjectMap) {

        RuntimeException lastError = null;

        for (int attempt = 1; attempt <= 100; attempt++) {

            try {
                return createScheduleAttempt(classes, subjectMap);

            } catch (RuntimeException e) {
                lastError = e;
            }
        }

        throw new RuntimeException(
                "Timetable generation failed after 100 random attempts. "
                + "Please check teacher availability and subject distribution. "
                + "Last error: "
                + (lastError != null ? lastError.getMessage() : "Unknown error"));
    }

    private List<TimetableEntry> createScheduleAttempt(
            List<ClassTimetable> classes,
            Map<ClassTimetable, List<TimetableSubject>> subjectMap) {

        List<TimetableEntry> entries = new ArrayList<>();

        Map<String, Set<Long>> teacherSlots = new HashMap<>();

        Map<TimetableSubject, Integer> remainingPeriods = new HashMap<>();

        for (List<TimetableSubject> subjects : subjectMap.values()) {

            for (TimetableSubject subject : subjects) {
                remainingPeriods.put(subject, subject.getWeeklyPeriods());
            }
        }

        // Class teacher subject: first period every day
        for (ClassTimetable timetable : classes) {

            TimetableSubject fixedSubject = subjectMap.get(timetable)
                    .stream()
                    .filter(TimetableSubject::isClassTeacherSubject)
                    .findFirst()
                    .orElseThrow();

            for (String day : DAYS.keySet()) {

                addEntry(
                        entries,
                        timetable,
                        fixedSubject,
                        day,
                        1,
                        teacherSlots);

                remainingPeriods.put(
                        fixedSubject,
                        remainingPeriods.get(fixedSubject) - 1);
            }
        }

        // Create remaining periods
        List<String[]> slots = new ArrayList<>();

        for (String day : DAYS.keySet()) {

            int totalPeriods = DAYS.get(day);

            for (int period = 2; period <= totalPeriods; period++) {

                slots.add(new String[]{
                        day,
                        String.valueOf(period)
                });
            }
        }

        Collections.shuffle(slots, random);

        for (String[] slot : slots) {

            String day = slot[0];
            int period = Integer.parseInt(slot[1]);

            List<ClassTimetable> shuffledClasses =
                    new ArrayList<>(classes);

            Collections.shuffle(shuffledClasses, random);

            for (ClassTimetable timetable : shuffledClasses) {

                List<TimetableSubject> availableSubjects =
                        subjectMap.get(timetable)
                                .stream()
                                .filter(s -> remainingPeriods.get(s) > 0)
                                .filter(s -> period >= 6 || !isNonTeachingSubject(s))
                                .filter(s -> !isTeacherBusy(
                                        s.getTeacher(),
                                        day,
                                        period,
                                        teacherSlots))
                                .collect(Collectors.toList());

                if (availableSubjects.isEmpty()) {
                    throw new RuntimeException(
                            "Teacher clash or insufficient availability on "
                            + day + ", Period " + period
                            + ", Standard " + timetable.getStandard());
                }

                TimetableSubject selected;

                if (period >= 6) {

                    List<TimetableSubject> nonTeachingSubjects =
                            availableSubjects.stream()
                                    .filter(this::isNonTeachingSubject)
                                    .collect(Collectors.toList());

                    if (!nonTeachingSubjects.isEmpty()) {

                        Collections.shuffle(nonTeachingSubjects, random);
                        selected = nonTeachingSubjects.get(0);

                    } else {

                        Collections.shuffle(availableSubjects, random);
                        selected = availableSubjects.get(0);
                    }

                } else {

                    Collections.shuffle(availableSubjects, random);
                    selected = availableSubjects.get(0);
                }

                addEntry(
                        entries,
                        timetable,
                        selected,
                        day,
                        period,
                        teacherSlots);

                remainingPeriods.put(
                        selected,
                        remainingPeriods.get(selected) - 1);
            }
        }

        // Check remaining periods
        for (Map.Entry<TimetableSubject, Integer> entry
                : remainingPeriods.entrySet()) {

            if (entry.getValue() != 0) {

                throw new RuntimeException(
                        "Weekly periods not completed for Subject: "
                        + entry.getKey().getSubjectName()
                        + ". Remaining: " + entry.getValue());
            }
        }

        return entries;
    }

    private void addEntry(
            List<TimetableEntry> entries,
            ClassTimetable timetable,
            TimetableSubject subject,
            String day,
            int period,
            Map<String, Set<Long>> teacherSlots) {

        String slotKey = day + "-" + period;

        Long teacherId = subject.getTeacher().getId();

        Set<Long> teachers = teacherSlots.computeIfAbsent(
                slotKey,
                k -> new HashSet<>());

        if (!teachers.add(teacherId)) {

            throw new RuntimeException(
                    "Teacher clash detected: "
                    + subject.getTeacher().getFullName()
                    + " on " + day
                    + " Period " + period);
        }

        TimetableEntry entry =
                new TimetableEntry(timetable, subject, day, period);

        entries.add(entry);
    }

    private boolean isTeacherBusy(
            Teacher teacher,
            String day,
            int period,
            Map<String, Set<Long>> teacherSlots) {

        String slotKey = day + "-" + period;

        return teacherSlots
                .getOrDefault(slotKey, Collections.emptySet())
                .contains(teacher.getId());
    }

    static {

        DAYS.put("Monday", 8);
        DAYS.put("Tuesday", 8);
        DAYS.put("Wednesday", 8);
        DAYS.put("Thursday", 9);
        DAYS.put("Friday", 9);
        DAYS.put("Saturday", 6);
    }
}
