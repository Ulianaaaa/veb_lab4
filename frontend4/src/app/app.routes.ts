//по сути это как карта в навигаторе, показывает куда переходить если пользователь введт адрес
import { Routes } from '@angular/router';
import {Login} from './pages/login/login';
import {Main} from './pages/main/main';


export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'main', component: Main },
  { path: '**', redirectTo: 'login' }
];
