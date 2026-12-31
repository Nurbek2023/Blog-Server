import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';

const BASIC_URL = 'http://localhost:8080/';
const TOKEN_KEY = 'blog_token';
const USERNAME_KEY = 'blog_username';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  constructor(private http: HttpClient) { }

  register(data: { username: string; email: string; password: string }): Observable<any> {
    return this.http.post(BASIC_URL + 'api/auth/register', data).pipe(
      tap((res: any) => this.saveAuth(res))
    );
  }

  login(data: { username: string; password: string }): Observable<any> {
    return this.http.post(BASIC_URL + 'api/auth/login', data).pipe(
      tap((res: any) => this.saveAuth(res))
    );
  }

  saveAuth(res: any): void {
    if (res && res.token) {
      localStorage.setItem(TOKEN_KEY, res.token);
    }
    if (res && res.username) {
      localStorage.setItem(USERNAME_KEY, res.username);
    }
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USERNAME_KEY);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  getUsername(): string | null {
    return localStorage.getItem(USERNAME_KEY);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}
