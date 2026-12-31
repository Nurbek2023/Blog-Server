package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.entity.Post;
import com.codeNurbek.blogserver.repository.CommentRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private PostServiceImpl postService;

    @Test
    void createPostDefaultsLanguageToEn() {
        Post post = new Post();
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post created = postService.createPost(post);

        assertEquals("EN", created.getLanguage());
    }

    @Test
    void createPostKeepsSupportedLanguage() {
        Post post = new Post();
        post.setLanguage("ky");
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post created = postService.createPost(post);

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
}
