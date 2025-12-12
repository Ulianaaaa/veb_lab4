//самйы главный файл по сути управляет всейстраницей
import { Component, inject, OnInit, ChangeDetectorRef} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Header } from '../../components/header/header';
import { Graph } from '../../components/graph/graph';
import { Api } from '../../services/api';
import { Point } from '../../models/point';

@Component({
  selector: 'app-main',
  standalone: true,
  imports: [CommonModule, FormsModule, Header, Graph],
  templateUrl: './main.html',
  styleUrl: './main.css'
})

export class Main {
  api = inject(Api); //через api можно отправлчть теперь данные
  cdr = inject(ChangeDetectorRef) //детектор изменений

  xValues = [-5, -4, -3, -2, -1, 0, 1, 2, 3];
  rValues = [1, 2, 3, 4, 5];

  selectedX: number = 0;
  yValue: string = "0";
  rValue: number = 1;

  results: Point[] = [];//список всех точек
  errorMessage: string = '';//текст ошибки валидации

  ngOnInit() {
    this.api.getPoints().subscribe({
      next: data => {
        this.results = data;
        this.cdr.detectChanges(); //обновляем экран сразу послше загрузки
      },
      error: (err) =>
        console.error(err)
    });
  }
  checkPoint() { //метод проверки валидности

    if (this.yValue.toString().includes(',')){
      this.errorMessage = 'Используйте точку в качестве разделителя';
      this.cdr.detectChanges();
      return;
    }
    let y = parseFloat(this.yValue);
    if (isNaN(y)) {
      this.errorMessage = 'Y должен быть числом';
      return;
    }
    if (y <= -3 || y >= 3) {
      this.errorMessage = 'Y должен быть от -3 до 3';
      return;
    }
    this.errorMessage = '';

    const startTime = performance.now();
    const x = this.selectedX;
    const r = this.rValue;

    const inRect = (x >= 0 && x <= r) && (y <= 0 && y >= -r);
    const inTri = (x <= 0 && y <= 0) && (y >= -x - r / 2);
    const inCircle = (x <= 0 && y >= 0) && (x * x + y * y <= (r / 2) * (r / 2));
    const isHit = inRect || inTri || inCircle;

    const endTime = performance.now();
    const execTime = endTime - startTime;
    const pointRequest: Point = {
      x: this.selectedX,
      y: y,
      r: this.rValue,
      hit: isHit,
      checkedTime: new Date().toLocaleTimeString(),
      executionTime: execTime
    };

    //this.results = [point, ...this.results]; //добавить в начало таблицы

    this.api.addPoint(pointRequest).subscribe({
      // this.api.addPoint(point) - отправляем точку, те мы вызываем метод сервиса. и он возвращает объект
      // типа Observable-это как обещение.subscribe -это типо мы ждем ответ от сервера. далее res -
      //это интсрукция что длеать когла придет ответ
      next: (res : Point) => {
        this.results = [res, ...this.results]; //добавить в начало таблицы
        this.cdr.detectChanges();
      },
      error: (err) =>
        console.error(err)
    });

  }

  onGraphClick(coords: {x: number, y: number}) { //метод по клику графику
    this.selectedX = coords.x;
    this.yValue = coords.y.toFixed(2); //округляем до 2 знаков после запятой
    this.checkPoint();//срауз вызываем проверку
  }
}
