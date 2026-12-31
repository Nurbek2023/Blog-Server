import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthorAnalytics } from 'src/app/model/analytics.model';
import { AuthService } from 'src/app/service/auth.service';
import { PostService } from 'src/app/service/post.service';

@Component({
  selector: 'app-analytics',
  templateUrl: './analytics.component.html',
  styleUrls: ['./analytics.component.scss']
})
export class AnalyticsComponent implements OnInit {

  analytics: AuthorAnalytics | null = null;
  loading = true;
  error = false;
  username: string | null = null;

  constructor(private postService: PostService,
    private authService: AuthService,
    private snackBar: MatSnackBar) {}

  ngOnInit(): void {
    this.username = this.authService.getUsername();
    this.loadAnalytics();
  }

  loadAnalytics(): void {
    this.postService.getMyAnalytics().subscribe({
      next: (data) => {
        this.analytics = data;
        this.loading = false;
      },
      error: () => {
        this.error = true;
        this.loading = false;
        this.snackBar.open('Could not load analytics', 'Ok', { duration: 3000 });
      }
    });
  }
}
