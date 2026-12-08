package com.interviewai.backend.repository;

import java.util.Optional;

import com.interviewai.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

// Extending JpaRepository gives us save(), findById(), findAll(),
// delete(), etc. for free - no implementation needed.
//
// findByEmail below is "Spring Data JPA magic": because the
// method name follows their naming convention (findBy + field
// name), Spring writes the actual SQL query for us at startup.
// No @Query annotation or SQL needed for a simple lookup like this.
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

}
