package com.codeNurbek.blogserver.controller;

import com.codeNurbek.blogserver.service.FollowService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/follows")
@Tag(name = "Follows")
@SecurityRequirement(name = "bearerAuth")
public class FollowController {

    @Autowired
    private FollowService followService;

    @PostMapping("/{username}")
    public ResponseEntity<?> follow(@PathVariable String username, Authentication authentication){
        try{
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(followService.follow(authentication.getName(), username));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<?> unfollow(@PathVariable String username, Authentication authentication){
        try{
            return ResponseEntity.ok(followService.unfollow(authentication.getName(), username));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{username}")
    public ResponseEntity<?> getStatus(@PathVariable String username, Authentication authentication){
        try{
            return ResponseEntity.ok(followService.getStatus(authentication.getName(), username));
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
