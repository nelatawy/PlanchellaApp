package com.planchella.membership.entity;

import com.planchella.community.entity.CommunityEntity;
import com.planchella.user.entity.UserEntity;

import com.planchella.membership.enums.MembershipType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "memberships", indexes = {
        @Index(name = "idx_user_community", columnList = "user_id,community_id")
})
@Getter
@Setter
public class MembershipEntity {
    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "community_id")
    private CommunityEntity community;

    @Column(name = "membership_type")
    private MembershipType type;

    public MembershipEntity(Long id, UserEntity user, CommunityEntity community, MembershipType type) {
        this.id = id;
        this.user = user;
        this.community = community;
        this.type = type;
    }

    public MembershipEntity() {
    }

    @Override
    public String toString() {
        return "MembershipEntity{" +
                "id=" + id +
                ", user=" + user +
                ", community=" + community +
                '}';
    }

}