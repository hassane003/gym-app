package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Member;
import org.example.gym_app.model.UserAccount;
import org.example.gym_app.repository.MemberRepository;
import org.example.gym_app.repository.UserAccountRepository;
import org.example.gym_app.util.AuthUtil;

import java.time.LocalDateTime;
import java.util.Optional;

@ApplicationScoped
public class AuthService {

    @Inject
    UserAccountRepository userAccountRepository;

    @Inject
    MemberRepository memberRepository;

    public Optional<String> registerForMember(Long memberId, String username, String password) {
        Optional<Member> mOpt = memberRepository.findById(memberId);
        if (mOpt.isEmpty()) return Optional.empty();
        Member m = mOpt.get();
        if (userAccountRepository.findByUsername(username).isPresent()) return Optional.empty();

        UserAccount ua = new UserAccount();
        ua.setUsername(username);
        ua.setPasswordHash(AuthUtil.hashPassword(password));
        ua.setRole("ROLE_MEMBER");
        ua.setEnabled(true);
        ua.setCreatedAt(LocalDateTime.now());

        userAccountRepository.save(ua);

        m.setUserAccount(ua);
        memberRepository.save(m);

        String token = AuthUtil.generateToken(username, ua.getRole());
        return Optional.of(token);
    }

    public Optional<String> login(String username, String password) {
        Optional<UserAccount> uOpt = userAccountRepository.findByUsername(username);
        if (uOpt.isEmpty()) return Optional.empty();
        UserAccount u = uOpt.get();
        if (!u.isEnabled()) return Optional.empty();
        String stored = u.getPasswordHash();
        boolean ok = false;
        if (stored == null) return Optional.empty();
        // If stored password looks like a BCrypt hash (starts with $2), use BCrypt verify
        if (stored.startsWith("$2")) {
            ok = AuthUtil.verifyPassword(password, stored);
        } else {
            // fallback for seeded plaintext password (only for initial dev/testing)
            ok = stored.equals(password);
        }
        if (!ok) return Optional.empty();
        String token = AuthUtil.generateToken(username, u.getRole());
        return Optional.of(token);
    }

    public Optional<String> signup(Member newMember, String username, String password) {
        // ensure email/username uniqueness
        if (memberRepository.findByEmail(newMember.getEmail()).isPresent()) return Optional.empty();
        if (userAccountRepository.findByUsername(username).isPresent()) return Optional.empty();

        newMember.setJoinDate(LocalDateTime.now());
        if (newMember.getStatus() == null) newMember.setStatus("ACTIVE");

        UserAccount ua = new UserAccount();
        ua.setUsername(username);
        ua.setPasswordHash(AuthUtil.hashPassword(password));
        ua.setRole("ROLE_MEMBER");
        ua.setEnabled(true);
        ua.setCreatedAt(LocalDateTime.now());

        // persist user first so id is available
        userAccountRepository.save(ua);

        newMember.setUserAccount(ua);
        memberRepository.save(newMember);

        String token = AuthUtil.generateToken(username, ua.getRole());
        return Optional.of(token);
    }
}
