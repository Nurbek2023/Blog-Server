package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.dto.AuthorAnalytics;
import com.codeNurbek.blogserver.entity.Follow;
import com.codeNurbek.blogserver.entity.Post;
import com.codeNurbek.blogserver.repository.CommentRepository;
import com.codeNurbek.blogserver.repository.FollowRepository;
import com.codeNurbek.blogserver.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private FollowRepository followRepository;

    @InjectMocks
    private PostServiceImpl postService;

    @Test
    void createPostDefaultsLanguageToEn() {
        Post post = new Post();
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post created = postService.createPost(post, "alice");

        assertEquals("EN", created.getLanguage());
        assertEquals("alice", created.getPostedBy());
    }

    @Test
    void createPostOverridesClientPostedByWithAuthenticatedUsername() {
        Post post = new Post();
        post.setPostedBy("someoneElse");
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post created = postService.createPost(post, "alice");

        assertEquals("alice", created.getPostedBy());
    }

    @Test
    void createPostKeepsSupportedLanguage() {
        Post post = new Post();
        post.setLanguage("ky");
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post created = postService.createPost(post, "alice");

        assertEquals("KY", created.getLanguage());
    }

    @Test
    void getAllPostsWithoutLanguageReturnsAll() {
        postService.getAllPosts(null);
        postService.getAllPosts("");

        verify(postRepository, org.mockito.Mockito.times(2)).findAll();
    }

    @Test
    void getAllPostsWithLanguageFiltersByUppercaseCode() {
        when(postRepository.findAllByLanguage("KY")).thenReturn(List.of());

        postService.getAllPosts("ky");

        verify(postRepository).findAllByLanguage("KY");
    }

    @Test
    void updatePostChangesLanguage() {
        Post existing = new Post();
        existing.setId(1L);
        existing.setLanguage("EN");
        Post incoming = new Post();
        incoming.setLanguage("RU");
        when(postRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post updated = postService.updatePost(1L, incoming);

        assertEquals("RU", updated.getLanguage());
    }

    @Test
    void updatePostKeepsLanguageWhenOmitted() {
        Post existing = new Post();
        existing.setId(1L);
        existing.setLanguage("KY");
        when(postRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post updated = postService.updatePost(1L, new Post());

        assertEquals("KY", updated.getLanguage());
    }

    @Test
    void updatePostKeepsOriginalPostedBy() {
        Post existing = new Post();
        existing.setId(1L);
        existing.setPostedBy("alice");
        Post incoming = new Post();
        incoming.setPostedBy("bob");
        when(postRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post updated = postService.updatePost(1L, incoming);

        assertEquals("alice", updated.getPostedBy());
    }

    @Test
    void feedReturnsEmptyWhenFollowingNobody() {
        when(followRepository.findByFollowerUsername("alice")).thenReturn(List.of());

        List<Post> feed = postService.getFeed("alice", null);

        assertEquals(List.of(), feed);
        org.mockito.Mockito.verifyNoInteractions(postRepository);
    }

    @Test
    void feedQueriesFollowedAuthorsNewestFirstWithOptionalLanguage() {
        Follow follow = new Follow();
        follow.setFollowerUsername("alice");
        follow.setFollowingUsername("bob");
        when(followRepository.findByFollowerUsername("alice")).thenReturn(List.of(follow));
        when(postRepository.findByPostedByInOrderByDateDesc(List.of("bob"))).thenReturn(List.of());
        when(postRepository.findByPostedByInAndLanguageOrderByDateDesc(List.of("bob"), "KY")).thenReturn(List.of());

        postService.getFeed("alice", null);
        postService.getFeed("alice", "ky");

        verify(postRepository).findByPostedByInOrderByDateDesc(List.of("bob"));
        verify(postRepository).findByPostedByInAndLanguageOrderByDateDesc(List.of("bob"), "KY");
    }

    @Test
    void getPostsByAuthorUsesNewestFirstQuery() {
        when(postRepository.findAllByPostedByOrderByDateDesc("bob")).thenReturn(List.of());

        postService.getPostsByAuthor("bob");

        verify(postRepository).findAllByPostedByOrderByDateDesc("bob");
    }

    @Test
    void authorAnalyticsReturnsZerosForUserWithNoPosts() {
        when(postRepository.findAllByPostedBy("nobody")).thenReturn(List.of());

        AuthorAnalytics analytics = postService.getAuthorAnalytics("nobody");

        assertEquals(0, analytics.getTotalPosts());
        assertEquals(0, analytics.getTotalViews());
        assertEquals(0, analytics.getTotalLikes());
        assertEquals(0, analytics.getTotalComments());
        assertEquals(null, analytics.getBestPostTitle());
        assertEquals(0, analytics.getBestPostViews());
    }

    @Test
    void authorAnalyticsSumsViewsLikesCommentsAndFindsBestPost() {
        Post first = new Post();
        first.setId(1L);
        first.setName("First");
        first.setPostedBy("author");
        first.setViewCount(10);
        first.setLikeCount(2);

        Post second = new Post();
        second.setId(2L);
        second.setName("Second");
        second.setPostedBy("author");
        second.setViewCount(25);
        second.setLikeCount(3);

        when(postRepository.findAllByPostedBy("author")).thenReturn(List.of(first, second));
        when(commentRepository.countByPostIdIn(anyCollection())).thenReturn(4L);

        AuthorAnalytics analytics = postService.getAuthorAnalytics("author");

        assertEquals(2, analytics.getTotalPosts());
        assertEquals(35, analytics.getTotalViews());
        assertEquals(5, analytics.getTotalLikes());
        assertEquals(4, analytics.getTotalComments());
        assertEquals("Second", analytics.getBestPostTitle());
        assertEquals(25, analytics.getBestPostViews());
    }
}
