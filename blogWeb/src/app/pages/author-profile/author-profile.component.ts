import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute } from '@angular/router';
import { PostService } from 'src/app/service/post.service';
import { POST_LANGUAGES, Post } from 'src/app/model/post.model';
import { calculateReadingTime } from 'src/app/util/reading-time';

@Component({
  selector: 'app-author-profile',
  templateUrl: './author-profile.component.html',
  styleUrls: ['./author-profile.component.scss']
})
export class AuthorProfileComponent implements OnInit {

  username: string = '';
  authorPosts: Post[] = [];
  notFound = false;
  loading = true;
  calculateReadingTime = calculateReadingTime;

  constructor(private route: ActivatedRoute,
    private postService: PostService,
    private snackBar: MatSnackBar) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.username = params.get('username') || '';
      this.loadAuthorPosts();
    });
  }

  loadAuthorPosts(): void {
    if (!this.username) return;
    this.loading = true;
    this.postService.getPostsByAuthor(this.username).subscribe(res => {
      this.authorPosts = res;
      this.loading = false;
    }, () => {
      this.loading = false;
      this.snackBar.open('Could not load author posts', 'Ok', { duration: 3000 });
    });
  }

  languageName(code?: string): string {
    return POST_LANGUAGES.find(lang => lang.code === (code || 'EN'))?.label || 'English (EN)';
  }

  truncate(content: string, length = 300): string {
    if (!content) return '';
    return content.length > length ? content.substring(0, length) + '...' : content;
  }
}
