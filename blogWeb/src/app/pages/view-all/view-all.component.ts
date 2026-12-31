import { Component } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from 'src/app/service/post.service';

@Component({
  selector: 'app-view-all',
  templateUrl: './view-all.component.html',
  styleUrls: ['./view-all.component.scss']
})
export class ViewAllComponent {

  allPosts:any;

  constructor(private postService: PostService,
    private snackBar: MatSnackBar){}

    ngOnInit(){
      this.getAllPosts();
    }

    getAllPosts(){
      this.postService.getAllPosts().subscribe(res =>{
        console.log(res);
        this.allPosts = res;
      }, error => {
        this.snackBar.open("Something went wrong","Ok")
      })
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
        this.allPosts = this.allPosts.filter((post: any) => post.id !== id);
        this.snackBar.open('Post deleted', 'Ok', { duration: 3000 });
      }, () => {
        this.snackBar.open('Delete failed', 'Ok', { duration: 3000 });
      });
    }

}
