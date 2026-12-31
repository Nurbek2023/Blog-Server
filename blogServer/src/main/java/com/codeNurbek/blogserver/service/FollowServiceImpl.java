package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.dto.FollowStatus;
import com.codeNurbek.blogserver.entity.Follow;
import com.codeNurbek.blogserver.repository.FollowRepository;
import com.codeNurbek.blogserver.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public FollowStatus follow(String followerUsername, String targetUsername){
        validateNotSelf(followerUsername, targetUsername);
        validateAuthorExists(targetUsername);

        if(followRepository.existsByFollowerUsernameAndFollowingUsername(followerUsername, targetUsername)){
            throw new IllegalStateException("Already following this author");
        }

        Follow follow = new Follow();
        follow.setFollowerUsername(followerUsername);
        follow.setFollowingUsername(targetUsername);
        follow.setCreatedAt(new Date());
        try{
            followRepository.save(follow);
        }catch (DataIntegrityViolationException e){
            throw new IllegalStateException("Already following this author");
        }

        return getStatus(followerUsername, targetUsername);
    }

    @Transactional
    public FollowStatus unfollow(String followerUsername, String targetUsername){
        validateNotSelf(followerUsername, targetUsername);
        validateAuthorExists(targetUsername);

        if(!followRepository.existsByFollowerUsernameAndFollowingUsername(followerUsername, targetUsername)){
            throw new EntityNotFoundException("Not following this author");
        }

        followRepository.deleteByFollowerUsernameAndFollowingUsername(followerUsername, targetUsername);
        return getStatus(followerUsername, targetUsername);
    }

    public FollowStatus getStatus(String viewerUsername, String targetUsername){
        validateAuthorExists(targetUsername);

        boolean following = viewerUsername != null
                && !viewerUsername.equals(targetUsername)
                && followRepository.existsByFollowerUsernameAndFollowingUsername(viewerUsername, targetUsername);
        long followersCount = followRepository.countByFollowingUsername(targetUsername);
        long followingCount = followRepository.countByFollowerUsername(targetUsername);

        return new FollowStatus(following, followersCount, followingCount);
    }

    private void validateNotSelf(String followerUsername, String targetUsername){
        if(followerUsername.equals(targetUsername)){
            throw new IllegalArgumentException("Cannot follow yourself");
        }
    }

    private void validateAuthorExists(String targetUsername){
        if(!userRepository.existsByUsername(targetUsername)){
            throw new EntityNotFoundException("Author not found");
        }
    }
}
