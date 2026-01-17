package org.example.gym_app.service;

import org.example.gym_app.model.Member;
import org.example.gym_app.model.UserAccount;
import org.example.gym_app.repository.MemberRepository;
import org.example.gym_app.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class AuthServiceTest {

    private AuthService authService;
    private UserAccountRepository userRepo;
    private MemberRepository memberRepo;

    @BeforeEach
    public void setup() {
        userRepo = Mockito.mock(UserAccountRepository.class);
        memberRepo = Mockito.mock(MemberRepository.class);
        authService = new AuthService();
        // inject mocks via reflection since fields are package-private
        authService.userAccountRepository = userRepo;
        authService.memberRepository = memberRepo;
    }

    @Test
    public void testSignupAndLoginHappyPath() {
        Member m = new Member();
        m.setEmail("test@example.com");
        when(memberRepo.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(userRepo.findByUsername("testuser")).thenReturn(Optional.empty());
        when(userRepo.save(any(UserAccount.class))).thenAnswer(inv -> inv.getArgument(0));
        when(memberRepo.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<String> tokenOpt = authService.signup(m, "testuser", "password123");
        assertTrue(tokenOpt.isPresent());

        // mock user lookup for login
        UserAccount ua = new UserAccount();
        ua.setUsername("testuser");
        ua.setPasswordHash(org.example.gym_app.util.AuthUtil.hashPassword("password123"));
        ua.setEnabled(true);
        when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(ua));

        Optional<String> loginToken = authService.login("testuser", "password123");
        assertTrue(loginToken.isPresent());
    }
}

