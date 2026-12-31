import { Component, Input, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/service/auth.service';
import { FollowService } from 'src/app/service/follow.service';
import { FollowStatus } from 'src/app/model/follow.model';

@Component({
  selector: 'app-author-follow',
  templateUrl: './author-follow.component.html',
  styleUrls: ['./author-follow.component.scss']
})
export class AuthorFollowComponent implements OnInit {

  @Input() username!: string;
  @Input() showButton: boolean = true;
  @Input() showCounts: boolean = false;

  status: FollowStatus | null = null;
  busy = false;

  constructor(private followService: FollowService,
    private authService: AuthService,
    private router: Router,
    private snackBar: MatSnackBar) {}

  ngOnInit(): void {
    if (this.isLoggedIn && !this.isSelf) {
      this.loadStatus();
    }
  }

  get isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  get isSelf(): boolean {
    return this.authService.getUsername() === this.username;
  }

  get canFollow(): boolean {
    return this.isLoggedIn && !this.isSelf && !!this.username;
  }

  get isFollowing(): boolean {
    return !!this.status?.following;
  }

  loadStatus(): void {
    if (!this.username) return;
    this.followService.getStatus(this.username).subscribe({
      next: (data) => this.status = data,
      error: () => this.status = null
    });
  }

  toggleFollow(): void {
    if (this.busy || !this.canFollow) return;
    this.busy = true;
    const call = this.isFollowing
      ? this.followService.unfollow(this.username)
      : this.followService.follow(this.username);

    call.subscribe({
      next: (data) => {
        this.status = data;
        this.busy = false;
      },
      error: (err) => {
        this.busy = false;
        const message = err?.status === 409 ? 'Already following this author'
          : err?.status === 404 ? 'Author not found'
          : 'Something went wrong';
        this.snackBar.open(message, 'Ok', { duration: 3000 });
      }
    });
  }

  goToAuthor(): void {
    if (this.username) {
      this.router.navigate(['/author', this.username]);
    }
  }
}
