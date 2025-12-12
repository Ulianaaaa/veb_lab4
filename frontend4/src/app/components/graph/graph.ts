import { Component, ElementRef, Input, OnChanges, ViewChild, Output, EventEmitter, AfterViewInit } from '@angular/core';
//достаем нужные детали из коробки ангуляра: ElementRef - обертка для доступа к реал тегу http канвас
//Input: декоратор, чтобы принимать данные от родителя (R, точки)
// Output, EventEmitter: инструменты, чтобы отправлять данные родителю (координаты клика)
// OnChanges: интерфейс, кый следит за изменениями входных данных
// ViewChild: чтобы найти элемент внутри HTML шаблона по  ID
@Component({
  selector: 'app-graph',
  standalone: true,
  templateUrl: './graph.html',
  styleUrl: './graph.css'
})
export class Graph implements OnChanges, AfterViewInit { //метод ngOnChanges чтобы перерисовывать график, когда пользватель меняет радиус R
  @ViewChild('graphCanvas', { static: false }) canvasRef!: ElementRef<HTMLCanvasElement>;
//@ViewChild('graphCanvas') находит в HTML тег, у кго написано <canvas #graphCanvas ...>"
// canvasRef переменная, чз к0ую мы можем рисовать
// !: этот хнак значит, что ругатьяс не надо, тк эл сущ
  @Input() rValue: number = 1; // инпут принимает от Main R и точки для отрисовки
  @Input() points: any[] = [];

  @Output() mapClick = new EventEmitter<{x: number, y: number}>();
//когда пользователь кликнет по графику, этот компонент не будет сам отправлять запрос на сервер
// он просто крикнет в аутпут, что был клик в координатах х, у

  private ctx!: CanvasRenderingContext2D; //кисточа для рисования
  private width = 400;
  private height = 400;
  private scale = 30; // масштаб

  ngAfterViewInit() {
    this.draw(); // Рисуем первый раз, когда страница готова
  }

  ngOnChanges() { //метод перерисовки при измнение раиуса или точек
    if (this.canvasRef) {
      this.draw();
    }
  }

  draw() { //сама рисовка
    if (!this.canvasRef) return;
    const canvas = this.canvasRef.nativeElement; //получаем сам эл канвас
    this.ctx = canvas.getContext('2d')!; //кисточку (2д контекст)
    this.ctx.clearRect(0, 0, this.width, this.height); //стираем старое

    this.drawGrid();
    this.drawArea(this.rValue); //рисуем фигуры
    this.drawAxes();//оси
    this.drawPoints();
  }

  drawGrid() {
    const ctx = this.ctx;
    ctx.strokeStyle = '#e0e0e0'; // Светло-серый цвет
    ctx.lineWidth = 0.5; // Тонкие линии

    // Вертикальные линии
    // Начинаем от центра и идем вправо
    for (let x = this.width / 2; x < this.width; x += this.scale) {
      ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, this.height); ctx.stroke();
    }
    // Начинаем от центра и идем влево
    for (let x = this.width / 2; x > 0; x -= this.scale) {
      ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, this.height); ctx.stroke();
    }

    // Горизонтальные линии
    // От центра вниз
    for (let y = this.height / 2; y < this.height; y += this.scale) {
      ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(this.width, y); ctx.stroke();
    }
    // От центра вверх
    for (let y = this.height / 2; y > 0; y -= this.scale) {
      ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(this.width, y); ctx.stroke();
    }
  }

  drawArea(r: number) {
    if (r <= 0) return;
    const ctx = this.ctx;
    const center = this.width / 2; //центр (200, 200)
    const rScaled = r * this.scale; //переводим радиус из мат. единиц в пиксели

    ctx.fillStyle = 'rgba(147, 157, 122, 0.5)'; //цвет заливки
    ctx.beginPath();
    ctx.rect(center, center, rScaled, rScaled);//прямоугольник

    ctx.moveTo(center, center);//трегуольник
    ctx.lineTo(center, center + rScaled/2);
    ctx.lineTo(center - rScaled/2, center);

    ctx.arc(center, center, rScaled/2, Math.PI, 1.5 * Math.PI);//круг
    ctx.lineTo(center, center);

    ctx.fill();
  }

  drawAxes() {
    const ctx = this.ctx;
    const center = this.width / 2;
    ctx.strokeStyle = '#535a42';
    ctx.fillStyle = '#535a42';
    ctx.lineWidth = 2;
    ctx.beginPath();
    // Ось X
    ctx.beginPath();
    ctx.moveTo(0, center);
    ctx.lineTo(this.width, center);
    ctx.stroke();

    // Стрелка оси X
    ctx.beginPath();
    ctx.moveTo(this.width, center);
    ctx.lineTo(this.width - 10, center - 5);
    ctx.lineTo(this.width - 10, center + 5);
    ctx.fill();

    // Ось Y
    ctx.beginPath();
    ctx.moveTo(center, 0);
    ctx.lineTo(center, this.height);
    ctx.stroke();

    // Стрелка оси Y
    ctx.beginPath();
    ctx.moveTo(center, 0);
    ctx.lineTo(center - 5, 10);
    ctx.lineTo(center + 5, 10);
    ctx.fill();

    // Подписи осей
    ctx.font = 'bold 16px Arial';
    ctx.fillText('X', this.width - 20, center - 10); // Буква X справа
    ctx.fillText('Y', center + 10, 20);              // Буква Y сверху

    // Нолик в центре
    ctx.font = '12px Arial';
    ctx.fillText('0', center + 5, center + 15);
    ctx.stroke();

    ctx.font = '12px Arial';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'top';

    for (let i = -5; i <= 5; i++) {
      if (i === 0) continue; // Ноль не рисуем дважды

      const x = center + i * this.scale;
      const y = center - i * this.scale;

      // Засечки на оси X
      ctx.beginPath();
      ctx.moveTo(x, center - 5);
      ctx.lineTo(x, center + 5);
      ctx.stroke();
      // Цифра под засечкой
      ctx.fillText(i.toString(), x, center + 10);

      // Засечки на оси Y
      ctx.beginPath();
      ctx.moveTo(center - 5, y);
      ctx.lineTo(center + 5, y);
      ctx.stroke();
      // Цифра рядом с засечкой (смещаем текст левее)
      ctx.save(); // Сохраняем настройки
      ctx.textAlign = 'right'; // Выравнивание по правому краю
      ctx.textBaseline = 'middle';
      ctx.fillText(i.toString(), center - 10, y);
      ctx.restore(); // Восстанавливаем настройки
    }
  }

  drawPoints() {
    this.points.forEach(p => {//переьираем все точки и переводим мат координаты в пиксели
      const cx = this.width / 2 + p.x * this.scale; // X: центр + смещение вправо
      const cy = this.height / 2 - p.y * this.scale;// Y: центр - смещение (т.к. Y идет вниз)

      this.ctx.fillStyle = p.hit ? '#64b150' : '#d62c40'; //цвет точки при попадании или промахе
      this.ctx.beginPath();//рисуем сам кружок
      this.ctx.arc(cx, cy, 5, 0, Math.PI * 2);
      this.ctx.fill();
    });
  }

  onCanvasClick(event: MouseEvent) { //метод обработки клика
    const rect = this.canvasRef.nativeElement.getBoundingClientRect(); //получаем координаты канваса на экране браузера
    const x = (event.clientX - rect.left - this.width / 2) / this.scale;//тут считаем х, идея в
    //том что (event.clientX - rect.left) -мышь внутри канваса в пикселях (слева направо)
    //this.width / 2 - смещаем центр (чтоб 0 был в середине)
    //this.scale - делим на масштаб , для переовда из пикселей в единицы координат
    const y = (this.height / 2 - (event.clientY - rect.top)) / this.scale;//аналогично для у


    this.mapClick.emit({ x, y }); //отправляем координаты родителю
  }
}
