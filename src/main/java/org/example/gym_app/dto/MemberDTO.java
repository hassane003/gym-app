package org.example.gym_app.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MemberDTO {
    public Long id;
    public String firstName;
    public String lastName;
    public String email;
    public String phone;
    public LocalDate dateOfBirth;
    public LocalDateTime joinDate;
    public String status;
    public String profileImagePath;
    public String username; // nouveau
}
