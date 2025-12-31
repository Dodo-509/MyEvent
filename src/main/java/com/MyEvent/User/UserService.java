package com.MyEvent.User;

import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.MyEvent.Reservation.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository, ReservationRepository reservationRepository) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
    }

    // 1. Inscription d'un nouvel utilisateur
    @Transactional
    public UserEntity register(UserEntity user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé.");
        }

        //Initialisation des contraintes SQL
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActif(true);
        user.setDateInscription(LocalDateTime.now());

        // On définit le rôle par défaut (CLIENT) si aucun n'est mis
        if (user.getRole() == null) {
            user.setRole(UserEntity.Role.CLIENT);
        }

        return userRepository.save(user);
    }

    // 3. Mise à jour du profil
    @Transactional
    public UserEntity updateProfile(Long id, UserEntity updatedInfo) {
        return userRepository.findById(id).map(user -> {
            user.setNom(updatedInfo.getNom());
            user.setPrenom(updatedInfo.getPrenom());
            user.setTelephone(updatedInfo.getTelephone());
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    // 4. Changement de mot de passe
    @Transactional
    public void changePassword(Long id, String oldPassword, String newPassword) {
        userRepository.findById(id).ifPresent(user -> {
            if (passwordEncoder.matches(oldPassword, user.getPassword())) {
                user.setPassword(passwordEncoder.encode(newPassword));
                userRepository.save(user);
            } else {
                throw new RuntimeException("Ancien mot de passe incorrect");
            }
        });
    }

    // 5. Désactivation/activation d'un compte
    @Transactional
    public void toggleUserStatus(Long id) {
        userRepository.findById(id).ifPresent(user -> {
            user.setActif(!user.getActif());
            userRepository.save(user);
        });
    }

    // 6. Récupération des statistiques utilisateur
    @Transactional
    public Map<String, Object> getUserStats(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Map<String, Object> stats = new HashMap<>();

        // Maintenant, Hibernate peut charger ces collections car la transaction est active
        stats.put("eventsCount", user.getEvenementsCrees() != null ? user.getEvenementsCrees().size() : 0);
        stats.put("reservationsCount", user.getReservationEntities() != null ? user.getReservationEntities().size() : 0);

        Double totalSpent = reservationRepository.calculateTotalSpentByUser(userId);
        stats.put("totalSpent", totalSpent != null ? totalSpent : 0.0);

        return stats;
    }

    // 7. Liste des utilisateurs avec filtres (pour l'admin)
    public List<UserEntity> searchUsers(String filter) {
        if (filter == null || filter.isEmpty()) {
            return userRepository.findAll();
        }
        return userRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(filter, filter);
    }

    @Transactional
    public Optional<UserEntity> findByEmail(String email) {
        if (email == null || email.isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(email);
    }

    // Dans votre UserService.java
    @Transactional
    public UserEntity findByEmailWithReservations(String email) {
        // Supposons que votre UserRepository a la méthode findByEmailWithReservations
        return userRepository.findByEmailWithReservations(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public List<UserEntity> findAll(){
        return userRepository.findAll();
    }
}
