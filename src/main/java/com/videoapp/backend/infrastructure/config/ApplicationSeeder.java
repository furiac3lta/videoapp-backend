package com.videoapp.backend.infrastructure.config;

import com.videoapp.backend.domain.model.Role;
import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.domain.model.User;
import com.videoapp.backend.domain.model.Video;
import com.videoapp.backend.domain.model.Course;
import com.videoapp.backend.domain.port.CourseRepositoryPort;
import com.videoapp.backend.domain.port.PasswordEncoderPort;
import com.videoapp.backend.domain.port.RoleRepositoryPort;
import com.videoapp.backend.domain.port.UserRepositoryPort;
import com.videoapp.backend.domain.port.VideoRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ApplicationSeeder implements CommandLineRunner {

    private final RoleRepositoryPort roleRepository;
    private final UserRepositoryPort userRepository;
    private final VideoRepositoryPort videoRepository;
    private final CourseRepositoryPort courseRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final String defaultAdminEmail;
    private final String defaultAdminName;

    public ApplicationSeeder(
            RoleRepositoryPort roleRepository,
            UserRepositoryPort userRepository,
            VideoRepositoryPort videoRepository,
            CourseRepositoryPort courseRepository,
            PasswordEncoderPort passwordEncoder,
            @Value("${app.default-admin.email}") String defaultAdminEmail,
            @Value("${app.default-admin.name}") String defaultAdminName
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultAdminEmail = defaultAdminEmail;
        this.defaultAdminName = defaultAdminName;
    }

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByName(RoleType.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(null, RoleType.ROLE_ADMIN)));
        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseGet(() -> roleRepository.save(new Role(null, RoleType.ROLE_USER)));

        userRepository.findByEmail(defaultAdminEmail.trim().toLowerCase())
                .orElseGet(() -> userRepository.save(new User(
                        null,
                        defaultAdminName,
                        defaultAdminEmail.trim().toLowerCase(),
                        passwordEncoder.encode("Admin123*"),
                        adminRole,
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now()
                )));

        userRepository.findByEmail("user@videoapp.com")
                .orElseGet(() -> userRepository.save(new User(
                        null,
                        "Demo User",
                        "user@videoapp.com",
                        passwordEncoder.encode("User123*"),
                        userRole,
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now()
                )));

        Course backendCourse = courseRepository.findAll().stream()
                .filter(course -> course.name().equalsIgnoreCase("Backend Foundations"))
                .findFirst()
                .orElseGet(() -> courseRepository.save(new Course(
                        null,
                        "Backend Foundations",
                        "Architecture, APIs and security videos.",
                        null,
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now()
                )));

        Course frontendCourse = courseRepository.findAll().stream()
                .filter(course -> course.name().equalsIgnoreCase("Frontend Foundations"))
                .findFirst()
                .orElseGet(() -> courseRepository.save(new Course(
                        null,
                        "Frontend Foundations",
                        "Angular and UI architecture videos.",
                        null,
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now()
                )));

        Course productCourse = courseRepository.findAll().stream()
                .filter(course -> course.name().equalsIgnoreCase("Product Vault"))
                .findFirst()
                .orElseGet(() -> courseRepository.save(new Course(
                        null,
                        "Product Vault",
                        "Internal demos and product walkthroughs.",
                        null,
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now()
                )));

        if (videoRepository.findAll(PageRequest.of(0, 1), false).isEmpty()) {
            videoRepository.save(new Video(
                    null,
                    "Spring Boot Hexagonal Architecture",
                    "Overview of ports and adapters with practical structure.",
                    "https://drive.google.com/file/d/1AbCdEfGhIjKlMnOpQrStUvWxYz/view?usp=sharing",
                    "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80",
                    "Backend",
                    true,
                    LocalDateTime.now(),
                    LocalDateTime.now(),
                    1L,
                    backendCourse.id(),
                    backendCourse.name()
            ));
            videoRepository.save(new Video(
                    null,
                    "Angular Standalone Components",
                    "Building scalable Angular frontends with standalone APIs.",
                    "https://drive.google.com/file/d/2BcDeFgHiJkLmNoPqRsTuVwXyZa/view?usp=sharing",
                    "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=900&q=80",
                    "Frontend",
                    true,
                    LocalDateTime.now(),
                    LocalDateTime.now(),
                    1L,
                    frontendCourse.id(),
                    frontendCourse.name()
            ));
            videoRepository.save(new Video(
                    null,
                    "Private Product Demo",
                    "Inactive sample video to validate admin-only visibility.",
                    "https://drive.google.com/open?id=3CdEfGhIjKlMnOpQrStUvWxYzAb",
                    "https://images.unsplash.com/photo-1521737604893-d14cc237f11d?auto=format&fit=crop&w=900&q=80",
                    "Product",
                    false,
                    LocalDateTime.now(),
                    LocalDateTime.now(),
                    1L,
                    productCourse.id(),
                    productCourse.name()
            ));
        }
    }
}
