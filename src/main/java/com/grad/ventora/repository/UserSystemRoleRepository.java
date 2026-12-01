package com.grad.ventora.repository;

import com.grad.ventora.entity.SystemRole;
import com.grad.ventora.entity.UserSystemRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSystemRoleRepository extends JpaRepository<UserSystemRole, Long> {
    boolean existsByUserIdAndRole(Long userId, SystemRole role);
}
