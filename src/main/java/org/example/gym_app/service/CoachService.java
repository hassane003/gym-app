package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Coach;
import org.example.gym_app.model.UserAccount;
import org.example.gym_app.repository.CoachRepository;
import org.example.gym_app.repository.UserAccountRepository;
import org.example.gym_app.util.AuthUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CoachService {

    @Inject
    CoachRepository coachRepository;
    @Inject
    UserAccountRepository userAccountRepository;

    public List<Coach> listAll() {
        return coachRepository.findAll();
    }

    public Optional<Coach> findById(Long id) {
        return coachRepository.findById(id);
    }

    public Coach create(Coach coach, String username, String password) {
        if (username == null || username.isBlank()) {
            username = coach.getEmail() != null ? coach.getEmail() : (coach.getLastName() + LocalDateTime.now().toEpochSecond(java.time.ZoneOffset.UTC));
        }
        if (password == null || password.isBlank()) {
            password = "coach123"; // default si non fourni
        }
        if (userAccountRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        UserAccount ua = new UserAccount();
        ua.setUsername(username);
        ua.setPasswordHash(AuthUtil.hashPassword(password));
        ua.setRole("ROLE_COACH");
        ua.setEnabled(true);
        ua.setCreatedAt(LocalDateTime.now());
        userAccountRepository.save(ua);
        coach.setUserAccount(ua);
        coach.setUsername(username);
        return coachRepository.save(coach);
    }

    public Coach update(Long id, Coach update, String username, String password) {
        Optional<Coach> existing = coachRepository.findById(id);
        if (existing.isEmpty()) return null;
        Coach c = existing.get();
        c.setFirstName(update.getFirstName());
        c.setLastName(update.getLastName());
        c.setSpecialty(update.getSpecialty());
        c.setAvailable(update.isAvailable());
        c.setEmail(update.getEmail());
        c.setPhone(update.getPhone());

        if (username != null && password != null) {
            if (c.getUserAccount() == null) {
                if (userAccountRepository.findByUsername(username).isPresent()) {
                    throw new IllegalArgumentException("Username already exists");
                }
                UserAccount ua = new UserAccount();
                ua.setUsername(username);
                ua.setPasswordHash(AuthUtil.hashPassword(password));
                ua.setRole("ROLE_COACH");
                ua.setEnabled(true);
                ua.setCreatedAt(LocalDateTime.now());
                userAccountRepository.save(ua);
                c.setUserAccount(ua);
                c.setUsername(username);
            } else {
                UserAccount ua = c.getUserAccount();
                if (!ua.getUsername().equals(username) && userAccountRepository.findByUsername(username).isPresent()) {
                    throw new IllegalArgumentException("Username already exists");
                }
                ua.setUsername(username);
                ua.setPasswordHash(AuthUtil.hashPassword(password));
                userAccountRepository.save(ua);
                c.setUsername(username);
            }
        }

        return coachRepository.save(c);
    }

    public boolean delete(Long id) {
        Optional<Coach> existing = coachRepository.findById(id);
        if (existing.isEmpty()) return false;
        coachRepository.delete(existing.get());
        return true;
    }
}
