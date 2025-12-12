import { Injectable, inject } from '@angular/core';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import { Observable, of } from 'rxjs'; //Observable (наблюдаемый объект)-это поток данных
// там вроде в ангуляре не возвращаем просто "точку". надо возвращать "потокЭ, в к-ом когда-нибудь
// появится точка, это нужно для асинхронности чтоб не висло ничего
//of: это доп ф-ия. она берет обычные данные (тип цифру 5) и превращает их в поток, по сути это симуляия потока, к-го ждет ангулялр
import { Point } from '../models/point';
import {Auth} from './auth';
@Injectable({
  providedIn: 'root'
})
export class Api {
  private http = inject(HttpClient);
  private auth = inject(Auth); // Подключаем AuthService, чтобы брать токен

  private baseUrl = 'http://172.28.17.127:8080/api/points';

  // доп метод: создает заголовки с токеном
  private getHeaders() {
    const token = this.auth.getToken(); //берем токен и localstorage
    return {//создаем объект настроек
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`//сервер ищет именно заголовок Authorization
      })
    };
  }

  // Получить все точки
  getPoints() {
    return this.http.get<Point[]>(this.baseUrl, this.getHeaders());//сделай гет запрос на baseUrl и ожидай массив точек
    //вторым аргументом передаем наши права доступа (this.getHeaders()
  }

  // Отправить точку
  addPoint(point: any) {
    return this.http.post<Point>(this.baseUrl, point, this.getHeaders());//сделай пост запрос с тремя аргументами:
    //куда (url) , что отправить (точки) и заголовки (токен getHeaders)
  }
}
