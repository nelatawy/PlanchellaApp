package com.planchella.membership.dto;

import com.planchella.membership.enums.MembershipType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembershipDTO {
    private Long id;
    private Long userId;
    private Long communityId;
    private MembershipType type;
}
