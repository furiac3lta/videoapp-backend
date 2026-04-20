package com.videoapp.backend.infrastructure.persistence.adapter;

import com.videoapp.backend.domain.model.Course;
import com.videoapp.backend.domain.port.CourseRepositoryPort;
import com.videoapp.backend.infrastructure.persistence.mapper.CoursePersistenceMapper;
import com.videoapp.backend.infrastructure.persistence.repository.SpringDataCourseRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CourseRepositoryAdapter implements CourseRepositoryPort {

    private final SpringDataCourseRepository courseRepository;
    private final CoursePersistenceMapper courseMapper;

    public CourseRepositoryAdapter(SpringDataCourseRepository courseRepository, CoursePersistenceMapper courseMapper) {
        this.courseRepository = courseRepository;
        this.courseMapper = courseMapper;
    }

    @Override
    public Course save(Course course) {
        return courseMapper.toDomain(courseRepository.save(courseMapper.toEntity(course)));
    }

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll().stream().map(courseMapper::toDomain).toList();
    }

    @Override
    public List<Course> findAll(boolean activeOnly) {
        if (activeOnly) {
            return courseRepository.findByActive(true).stream().map(courseMapper::toDomain).toList();
        }
        return findAll();
    }

    @Override
    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id).map(courseMapper::toDomain);
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return courseRepository.existsByNameIgnoreCase(name);
    }
}
