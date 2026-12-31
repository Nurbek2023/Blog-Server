import { Component } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from 'src/app/service/post.service';
import { DEFAULT_LANGUAGE, POST_LANGUAGES, Post, PostLanguage } from 'src/app/model/post.model';
import { calculateReadingTime } from 'src/app/util/reading-time';

type LanguageFilter = '' | PostLanguage;

@Component({
  selector: 'app-view-all',
  templateUrl: './view-all.component.html',
  styleUrls: ['./view-all.component.scss']
})
export class ViewAllComponent {

  allPosts: Post[] = [];
  calculateReadingTime = calculateReadingTime;
  selectedLanguage: LanguageFilter = '';
  languageFilters: { value: LanguageFilter; label: string }[] = [
    { value: '', label: 'All' },
    ...POST_LANGUAGES.map(lang => ({ value: lang.code, label: lang.label }))
  ];

  constructor(private postService: PostService,
    private snackBar: MatSnackBar){}

    ngOnInit(){
      this.loadPosts();
    }

    filterByLanguage(language: LanguageFilter){
      this.selectedLanguage = language;
      this.loadPosts(language || undefined);
    }

    loadPosts(language?: string){
      this.postService.getAllPosts(language).subscribe(res =>{
        this.allPosts = res;
      }, error => {
        this.snackBar.open("Something went wrong","Ok")
      })
    }

    languageName(code?: string): string {
      return POST_LANGUAGES.find(lang => lang.code === (code || DEFAULT_LANGUAGE))?.label || 'English (EN)';
    }

    truncate(content: string, length = 300): string {
    if (!content) return '';
    return content.length > length ? content.substring(0, length) + '...' : content;
    }

    deletePost(id: number){
      const confirmed = window.confirm('Are you sure you want to delete this post?');
      if(!confirmed){
        return;
      }

      this.postService.deletePost(id).subscribe(() => {
        this.allPosts = this.allPosts.filter((post: Post) => post.id !== id);
        this.snackBar.open('Post deleted', 'Ok', { duration: 3000 });
      }, () => {
        this.snackBar.open('Delete failed', 'Ok', { duration: 3000 });
      });
    }

}
