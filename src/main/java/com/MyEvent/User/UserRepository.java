package com.MyEvent.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    List<UserEntity> findByActifTrueAndRole(UserEntity.Role role);
    boolean existsByEmail(String email);
    List<UserEntity> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
    Long countByRole(UserEntity.Role role);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.reservationEntities WHERE u.email = :email")
    Optional<UserEntity> findByEmailWithReservations(@Param("email") String email);
}
