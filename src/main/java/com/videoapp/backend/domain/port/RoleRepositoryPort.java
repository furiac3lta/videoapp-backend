package com.videoapp.backend.domain.port;

import com.videoapp.backend.domain.model.Role;
import com.videoapp.backend.domain.model.RoleType;

import java.util.Optional;

public interface RoleRepositoryPort {

    Optional<Role> findByName(RoleType roleType);

    Role save(Role role);
}
