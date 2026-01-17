package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Member;
import org.example.gym_app.model.Plan;
import org.example.gym_app.model.Subscription;
import org.example.gym_app.repository.MemberRepository;
import org.example.gym_app.repository.PlanRepository;
import org.example.gym_app.repository.SubscriptionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class SubscriptionService {

    @Inject
    SubscriptionRepository subscriptionRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    PlanRepository planRepository;

    public List<Subscription> listAll() {
        return subscriptionRepository.findAll();
    }

    public Optional<Subscription> findById(Long id) {
        return subscriptionRepository.findById(id);
    }

    public Optional<Subscription> create(Long memberId, Long planId, LocalDate startDate, boolean autoRenew) {
        Optional<Member> mOpt = memberRepository.findById(memberId);
        Optional<Plan> pOpt = planRepository.findById(planId);
        if (mOpt.isEmpty() || pOpt.isEmpty()) return Optional.empty();

        Subscription s = new Subscription();
        s.setMember(mOpt.get());
        s.setPlan(pOpt.get());
        s.setStartDate(startDate);
        s.setEndDate(startDate.plusDays(pOpt.get().getDurationDays()));
        s.setStatus("ACTIVE");
        s.setAutoRenew(autoRenew);

        Subscription saved = subscriptionRepository.save(s);
        return Optional.of(saved);
    }

    public Optional<Subscription> cancel(Long id) {
        Optional<Subscription> sOpt = subscriptionRepository.findById(id);
        if (sOpt.isEmpty()) return Optional.empty();
        Subscription s = sOpt.get();
        s.setStatus("CANCELLED");
        return Optional.of(subscriptionRepository.save(s));
    }
}

