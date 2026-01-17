package org.example.gym_app.service;

import org.example.gym_app.model.*;
import org.example.gym_app.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class ReservationServiceTest {

    private ReservationService reservationService;
    private ReservationRepository reservationRepository;
    private CourseRepository courseRepository;
    private MemberRepository memberRepository;
    private WaitlistRepository waitlistRepository;

    @BeforeEach
    public void setup() {
        reservationRepository = Mockito.mock(ReservationRepository.class);
        courseRepository = Mockito.mock(CourseRepository.class);
        memberRepository = Mockito.mock(MemberRepository.class);
        waitlistRepository = Mockito.mock(WaitlistRepository.class);

        reservationService = new ReservationService();
        reservationService.reservationRepository = reservationRepository;
        reservationService.courseRepository = courseRepository;
        reservationService.memberRepository = memberRepository;
        reservationService.waitlistRepository = waitlistRepository;
    }

    @Test
    public void testReserveWaitlistAndFill() {
        Course c = new Course(); c.setId(1L); c.setCapacity(1);
        Member m1 = new Member(); m1.setId(1L);
        Member m2 = new Member(); m2.setId(2L);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(m1));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(m2));

        when(reservationRepository.findAll()).thenReturn(List.of());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv->inv.getArgument(0));
        when(waitlistRepository.save(any(WaitlistEntry.class))).thenAnswer(inv->inv.getArgument(0));

        Optional<Reservation> r1 = reservationService.reserve(1L, 1L);
        assertTrue(r1.isPresent());

        // now second reservation goes to waitlist
        when(reservationRepository.findAll()).thenReturn(List.of(r1.get()));
        Optional<Reservation> r2 = reservationService.reserve(1L, 2L);
        assertTrue(r2.isEmpty());

        // simulate cancellation: ensure filling from waitlist doesn't throw
        when(reservationRepository.findById(r1.get().getId())).thenReturn(Optional.of(r1.get()));
        when(waitlistRepository.findByCourseId(1L)).thenReturn(List.of(new WaitlistEntry()));
        Optional<Reservation> cancelled = reservationService.cancel(r1.get().getId());
        assertTrue(cancelled.isPresent());
    }
}

