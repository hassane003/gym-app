package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Course;
import org.example.gym_app.repository.CourseRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CourseService {

    @Inject
    CourseRepository courseRepository;

    public List<Course> listAll() {
        return courseRepository.findAll();
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Course create(Course course) {
        return courseRepository.save(course);
    }

    public Course update(Long id, Course update) {
        Optional<Course> existing = courseRepository.findById(id);
        if (existing.isEmpty()) return null;
        Course c = existing.get();
        c.setTitle(update.getTitle());
        c.setRoom(update.getRoom());
        c.setStartTime(update.getStartTime());
        c.setEndTime(update.getEndTime());
        c.setCoach(update.getCoach());
        c.setCapacity(update.getCapacity());
        return courseRepository.save(c);
    }

    public boolean delete(Long id) {
        Optional<Course> existing = courseRepository.findById(id);
        if (existing.isEmpty()) return false;
        courseRepository.delete(existing.get());
        return true;
    }
}

