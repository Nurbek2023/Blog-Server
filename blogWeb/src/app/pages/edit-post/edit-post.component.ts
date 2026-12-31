import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { PostService } from 'src/app/service/post.service';
import { DEFAULT_LANGUAGE, POST_LANGUAGES } from 'src/app/model/post.model';

@Component({
  selector: 'app-edit-post',
  templateUrl: './edit-post.component.html',
  styleUrls: ['./edit-post.component.scss']
})
export class EditPostComponent {

  postForm!: FormGroup;
  tags: string[] = [];
  postId!: number;
  languages = POST_LANGUAGES;

  constructor(private fb: FormBuilder,
    private router: Router,
    private snackBar: MatSnackBar,
    private postService: PostService,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.postForm = this.fb.group({
      name: [null, Validators.required],
      content: [null, [Validators.required, Validators.maxLength(5000)]],
      img: [null],
      postedBy: [null, Validators.required],
      language: [DEFAULT_LANGUAGE, Validators.required]
    });

    this.postId = Number(this.route.snapshot.params['id']);
    this.getPostById();
  }

  getPostById() {
    this.postService.getPostById(this.postId).subscribe(res => {
      this.postForm.patchValue({
        name: res.name,
        content: res.content,
        img: res.img,
        postedBy: res.postedBy,
        language: res.language || DEFAULT_LANGUAGE
      });
      this.tags = res.tags || [];
    }, () => {
      this.snackBar.open('Something went wrong!!!', 'Ok');
    });
  }

  add(event: any) {
    const value = (event.value || '').trim();
    if (value) {
      this.tags.push(value);
    }
    event.chipInput!.clear();
  }

  remove(tag: any) {
    const index = this.tags.indexOf(tag);
    if (index >= 0) {
      this.tags.splice(index, 1);
    }
  }

  updatePost() {
    const data = this.postForm.value;
    data.tags = this.tags;

    this.postService.updatePost(this.postId, data).subscribe(() => {
      this.snackBar.open('Post updated', 'Ok');
      this.router.navigateByUrl('/view-all');
    }, () => {
      this.snackBar.open('Update failed', 'Ok');
    });
  }
}
