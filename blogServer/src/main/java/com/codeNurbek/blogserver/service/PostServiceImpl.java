package com.codeNurbek.blogserver.service;

import com.codeNurbek.blogserver.dto.AuthorAnalytics;
import com.codeNurbek.blogserver.entity.Comment;
import com.codeNurbek.blogserver.entity.Follow;
import com.codeNurbek.blogserver.entity.Post;
import com.codeNurbek.blogserver.repository.CommentRepository;
import com.codeNurbek.blogserver.repository.FollowRepository;
import com.codeNurbek.blogserver.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private FollowRepository followRepository;

    public Post createPost(Post post, String username){
        post.setPostedBy(username);
        post.setLikeCount(0);
        post.setViewCount(0);
        post.setDate(new Date());
        post.setLanguage(normalizeLanguage(post.getLanguage()));

        return postRepository.save(post);
    }

    public List<Post> getAllPosts(){
        return postRepository.findAll();
    }

    public List<Post> getAllPosts(String language){
        if(language == null || language.isBlank()){
            return postRepository.findAll();
        }
        return postRepository.findAllByLanguage(language.trim().toUpperCase());
    }

    public Post getPostById(Long postId){
        Optional <Post> optionalPost= postRepository.findById(postId);
        if(optionalPost.isPresent()){
            Post post = optionalPost.get();
            post.setViewCount(post.getViewCount()+1);
            return postRepository.save(post);
        }else{
            throw new EntityNotFoundException("Post not found");
        }
    }

    public void likePost(Long postId){
        Optional<Post> optionalPost= postRepository.findById(postId);
        if(optionalPost.isPresent()){
            Post post = optionalPost.get();
            post.setLikeCount(post.getLikeCount()+1);
            postRepository.save(post);
        }else{
            throw new EntityNotFoundException("Post not found with id: " + postId);
        }
    }

    public List<Post> searchByName(String name){
        return postRepository.findAllByNameContaining(name);
    }

    @Transactional
    public void deletePost(Long postId){
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + postId));

        List<Comment> comments = commentRepository.findByPostId(postId);
        if(comments != null && !comments.isEmpty()){
            commentRepository.deleteAll(comments);
        }

        postRepository.delete(post);
    }

    public Post updatePost(Long postId, Post post){
        Post existingPost = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + postId));

        existingPost.setName(post.getName());
        existingPost.setContent(post.getContent());
        existingPost.setImg(post.getImg());
        existingPost.setTags(post.getTags());
        String updatedLanguage = post.getLanguage() == null || post.getLanguage().isBlank()
                ? existingPost.getLanguage()
                : post.getLanguage();
        existingPost.setLanguage(normalizeLanguage(updatedLanguage));

        return postRepository.save(existingPost);
    }

    @Transactional(readOnly = true)
    public AuthorAnalytics getAuthorAnalytics(String username){
        List<Post> posts = postRepository.findAllByPostedBy(username);
        if(posts.isEmpty()){
            return new AuthorAnalytics(0, 0, 0, 0, null, 0);
        }

        long totalViews = 0;
        long totalLikes = 0;
        Post bestPost = posts.get(0);
        for(Post post : posts){
            totalViews += post.getViewCount();
            totalLikes += post.getLikeCount();
            if(post.getViewCount() > bestPost.getViewCount()){
                bestPost = post;
            }
        }

        List<Long> postIds = posts.stream()
                .map(Post::getId)
                .collect(Collectors.toList());
        long totalComments = commentRepository.countByPostIdIn(postIds);

        return new AuthorAnalytics(
                posts.size(),
                totalViews,
                totalLikes,
                totalComments,
                bestPost.getName(),
                bestPost.getViewCount()
        );
    }

    @Transactional(readOnly = true)
    public List<Post> getFeed(String followerUsername, String language){
        List<String> followedUsernames = followRepository.findByFollowerUsername(followerUsername).stream()
                .map(Follow::getFollowingUsername)
                .collect(Collectors.toList());
        if(followedUsernames.isEmpty()){
            return List.of();
        }
        if(language == null || language.isBlank()){
            return postRepository.findByPostedByInOrderByDateDesc(followedUsernames);
        }
        return postRepository.findByPostedByInAndLanguageOrderByDateDesc(
                followedUsernames, language.trim().toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<Post> getPostsByAuthor(String username){
        return postRepository.findAllByPostedByOrderByDateDesc(username);
    }

    private String normalizeLanguage(String language){
        if(language == null || language.isBlank()){
            return "EN";
        }
        String normalized = language.trim().toUpperCase();
        return switch (normalized) {
            case "KY", "RU", "EN" -> normalized;
            default -> "EN";
        };
    }
}
