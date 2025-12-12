//этот фацл для управления безопасностью. те пускать пользвателя или нет , запоминать если
//он вошел и выбрасывать при выходе
import { Injectable, inject } from '@angular/core';//Injectable-это декоратор, к-ый говорит ангуляру:
// этот класс -сервис. и его можно внедрять в другие классы
//inject - ф-ия, чтоб получать доступ к другим инструментам (роутеру, HTTP) без использования конструктора
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import {tap} from 'rxjs';
import {AuthRequest, JwtResponse} from '../models/auth-types';

@Injectable({ //пометили класс как сервис
  providedIn: 'root' //и создаем сервис на самом всоком уровне, те в корне (един и доступен всем-синглтон)
})
export class Auth {
  // Используем inject для внедрения зависимостей (новый стиль Angular)
  private router = inject(Router); //теперь с помощью this.router мы можем менять страницы
  private http = inject(HttpClient);
  private baseUrl = 'http://172.28.17.127:8080/api/auth'; //aдрес бэкенда
  private tokenKey='auth_token';

  register(user: { username: string; password: string }) { //user - это объект {username:"", password:""}
    return this.http.post(`${this.baseUrl}/register`, user, { responseType: 'text' });
    // пост запрос по адресу , с телом юзер (ангуляр превращает этот объект в джсон) и отправляет
    //responseType: 'text' d AuthController джава код вернет строку а не джсон, поэтому мы указываем это, типо чтоб ждал обычный текст
  }

  login(user: AuthRequest) {
    return this.http.post<JwtResponse>(`${this.baseUrl}/login`, user)
      .pipe( //пайп - подслушивание ответа, мы не меняем ответ, просто выполняем действие по пути
        tap(response => {//тап перехватывает токен, сохраняет в карман боаузера и отдает ответ дальше
          if (response.token) { //если токен пришел - сохраняем в браузер в ящик с надписью auth_token
            localStorage.setItem(this.tokenKey, response.token);
          }
        })
      );
  }


  logout() {
    localStorage.removeItem(this.tokenKey); // удаляем токен
    this.router.navigate(['/login']); // кидаем на страницу входа
  }

  // прверка зашел ли пользователь
  isLoggedIn(): boolean {
    return !!localStorage.getItem(this.tokenKey); //мы пытаемся достать токени и если он ест
    //вернется строка типа fake-token-123, если нет то вернется null. и если нул, то выдаст фолс
  }

  // получить сам токен (чтобы прикреплять к запросам)
  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }
}
