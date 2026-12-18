package com.example.oxquiz.dto;

import com.example.oxquiz.entity.Member;
import com.example.oxquiz.entity.MemberStatus;
import com.example.oxquiz.entity.RoleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MemberDto {
    private Long id;
    private String loginId;
    private String password;
    private RoleType role;
    private MemberStatus status;
    private Integer answerTrue;
    private Integer answerFalse;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // DTO -> Entity
    public static Member toEntity(MemberDto dto){
        Member member = new Member();
        member.setId(dto.getId());
        member.setLoginId(dto.getLoginId());
        member.setPassword(dto.getPassword());
        member.setRole(dto.getRole());
        member.setStatus(dto.getStatus());
        return member;
    }

    // Entity -> DTO
    public static MemberDto toDto(Member member){
        return new MemberDto(
                member.getId(),
                member.getLoginId(),
                member.getPassword(),
                member.getRole(),
                member.getStatus(),
                member.getAnswerTrue(),
                member.getAnswerFalse(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
// MemberController와 Member
//package com.example.oxquiz.dto;
//import com.example.oxquiz.entity.Member;
//import com.example.oxquiz.entity.MemberStatus;
//import com.example.oxquiz.entity.RoleType;
//// 컨트롤러와 화면에 회원 정보를 전달하는 DTO입니다.
//// 비밀번호는 포함하지 않아 외부에 노출되지 않도록 합니다.
//public record MemberDto(Long id,
//                        String loginId,
//                        RoleType role,
//                        MemberStatus status) {
//    // Member 엔티티에서 필요한 정보만 골라 DTO를 만듭니다.
//    public static MemberDto from(Member m) {
//        return new MemberDto(
//                m.getId(),
//                m.getLoginId(),
//                m.getRole(),
//                m.getStatus());
//    }
//}

