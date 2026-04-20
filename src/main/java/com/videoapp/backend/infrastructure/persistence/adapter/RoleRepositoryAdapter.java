package com.videoapp.backend.infrastructure.persistence.adapter;

import com.videoapp.backend.domain.model.Role;
import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.domain.port.RoleRepositoryPort;
import com.videoapp.backend.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.videoapp.backend.infrastructure.persistence.repository.SpringDataRoleRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RoleRepositoryAdapter implements RoleRepositoryPort {

    private final SpringDataRoleRepository roleRepository;
    private final RolePersistenceMapper roleMapper;

    public RoleRepositoryAdapter(SpringDataRoleRepository roleRepository, RolePersistenceMapper roleMapper) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
    }

    @Override
    public Optional<Role> findByName(RoleType roleType) {
        return roleRepository.findByName(roleType).map(roleMapper::toDomain);
    }

    @Override
    public Role save(Role role) {
        return roleMapper.toDomain(roleRepository.save(roleMapper.toEntity(role)));
    }
}
