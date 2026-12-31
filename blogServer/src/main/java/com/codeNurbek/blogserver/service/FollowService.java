package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.dto.FollowStatus;

public interface FollowService {

    FollowStatus follow(String followerUsername, String targetUsername);

    FollowStatus unfollow(String followerUsername, String targetUsername);

    FollowStatus getStatus(String viewerUsername, String targetUsername);
}
