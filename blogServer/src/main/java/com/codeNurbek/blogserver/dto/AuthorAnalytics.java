package com.codeNurbek.blogserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthorAnalytics {
    private long totalPosts;
    private long totalViews;
    private long totalLikes;
    private long totalComments;
    private String bestPostTitle;
    private long bestPostViews;
}
