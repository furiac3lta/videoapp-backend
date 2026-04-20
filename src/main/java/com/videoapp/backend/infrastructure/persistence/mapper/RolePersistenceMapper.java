package com.videoapp.backend.infrastructure.persistence.mapper;

import com.videoapp.backend.domain.model.Role;
import com.videoapp.backend.infrastructure.persistence.entity.RoleJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class RolePersistenceMapper {

    public Role toDomain(RoleJpaEntity entity) {
        return new Role(entity.getId(), entity.getName());
    }

    public RoleJpaEntity toEntity(Role role) {
        RoleJpaEntity entity = new RoleJpaEntity();
        entity.setId(role.id());
        entity.setName(role.name());
        return entity;
    }
}
