package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.*;
import org.example.gym_app.repository.MemberProgramRepository;
import org.example.gym_app.repository.MemberRepository;
import org.example.gym_app.repository.ProgramRepository;
import org.example.gym_app.repository.CoachRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MemberProgramService {

    @Inject
    MemberProgramRepository memberProgramRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    ProgramRepository programRepository;

    @Inject
    CoachRepository coachRepository;

    public List<MemberProgram> listAll() {
        return memberProgramRepository.findAll();
    }

    public Optional<MemberProgram> findById(Long id) {
        return memberProgramRepository.findById(id);
    }

    public Optional<MemberProgram> assignProgram(Long memberId, Long programId, Long coachId) {
        Optional<Member> mOpt = memberRepository.findById(memberId);
        Optional<Program> pOpt = programRepository.findById(programId);
        Optional<Coach> cOpt = (coachId == null) ? Optional.empty() : coachRepository.findById(coachId);
        if (mOpt.isEmpty() || pOpt.isEmpty()) return Optional.empty();

        MemberProgram mp = new MemberProgram();
        mp.setMember(mOpt.get());
        mp.setProgram(pOpt.get());
        cOpt.ifPresent(mp::setCoach);
        mp.setAssignedAt(LocalDate.now());
        mp.setProgressNotes("");

        memberProgramRepository.save(mp);
        return Optional.of(mp);
    }

    public Optional<MemberProgram> updateProgress(Long id, String notes) {
        Optional<MemberProgram> mpOpt = memberProgramRepository.findById(id);
        if (mpOpt.isEmpty()) return Optional.empty();
        MemberProgram mp = mpOpt.get();
        mp.setProgressNotes(notes);
        return Optional.of(memberProgramRepository.save(mp));
    }
}

