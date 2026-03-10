package com.wade.auth.repository;

import com.wade.auth.entity.User;
import com.wade.auth.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByResetPasswordToken(String token);

    List<User> findByBoutiqueIdAndRole(Long boutiqueId, UserRole role);

    List<User> findByBoutiqueId(Long boutiqueId);
}
