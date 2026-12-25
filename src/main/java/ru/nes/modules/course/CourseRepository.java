package ru.nes.modules.course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("select c from Course c left join fetch c.modules where c.id = :id")
    Optional<Course> findWithModulesById(@Param("id") Long id);

    @Query("select c from Course c left join fetch c.modules m left join fetch m.lessons where c.id = :id")
    Optional<Course> findModulesWithLessonsByCourseId(@Param("id") Long id);

    @Query("select c from Course c where c.category.id = :categoryId")
    List<Course> findByCategoryId(@Param("categoryId") Long categoryId);
}