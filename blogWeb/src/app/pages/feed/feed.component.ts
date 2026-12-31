import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from 'src/app/service/post.service';
import { POST_LANGUAGES, Post, PostLanguage } from 'src/app/model/post.model';
import { calculateReadingTime } from 'src/app/util/reading-time';

type LanguageFilter = '' | PostLanguage;

@Component({
  selector: 'app-feed',
  templateUrl: './feed.component.html',
  styleUrls: ['./feed.component.scss']
})
export class FeedComponent implements OnInit {

  feedPosts: Post[] = [];
  loading = true;
  calculateReadingTime = calculateReadingTime;
  selectedLanguage: LanguageFilter = '';
  languageFilters: { value: LanguageFilter; label: string }[] = [
    { value: '', label: 'All' },
    ...POST_LANGUAGES.map(lang => ({ value: lang.code, label: lang.label }))
  ];

  constructor(private postService: PostService,
    private snackBar: MatSnackBar) {}

  ngOnInit(): void {
    this.loadFeed();
  }

  filterByLanguage(language: LanguageFilter): void {
    this.selectedLanguage = language;
    this.loadFeed(language || undefined);
  }

  loadFeed(language?: string): void {
    this.loading = true;
    this.postService.getFeed(language).subscribe(res => {
      this.feedPosts = res;
      this.loading = false;
    }, () => {
      this.loading = false;
      this.snackBar.open('Could not load your feed', 'Ok', { duration: 3000 });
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
