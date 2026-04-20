package com.videoapp.backend.infrastructure.persistence.repository;

import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.infrastructure.persistence.entity.RoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataRoleRepository extends JpaRepository<RoleJpaEntity, Long> {

    Optional<RoleJpaEntity> findByName(RoleType name);
}
