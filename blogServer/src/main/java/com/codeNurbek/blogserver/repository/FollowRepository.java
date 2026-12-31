package com.codeNurbek.blogserver.repository;

import com.codeNurbek.blogserver.entity.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    boolean existsByFollowerUsernameAndFollowingUsername(String followerUsername, String followingUsername);

    List<Follow> findByFollowerUsername(String followerUsername);

    void deleteByFollowerUsernameAndFollowingUsername(String followerUsername, String followingUsername);

    long countByFollowingUsername(String followingUsername);

    long countByFollowerUsername(String followerUsername);
}
