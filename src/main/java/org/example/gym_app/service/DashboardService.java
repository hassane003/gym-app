package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Payment;
import org.example.gym_app.model.Reservation;
import org.example.gym_app.model.Subscription;
import org.example.gym_app.model.Member;
import org.example.gym_app.model.Plan;
import org.example.gym_app.repository.PaymentRepository;
import org.example.gym_app.repository.ReservationRepository;
import org.example.gym_app.repository.SubscriptionRepository;
import org.example.gym_app.repository.MemberRepository;
import org.example.gym_app.repository.PlanRepository;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class DashboardService {

    @Inject
    PaymentRepository paymentRepository;

    @Inject
    ReservationRepository reservationRepository;

    @Inject
    SubscriptionRepository subscriptionRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    PlanRepository planRepository;

    public Map<String, Double> revenueByMonth(int year) {
        List<Payment> payments = paymentRepository.findAll();
        Map<String, Double> map = new LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) map.put(String.format("%02d", m), 0.0);
        for (Payment p : payments) {
            if (p.getPaidAt() == null) continue;
            ZonedDateTime z = p.getPaidAt().atZone(ZoneId.systemDefault());
            if (z.getYear() != year) continue;
            String key = String.format("%02d", z.getMonthValue());
            map.put(key, map.getOrDefault(key, 0.0) + p.getAmount());
        }
        return map;
    }

    public Map<String, Long> membersStatusCounts() {
        List<Member> members = memberRepository.findAll();
        Map<String, Long> res = members.stream().collect(Collectors.groupingBy(m -> m.getStatus()==null?"UNKNOWN":m.getStatus(), Collectors.counting()));
        return res;
    }

    public double attendanceRate() {
        List<Reservation> reservations = reservationRepository.findAll();
        long total = reservations.size();
        long attended = reservations.stream().filter(r -> "ATTENDED".equals(r.getStatus())).count();
        if (total == 0) return 0.0;
        return (double) attended / total;
    }

    public Map<Integer, Long> peakHoursTop(int topN) {
        List<Reservation> reservations = reservationRepository.findAll();
        Map<Integer, Long> counts = reservations.stream()
                .filter(r -> r.getReservedAt() != null)
                .collect(Collectors.groupingBy(r -> r.getReservedAt().getHour(), Collectors.counting()));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(topN)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a,b)->a, LinkedHashMap::new));
    }

    public Map<String, Long> topPlansSold(int topN) {
        List<Subscription> subs = subscriptionRepository.findAll();
        Map<Long, Long> counts = subs.stream().filter(s -> s.getPlan()!=null).collect(Collectors.groupingBy(s -> s.getPlan().getId(), Collectors.counting()));
        Map<Long, Long> sorted = counts.entrySet().stream().sorted(Map.Entry.<Long, Long>comparingByValue(Comparator.reverseOrder())).limit(topN).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a,b)->a, LinkedHashMap::new));
        // map ids to names
        Map<String, Long> result = new LinkedHashMap<>();
        for (Long id : sorted.keySet()) {
            Optional<Plan> pOpt = planRepository.findById(id);
            String name = pOpt.map(Plan::getName).orElse(String.valueOf(id));
            result.put(name, sorted.get(id));
        }
        return result;
    }
}

