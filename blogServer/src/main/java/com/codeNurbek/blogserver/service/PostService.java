package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.dto.AuthorAnalytics;
import com.codeNurbek.blogserver.entity.Post;

import java.util.List;

public interface PostService {

    Post createPost(Post post, String username);

    List<Post> getAllPosts();

    List<Post> getAllPosts(String language);

    public Post getPostById(Long postId);

    public void likePost(Long postId);

    public List<Post> searchByName(String name);

    public void deletePost(Long postId);

    public Post updatePost(Long postId, Post post);

    AuthorAnalytics getAuthorAnalytics(String username);

    List<Post> getFeed(String followerUsername, String language);

    List<Post> getPostsByAuthor(String username);
}
