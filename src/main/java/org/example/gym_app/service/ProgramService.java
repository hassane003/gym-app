package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Program;
import org.example.gym_app.repository.ProgramRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProgramService {

    @Inject
    ProgramRepository programRepository;

    public List<Program> listAll() {
        return programRepository.findAll();
    }

    public Optional<Program> findById(Long id) {
        return programRepository.findById(id);
    }

    public Program create(Program program) {
        return programRepository.save(program);
    }

    public Program update(Long id, Program update) {
        Optional<Program> existing = programRepository.findById(id);
        if (existing.isEmpty()) return null;
        Program p = existing.get();
        p.setName(update.getName());
        p.setObjective(update.getObjective());
        p.setDescription(update.getDescription());
        return programRepository.save(p);
    }

    public boolean delete(Long id) {
        Optional<Program> existing = programRepository.findById(id);
        if (existing.isEmpty()) return false;
        programRepository.delete(existing.get());
        return true;
    }
}

