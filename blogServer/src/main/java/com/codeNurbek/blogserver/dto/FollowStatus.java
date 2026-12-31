package com.codeNurbek.blogserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FollowStatus {
    private boolean following;
    private long followersCount;
    private long followingCount;
}
