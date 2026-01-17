package org.example.gym_app.service;

import org.example.gym_app.model.Member;
import org.example.gym_app.model.UserAccount;
import org.example.gym_app.repository.MemberRepository;
import org.example.gym_app.repository.UserAccountRepository;
import org.example.gym_app.util.AuthUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MemberService {

    @Inject
    MemberRepository memberRepository;
    @Inject
    UserAccountRepository userAccountRepository;

    public List<Member> listAll() {
        return memberRepository.findAll();
    }

    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }

    public Member create(Member member, String username, String password) {
        // Vérifier l'unicité de l'email
        if (memberRepository.findByEmail(member.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        member.setJoinDate(LocalDateTime.now());
        if (member.getStatus() == null) member.setStatus("ACTIVE");

        if (username != null && password != null) {
            if (userAccountRepository.findByUsername(username).isPresent()) {
                throw new IllegalArgumentException("Username already exists");
            }
            UserAccount ua = new UserAccount();
            ua.setUsername(username);
            ua.setPasswordHash(AuthUtil.hashPassword(password));
            ua.setRole("ROLE_MEMBER");
            ua.setEnabled(true);
            ua.setCreatedAt(LocalDateTime.now());
            userAccountRepository.save(ua);
            member.setUserAccount(ua);
        }
        return memberRepository.save(member);
    }

    public Member update(Long id, Member update, String username, String password) {
        Optional<Member> existing = memberRepository.findById(id);
        if (existing.isEmpty()) return null;
        Member m = existing.get();

        // Vérifier l'unicité de l'email si changé
        if (!m.getEmail().equals(update.getEmail())) {
            if (memberRepository.findByEmail(update.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Email already exists");
            }
        }

        m.setFirstName(update.getFirstName());
        m.setLastName(update.getLastName());
        m.setEmail(update.getEmail());
        m.setPhone(update.getPhone());
        m.setDateOfBirth(update.getDateOfBirth());
        m.setStatus(update.getStatus());

        if (username != null && password != null) {
            // either update existing user or create new
            UserAccount ua = m.getUserAccount();
            if (ua == null) {
                if (userAccountRepository.findByUsername(username).isPresent()) {
                    throw new IllegalArgumentException("Username already exists");
                }
                ua = new UserAccount();
                ua.setCreatedAt(LocalDateTime.now());
                ua.setRole("ROLE_MEMBER");
                ua.setEnabled(true);
            } else if (!ua.getUsername().equals(username) && userAccountRepository.findByUsername(username).isPresent()) {
                throw new IllegalArgumentException("Username already exists");
            }
            ua.setUsername(username);
            ua.setPasswordHash(AuthUtil.hashPassword(password));
            userAccountRepository.save(ua);
            m.setUserAccount(ua);
        }

        return memberRepository.save(m);
    }

    public boolean delete(Long id) {
        Optional<Member> existing = memberRepository.findById(id);
        if (existing.isEmpty()) return false;
        memberRepository.delete(existing.get());
        return true;
    }
}
