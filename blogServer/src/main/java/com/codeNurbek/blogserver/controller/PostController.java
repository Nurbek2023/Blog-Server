package com.codeNurbek.blogserver.controller;

import com.codeNurbek.blogserver.entity.Post;
import com.codeNurbek.blogserver.service.PostService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/post")
@CrossOrigin(origins = "*")
@Tag(name = "Posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> createPost(@RequestBody Post post, Authentication authentication){
        try {
            Post createdPost = postService.createPost(post, authentication.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts(@RequestParam(required = false) String language){
        try{
            return ResponseEntity.status(HttpStatus.OK).body(postService.getAllPosts(language));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/feed")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<Post>> getFeed(@RequestParam(required = false) String language,
                                              Authentication authentication){
        try{
            return ResponseEntity.ok(postService.getFeed(authentication.getName(), language));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/author/{username}")
    public ResponseEntity<List<Post>> getPostsByAuthor(@PathVariable String username){
        try{
            return ResponseEntity.ok(postService.getPostsByAuthor(username));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/analytics/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> getMyAnalytics(Authentication authentication){
        try{
            return ResponseEntity.ok(postService.getAuthorAnalytics(authentication.getName()));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable Long postId){
        try{
            Post post = postService.getPostById(postId);
            return ResponseEntity.ok(post);
        }
        catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{postId}/like")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> likePost(@PathVariable Long postId){
        try{
            postService.likePost(postId);
            return ResponseEntity.ok(new String[]{"Post liked successfully."});
        }catch (EntityNotFoundException e ){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<?> searchByName(@PathVariable String name){
        try{
            return ResponseEntity.status(HttpStatus.OK).body(postService.searchByName(name));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{postId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> deletePost(@PathVariable Long postId){
        try{
            postService.deletePost(postId);
            return ResponseEntity.ok().build();
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{postId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> updatePost(@PathVariable Long postId, @RequestBody Post post){
        try{
            Post updatedPost = postService.updatePost(postId, post);
            return ResponseEntity.ok(updatedPost);
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
