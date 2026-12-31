package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.dto.FollowStatus;
import com.codeNurbek.blogserver.entity.Follow;
import com.codeNurbek.blogserver.repository.FollowRepository;
import com.codeNurbek.blogserver.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FollowServiceImplTest {

    @Mock
    private FollowRepository followRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FollowServiceImpl followService;

    @Test
    void followRejectsSelf() {
        assertThrows(IllegalArgumentException.class, () -> followService.follow("alice", "alice"));
        verify(followRepository, never()).save(any());
    }

    @Test
    void followRejectsUnknownAuthor() {
        when(userRepository.existsByUsername("ghost")).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> followService.follow("alice", "ghost"));
        verify(followRepository, never()).save(any());
    }

    @Test
    void followRejectsDuplicate() {
        when(userRepository.existsByUsername("bob")).thenReturn(true);
        when(followRepository.existsByFollowerUsernameAndFollowingUsername("alice", "bob")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> followService.follow("alice", "bob"));
        verify(followRepository, never()).save(any());
    }

    @Test
    void followSavesAndReturnsStatus() {
        when(userRepository.existsByUsername("bob")).thenReturn(true);
        when(followRepository.existsByFollowerUsernameAndFollowingUsername("alice", "bob")).thenReturn(false, true);
        when(followRepository.countByFollowingUsername("bob")).thenReturn(1L);
        when(followRepository.countByFollowerUsername("bob")).thenReturn(0L);

        FollowStatus status = followService.follow("alice", "bob");

        verify(followRepository).save(any(Follow.class));
        assertTrue(status.isFollowing());
        assertEquals(1, status.getFollowersCount());
        assertEquals(0, status.getFollowingCount());
    }

    @Test
    void unfollowRejectsSelfAndMissingFollow() {
        assertThrows(IllegalArgumentException.class, () -> followService.unfollow("alice", "alice"));

        when(userRepository.existsByUsername("bob")).thenReturn(true);
        when(followRepository.existsByFollowerUsernameAndFollowingUsername("alice", "bob")).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> followService.unfollow("alice", "bob"));
    }

    @Test
    void unfollowDeletesAndReturnsStatus() {
        when(userRepository.existsByUsername("bob")).thenReturn(true);
        when(followRepository.existsByFollowerUsernameAndFollowingUsername("alice", "bob")).thenReturn(true, false);
        when(followRepository.countByFollowingUsername("bob")).thenReturn(0L);
        when(followRepository.countByFollowerUsername("bob")).thenReturn(0L);

        FollowStatus status = followService.unfollow("alice", "bob");

        verify(followRepository).deleteByFollowerUsernameAndFollowingUsername("alice", "bob");
        assertFalse(status.isFollowing());
    }

    @Test
    void getStatusForSelfReturnsFalseWithCounts() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);
        when(followRepository.countByFollowingUsername("alice")).thenReturn(2L);
        when(followRepository.countByFollowerUsername("alice")).thenReturn(3L);

        FollowStatus status = followService.getStatus("alice", "alice");

        assertFalse(status.isFollowing());
        assertEquals(2, status.getFollowersCount());
        assertEquals(3, status.getFollowingCount());
    }
}
