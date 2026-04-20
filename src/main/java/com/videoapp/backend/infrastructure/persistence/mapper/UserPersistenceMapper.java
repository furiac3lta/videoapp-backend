package com.videoapp.backend.infrastructure.persistence.mapper;

import com.videoapp.backend.domain.model.User;
import com.videoapp.backend.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    private final RolePersistenceMapper rolePersistenceMapper;

    public UserPersistenceMapper(RolePersistenceMapper rolePersistenceMapper) {
        this.rolePersistenceMapper = rolePersistenceMapper;
    }

    public User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getPassword(),
                rolePersistenceMapper.toDomain(entity.getRole()),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public UserJpaEntity toEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.id());
        entity.setFullName(user.fullName());
        entity.setEmail(user.email());
        entity.setPassword(user.password());
        entity.setRole(rolePersistenceMapper.toEntity(user.role()));
        entity.setActive(user.active());
        entity.setCreatedAt(user.createdAt());
        entity.setUpdatedAt(user.updatedAt());
        return entity;
    }
}
