import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from 'src/app/service/auth.service';
import { CommentService } from 'src/app/service/comment.service';
import { PostService } from 'src/app/service/post.service';
import { calculateReadingTime } from 'src/app/util/reading-time';

@Component({
  selector: 'app-view-post',
  templateUrl: './view-post.component.html',
  styleUrls: ['./view-post.component.scss']
})
export class ViewPostComponent {

  postId = this.activatedRoute.snapshot.params['id'];
  postData :any;
  comments:any;
  calculateReadingTime = calculateReadingTime;

  commentForm!: FormGroup;

  constructor(private postService: PostService,
    private activatedRoute: ActivatedRoute,
    private matSnackBar: MatSnackBar,
    private fb:FormBuilder,
    private commentService:CommentService,
    private authService: AuthService
  ){}

  ngOnInit(){
    console.log(this.postId);
    this.getPostById();

    const username = this.authService.getUsername();
    this.commentForm = this.fb.group({
      postedBy: [username, Validators.required],
      content: [null, Validators.required]
    }) 
  }

  publishComment(){
    const postedBy= this.commentForm.get('postedBy')?.value;
    const content= this.commentForm.get('content')?.value;

    this.commentService.createComment(this.postId, postedBy, content).subscribe(res=>{
      this.matSnackBar.open("Comment Published Successfully","Ok");
      this.getCommentsByPost();
    },error=>{
      this.matSnackBar.open("Something went wrong!!!","Ok")
    })
  }

  getCommentsByPost(){
    this.commentService.getAllCommentsByPost(this.postId).subscribe(res=>{
      this.comments = res;
    }, error=>{
      this.matSnackBar.open("Something went wrong!!!","Ok")
    })
  }

  getPostById(){
    this.postService.getPostById(this.postId).subscribe(res=>{
      this.postData = res;
      console.log(res);
      this.getCommentsByPost();
    }, error=>{
      this.matSnackBar.open("Something went wrong !!!","ok")
    })
  }

  likePost(){
    this.postService.likePost(this.postId).subscribe((response)=>{
      this.matSnackBar.open("Post liked successfully","ok");
      this.getPostById();      
    },(error)=>{
      this.matSnackBar.open("Something went wrong !!!","ok")

    })
  }

}
