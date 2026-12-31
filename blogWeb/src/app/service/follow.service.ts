import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { FollowStatus } from '../model/follow.model';

const BASIC_URL = 'http://localhost:8080/';

@Injectable({
  providedIn: 'root'
})
export class FollowService {

  constructor(private http: HttpClient) { }

  getStatus(username: string): Observable<FollowStatus> {
    return this.http.get<FollowStatus>(BASIC_URL + `api/follows/${username}`);
  }

  follow(username: string): Observable<FollowStatus> {
    return this.http.post<FollowStatus>(BASIC_URL + `api/follows/${username}`, {});
  }

  unfollow(username: string): Observable<FollowStatus> {
    return this.http.delete<FollowStatus>(BASIC_URL + `api/follows/${username}`);
  }
}
