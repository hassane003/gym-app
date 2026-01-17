package org.example.gym_app.service;

import org.example.gym_app.model.ClassSession;
import org.example.gym_app.repository.ClassSessionRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ClassService {

    @Inject
    ClassSessionRepository classSessionRepository;

    public List<ClassSession> listAll() { return classSessionRepository.findAll(); }
    public Optional<ClassSession> findById(Long id) { return classSessionRepository.findById(id); }
    public ClassSession create(ClassSession cs) { return classSessionRepository.save(cs); }
    public ClassSession update(Long id, ClassSession update) { Optional<ClassSession> existing = classSessionRepository.findById(id); if (existing.isEmpty()) return null; ClassSession cs = existing.get(); cs.setStartTime(update.getStartTime()); cs.setEndTime(update.getEndTime()); cs.setCapacity(update.getCapacity()); cs.setLocation(update.getLocation()); cs.setStatus(update.getStatus()); cs.setCoach(update.getCoach()); cs.setProgram(update.getProgram()); return classSessionRepository.save(cs); }
    public boolean delete(Long id) { Optional<ClassSession> existing = classSessionRepository.findById(id); if (existing.isEmpty()) return false; classSessionRepository.delete(existing.get()); return true; }
}

