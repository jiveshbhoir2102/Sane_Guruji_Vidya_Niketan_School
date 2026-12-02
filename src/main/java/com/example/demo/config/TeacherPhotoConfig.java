package com.example.demo.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class TeacherPhotoConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. Teachers Photos
        Path teacherDir = Paths.get("uploads", "teachers").toAbsolutePath().normalize();
        String teacherUploadPath = teacherDir.toUri().toString();
        if (!teacherUploadPath.endsWith("/")) {
            teacherUploadPath += "/";
        }
        System.out.println("Serving Teacher Photos from: " + teacherUploadPath);
        registry.addResourceHandler("/teacher-photos/**")
                .addResourceLocations(teacherUploadPath);

        // 2. Students Photos (SecurityConfig madhe /student-photos/** already permitAll ahe)
        Path studentDir = Paths.get("uploads", "students").toAbsolutePath().normalize();
        String studentUploadPath = studentDir.toUri().toString();
        if (!studentUploadPath.endsWith("/")) {
            studentUploadPath += "/";
        }
        registry.addResourceHandler("/student-photos/**")
                .addResourceLocations(studentUploadPath);
    }
}