package com.example.book_store_management.repositories;

import com.example.book_store_management.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRoleRepository extends JpaRepository<Role, Long> {
    Role findByRoleName(String roleName);
}
