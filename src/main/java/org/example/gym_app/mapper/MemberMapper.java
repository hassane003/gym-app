package org.example.gym_app.mapper;

import org.example.gym_app.dto.MemberCreateDTO;
import org.example.gym_app.dto.MemberDTO;
import org.example.gym_app.model.Member;
import org.example.gym_app.model.UserAccount;

public class MemberMapper {

    public static Member toEntity(MemberCreateDTO dto) {
        Member m = new Member();
        m.setFirstName(dto.firstName);
        m.setLastName(dto.lastName);
        m.setEmail(dto.email);
        m.setPhone(dto.phone);
        m.setDateOfBirth(dto.dateOfBirth);
        m.setStatus(dto.status);
        return m;
    }

    public static MemberDTO toDto(Member m) {
        if (m == null) return null;
        MemberDTO dto = new MemberDTO();
        dto.id = m.getId();
        dto.firstName = m.getFirstName();
        dto.lastName = m.getLastName();
        dto.email = m.getEmail();
        dto.phone = m.getPhone();
        dto.dateOfBirth = m.getDateOfBirth();
        dto.joinDate = m.getJoinDate();
        dto.status = m.getStatus();
        dto.profileImagePath = m.getProfileImagePath();
        UserAccount ua = m.getUserAccount();
        if (ua != null) dto.username = ua.getUsername();
        return dto;
    }
}
