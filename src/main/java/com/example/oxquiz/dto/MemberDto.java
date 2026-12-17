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
    private RoleType role;
    private MemberStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // DTO -> Entity
    public static Member toEntity(MemberDto dto){
        Member member = new Member();
        member.setId(dto.getId());
        member.setLoginId(dto.getLoginId());
        member.setRole(dto.getRole());
        member.setStatus(dto.getStatus());
        return member;
    }

    // Entity -> DTO
    public static MemberDto toDto(Member member){
        return new MemberDto(
                member.getId(),
                member.getLoginId(),
                member.getRole(),
                member.getStatus(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
