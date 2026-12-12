package com.resolveai.user.repository;

import com.resolveai.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


public interface RoleRepository extends JpaRepository<Role,Long>{
    Optional<Role> findByName(String name);
    boolean existsByName(String name);
}