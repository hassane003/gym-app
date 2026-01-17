package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.*;
import org.example.gym_app.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ReservationService {

    @Inject
    ReservationRepository reservationRepository;

    @Inject
    CourseRepository courseRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    WaitlistRepository waitlistRepository;

    public List<Reservation> listAll() { return reservationRepository.findAll(); }

    public Optional<Reservation> findById(Long id) { return reservationRepository.findById(id); }

    public Optional<Reservation> reserve(Long courseId, Long memberId) {
        Optional<Course> cOpt = courseRepository.findById(courseId);
        Optional<Member> mOpt = memberRepository.findById(memberId);
        if (cOpt.isEmpty() || mOpt.isEmpty()) return Optional.empty();
        Course c = cOpt.get();
        Member m = mOpt.get();

        // count current reservations
        long count = reservationRepository.findAll().stream().filter(r -> r.getCourse().getId().equals(courseId) && "RESERVED".equals(r.getStatus())).count();
        if (count >= c.getCapacity()) {
            // add to waitlist
            WaitlistEntry entry = new WaitlistEntry();
            entry.setCourse(c);
            entry.setMember(m);
            entry.setCreatedAt(LocalDateTime.now());
            waitlistRepository.save(entry);
            return Optional.empty();
        }

        Reservation r = new Reservation();
        r.setCourse(c);
        r.setMember(m);
        r.setReservedAt(LocalDateTime.now());
        r.setStatus("RESERVED");
        reservationRepository.save(r);
        return Optional.of(r);
    }

    public Optional<Reservation> cancel(Long id) {
        Optional<Reservation> rOpt = reservationRepository.findById(id);
        if (rOpt.isEmpty()) return Optional.empty();
        Reservation r = rOpt.get();
        r.setStatus("CANCELLED");
        reservationRepository.save(r);

        // try to fill from waitlist
        List<WaitlistEntry> wl = waitlistRepository.findByCourseId(r.getCourse().getId());
        if (!wl.isEmpty()) {
            WaitlistEntry next = wl.get(0);
            // create reservation for next
            Reservation nr = new Reservation();
            nr.setCourse(r.getCourse());
            nr.setMember(next.getMember());
            nr.setReservedAt(LocalDateTime.now());
            nr.setStatus("RESERVED");
            reservationRepository.save(nr);
            waitlistRepository.delete(next);
        }

        return Optional.of(r);
    }
}

