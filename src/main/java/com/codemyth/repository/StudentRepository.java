package com.codemyth.repository;

import java.util.List;

import com.codemyth.entity.Student;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Updates the result status (pass/fail) of a student by ID.
     *
     * @param id     the student ID
     * @param status the result status to set (true for pass, false for fail)
     */
    @Modifying
    @Transactional
    @Query("UPDATE Student s SET s.result = :status WHERE s.id = :id")
    void updateResultStatus(@Param("id") long id, @Param("status") boolean status);

    /**
     * Finds students whose name contains the specified keyword (case-insensitive).
     *
     * @param keyword the search keyword
     * @return list of matching students
     */
    List<Student> findByNameContainingIgnoreCase(String keyword);
}
