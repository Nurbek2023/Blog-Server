import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Post } from '../model/post.model';
import { AuthorAnalytics } from '../model/analytics.model';

const BASIC_URL = 'http://localhost:8080/';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  constructor(private http: HttpClient) { }

  createNewPost(data: Post):Observable<any>{
    return this.http.post(BASIC_URL+ `api/post`, data);
  }

  getAllPosts(language?: string):Observable<Post[]>{
    const params = language ? new HttpParams().set('language', language) : undefined;
    return this.http.get<Post[]>(BASIC_URL+ `api/post`, { params });
  }

  getPostById(postId:number):Observable<Post>{
    return this.http.get<Post>(BASIC_URL+ `api/post/${postId}`);
  }

  likePost(postId:number):Observable<any>{
    return this.http.put(BASIC_URL+ `api/post/${postId}/like`,{});
  }

  searchByName(name:string):Observable<any>{
    return this.http.get(BASIC_URL+ `api/post/search/${name}`);
  }

  deletePost(id:number):Observable<any>{
    return this.http.delete(BASIC_URL + `api/post/${id}`);
  }

  updatePost(id:number, post:Post):Observable<Post>{
    return this.http.put<Post>(BASIC_URL + `api/post/${id}`, post);
  }

  getMyAnalytics():Observable<AuthorAnalytics>{
    return this.http.get<AuthorAnalytics>(BASIC_URL + `api/post/analytics/me`);
  }

  getFeed(language?: string):Observable<Post[]>{
    const params = language ? new HttpParams().set('language', language) : undefined;
    return this.http.get<Post[]>(BASIC_URL + `api/post/feed`, { params });
  }

  getPostsByAuthor(username:string):Observable<Post[]>{
    return this.http.get<Post[]>(BASIC_URL + `api/post/author/${username}`);
  }
}
