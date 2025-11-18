package com.songcodekh.hospital_system.repository;

import com.songcodekh.hospital_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    User findUserByUsername(String username);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'DOCTOR'")
    List<User> findUsersWithDoctorRole();
}
