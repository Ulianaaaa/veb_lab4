//это как глобальные суперспособности приложения. он запускается самым первым и внутри
//подключаются глобальные методы, типа навигации и выхода в интернет
import { ApplicationConfig } from '@angular/core'; //импортиируем тип данных
import { provideRouter } from '@angular/router'; //ф-ия Предоставить Маршрутизатор
import { routes } from './app.routes'; //импортируем пути
import { provideHttpClient, withFetch } from '@angular/common/http';//provideHttpClient-это инструмент,
// к-ый разрешает приложению отправлять запросы в интернет (GET, POST). без него, если отправить точку
// на сервер, ангуляр выдаст ошибку "No provider for HttpClient"
//withFetch: использум Fetch API, а не старый XHR

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes), //включили навигацию
    provideHttpClient()
  ]
};
