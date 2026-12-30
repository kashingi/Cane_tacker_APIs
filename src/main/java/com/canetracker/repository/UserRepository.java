package com.canetracker.repository;

import com.canetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    User findByVerificationToken(String verificationToken);

    Optional<User> findByPasswordResetToken(String token);

    //@Query("SELECT u FROM User u WHERE u.role IN ('OWNER', 'USER') AND u.active = true ORDER BY u.fullName ASC")
    @Query("SELECT u FROM User u WHERE u.role <> 'ADMIN' AND u.active = true ORDER BY u.fullName ASC")
    List<User> findAssignableOwners();

    List<User> findAllByRoleNotOrderByCreatedAtDesc(String role);

    Optional<User> findByIdAndActiveTrue(Long id);

    Optional<User> findByFullName(String fullName);
}
