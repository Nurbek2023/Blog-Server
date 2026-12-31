import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CreatePostComponent } from './pages/create-post/create-post.component';
import { ViewAllComponent } from './pages/view-all/view-all.component';
import { ViewPostComponent } from './pages/view-post/view-post.component';
import { SearchByNameComponent } from './pages/search-by-name/search-by-name.component';
import { EditPostComponent } from './pages/edit-post/edit-post.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { AuthGuard } from './service/auth.guard';
import { AnalyticsComponent } from './pages/analytics/analytics.component';
import { FeedComponent } from './pages/feed/feed.component';
import { AuthorProfileComponent } from './pages/author-profile/author-profile.component';

const routes: Routes = [
  {path:'', redirectTo:'/view-all', pathMatch:'full'},
  {path:'create-post',component: CreatePostComponent, canActivate: [AuthGuard]},
  {path:'view-all',component: ViewAllComponent},
  {path:'search-by-name',component: SearchByNameComponent},
  {path:'view-post/:id',component: ViewPostComponent},
  {path:'edit-post/:id',component: EditPostComponent, canActivate: [AuthGuard]},
  {path:'analytics',component: AnalyticsComponent, canActivate: [AuthGuard]},
  {path:'feed',component: FeedComponent, canActivate: [AuthGuard]},
  {path:'author/:username',component: AuthorProfileComponent},
  {path:'login',component: LoginComponent},
  {path:'register',component: RegisterComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
