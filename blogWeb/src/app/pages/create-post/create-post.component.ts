import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/service/auth.service';
import { PostService } from 'src/app/service/post.service';
import { DEFAULT_LANGUAGE, POST_LANGUAGES } from 'src/app/model/post.model';

@Component({
  selector: 'app-create-post',
  templateUrl: './create-post.component.html',
  styleUrls: ['./create-post.component.scss']
})
export class CreatePostComponent {

  postForm! : FormGroup;
  tags:string[] = [];
  languages = POST_LANGUAGES;

  constructor(private fb: FormBuilder,
    private router: Router,
    private snackBar: MatSnackBar,
    private postService: PostService,
    private authService: AuthService

  ){}


  ngOnInit(){
    const username = this.authService.getUsername();
    this.postForm = this.fb.group({
      name:[null, Validators.required],
      content:[null, [Validators.required, Validators.maxLength(5000)]],
      img: [null],
      postedBy : [username, Validators.required],
      language: [DEFAULT_LANGUAGE, Validators.required]
    })
  }

  add(event:any){
    const value = (event.value || '').trim();
    if(value){
      this.tags.push(value);
    }

    event.chipInput!.clear();
  }

  remove(tag:any){
    const index = this.tags.indexOf(tag)

    if(index >= 0){
      this.tags.splice(index,1);
    }

  }

  createPost(){
    const data = this.postForm.value;
    data.tags = this.tags;

    this.postService.createNewPost(data).subscribe(res=>{
      this.snackBar.open("Post created successfully !!!","Ok");
      this.router.navigateByUrl("/");
    }, error =>{
      this.snackBar.open("Something went wrong!!!", "Ok")
    })
  }
}
