import { Component } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from 'src/app/service/post.service';
import { calculateReadingTime } from 'src/app/util/reading-time';

@Component({
  selector: 'app-search-by-name',
  templateUrl: './search-by-name.component.html',
  styleUrls: ['./search-by-name.component.scss']
})
export class SearchByNameComponent {

  result:any = [];
  name:any = "";
  calculateReadingTime = calculateReadingTime;

  constructor(private postService:PostService,
    private snackBar:MatSnackBar,
  ){}
  
  searchByName(){
    this.postService.searchByName(this.name).subscribe(res=>{
      this.result = res;
      console.log(this.result);
    },error=>{
      this.snackBar.open("Something went wrong !!!","Ok");
    })
  }

}
