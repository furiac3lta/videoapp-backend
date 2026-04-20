package com.videoapp.backend.domain.port;

import com.videoapp.backend.domain.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseRepositoryPort {

    Course save(Course course);

    List<Course> findAll();

    List<Course> findAll(boolean activeOnly);

    Optional<Course> findById(Long id);

    boolean existsByNameIgnoreCase(String name);
}
