package com.codeNurbek.blogserver.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "follows", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"follower_username", "following_username"})
})
@Data
public class Follow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "follower_username", nullable = false)
    private String followerUsername;

    @Column(name = "following_username", nullable = false)
    private String followingUsername;

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
}
