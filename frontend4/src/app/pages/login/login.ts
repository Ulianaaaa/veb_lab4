import { Component, inject, ChangeDetectorRef } from '@angular/core'; //тут используем декоратор @Component
import { CommonModule } from '@angular/common';//это для команд типа *ngIf и *ngFor
import { FormsModule } from '@angular/forms';//это для связывания данных [(ngModel)]
//те в JSF у нас value="#{bean.x}" чтобы в ангуляре написать так же, нужен FormsModule
import { Router } from '@angular/router';//чтоб написать ссылку, к-ая меняет страницу без перезагрузки
// браузера тип как h:link
import { Header } from '../../components/header/header';//импорт шапки
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-login', //это название html тега, если где-то в другом файле написать
  // <app-login></app-login>, то в том месте появится эта страница входа
  standalone: true,
  imports: [CommonModule, FormsModule, Header],
  // сюда подключаем модули, к-ые нужны на этой странице, типо шапка, форма и тд
  templateUrl: './login.html', //связываем файлы, те внешний вид фацла лежит в login.html
  styleUrl: './login.css'//а стиль лежит в login.css
})

export class Login {
  authService = inject(Auth); //сервис авторизации
  router = inject(Router); //сервис навигации
  private cdr = inject(ChangeDetectorRef)
  username = ''; //здесь храниится то, что пользватель вводит в поля
  password = '';
  isRegister = false; //если false - значит показывает вход, если тру - регистрация
  errorMessage = '';


  onSubmit() { //метод отправки формы
    this.errorMessage = '';
    const user = { username: this.username, password: this.password };
    if (this.isRegister) {
      this.authService.register(user).subscribe({
        next: (response) => {
          // Сработает, если сервер ответил 200 OK
          alert('Успешно! Теперь войдите.');
          this.isRegister = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          // Сработает, если сервер ответил 400 (ошибка)
          console.log(err);
          this.errorMessage = 'Ошибка регистрации (возможно, имя занято)';
          this.cdr.detectChanges();
        }
      });

    } else {
      this.authService.login(user).subscribe({
        next: (response) => {
          // Если токен получен - переходим на главную
          this.router.navigate(['/main']);
        },
        error: (err) => {
          this.errorMessage = 'Неверный логин или пароль';
          this.cdr.detectChanges();
        }
      });
    }
  }

  toggleMode() {
    this.isRegister = !this.isRegister;
    this.errorMessage = '';
  }
}
