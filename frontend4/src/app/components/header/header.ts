import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common'; // для *ngIf
import {Auth} from '../../services/auth';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header {
  authService = inject(Auth); //это вот как рах внедрение зависимости -Dependency Injection
  //оно надо тк шапка (Header)глупая и умеет только отображать текст. она не мжет удалять токены,
  //перенаправлять или тп. этим занимается -AuthService. а с помощью ф-ии inject() мы тип говорим
  // ангуляру чтобы он дла пульт управления от авторизации и после этого переменнпя
  //this.authService -это связь с логикой входа/выхода

  logout() {
    this.authService.logout();//сработает при нажатии ф-ии выход
  }
}
