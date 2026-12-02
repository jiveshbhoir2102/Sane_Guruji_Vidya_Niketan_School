/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 *  org.springframework.stereotype.Repository
 */
package com.example.demo.repo;

import com.example.demo.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepo
extends JpaRepository<Student, Long> {
    public List<Student> findByStandard(String var1);

    public List<Student> findByAcademicYearAndStandard(String var1, String var2);

    @Query(value="SELECT COUNT(DISTINCT s.standard) FROM Student s WHERE s.standard IS NOT NULL AND s.standard <> ''")
    public long countTotalClasses();

    @Query(value="SELECT s FROM Student s WHERE s.GR_No = :grNo")
    public Optional<Student> findStudentByGrNo(@Param(value="grNo") String var1);
    
    
    @Query("SELECT s FROM Student s WHERE TRIM(s.academicYear) = TRIM(:year) AND (TRIM(s.standard) = TRIM(:marathiStd) OR TRIM(s.standard) = TRIM(:englishStd))")
    List<Student> findStudentsByYearAndAnyStandard(
            @Param("year") String year,
            @Param("marathiStd") String marathiStd,
            @Param("englishStd") String englishStd
    );
}
