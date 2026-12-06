import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-administrators-page',
  template: `
    <section class="resources-window" [class.positioned]="windowX() !== null" [style.left.px]="windowX()" [style.top.px]="windowY()">
      <div class="caption" (pointerdown)="startDrag($event)" (pointermove)="dragWindow($event)" (pointerup)="endDrag($event)" (pointercancel)="endDrag($event)" title="Arrastra para mover esta ventana">ADMINISTRACION DE RECURSOS</div>
      <h1>ADMINISTRACION DE RECURSOS</h1>
      <div class="resources-content">
        <section class="resources-actions">
          <h2>CIERRE DE GESTION</h2>
          <div class="close-actions">
            <button type="button">Cerrar Gestion</button>
            <button type="button">Cambiar Gestion</button>
          </div>
          <div class="tools">
            <button type="button">Importar/Exportar</button>
            <button type="button">Indices UFV</button>
            <button type="button">Seguridad</button>
            <button type="button">Re-indexar</button>
            <button type="button">Migrador</button>
          </div>
        </section>
        <section class="resources-info" aria-label="Información de gestión">
          <input class="current-year" [value]="currentYear" readonly aria-label="Gestión actual">
          <textarea aria-label="Detalle de gestión"></textarea>
          <div class="hero" role="img" aria-label="Computadora portátil sobre un fondo azul"></div>
        </section>
      </div>
      <button class="exit" type="button" (click)="exit()">Salir</button>
    </section>
  `,
  styles: [`
    :host{display:block;font:12px Arial,Helvetica,sans-serif;color:#064477}
    .resources-window{position:fixed;z-index:6;left:calc(50% + 90px);top:50%;transform:translate(-50%,-50%);width:min(500px,calc(100vw - 210px));height:min(398px,calc(100vh - 110px));min-height:360px;display:flex;flex-direction:column;overflow:hidden;border:1px solid #174b73;background:#f4f4f4;box-shadow:0 12px 32px #0006}
    .resources-window.positioned{transform:none}
    .caption{flex:none;height:22px;padding:3px 2px;box-sizing:border-box;background:#b6cce4;color:#000;cursor:move;touch-action:none;user-select:none}
    h1{flex:none;height:43px;margin:0;background:linear-gradient(#5593bf,#06436f);color:#fff;text-align:center;padding:12px 5px 5px;box-sizing:border-box;font-size:15px;line-height:20px}
    .resources-content{flex:1;min-height:0;display:grid;grid-template-columns:160px minmax(200px,1fr);gap:55px;padding:6px 8px 36px}
    .resources-actions h2{text-align:center;font-size:12px;font-weight:normal;margin:0 0 4px;height:16px}
    .close-actions,.tools{border:1px solid #07539c;border-radius:6px;padding:6px 8px;margin:0 0 31px;display:flex;flex-direction:column;gap:5px}
    .tools{margin-top:0;gap:0;padding:0 8px}
    button{height:23px;border:1px solid #6593b7;background:linear-gradient(#fff,#b2d2e8);color:#153d5b;text-decoration:underline;cursor:pointer;font:12px Arial,Helvetica,sans-serif}
    .tools button{margin:2px 0}
    .resources-info{width:min(100%,185px);justify-self:center;display:flex;flex-direction:column;align-items:center;gap:8px}
    .current-year{width:185px;height:24px;box-sizing:border-box;text-align:center;background:#dcecff;border:1px solid #9ab0c4;font-weight:bold;color:#064477}
    textarea{width:185px;height:45px;box-sizing:border-box;resize:none;background:#dcecff;border:1px solid #9ab0c4}
    .hero{width:183px;height:144px;box-sizing:border-box;margin-top:12px;border:1px solid #c5c5c5;background:url('/assets/images/laptop-globe.svg') center/cover no-repeat}
    .exit{position:absolute;right:8px;bottom:5px;width:54px;height:25px}
    @media(max-width:800px){.resources-window{left:50%;width:calc(100vw - 24px);height:min(398px,calc(100vh - 90px));}}
    @media(max-width:520px){.resources-content{grid-template-columns:140px minmax(185px,1fr);gap:8px;padding-left:4px;padding-right:4px}.resources-info{width:100%}.resources-info .hero{max-width:100%}}
  `],
})
export class AdministratorsPage {
  private readonly router = inject(Router);
  readonly currentYear = new Date().getFullYear();
  readonly windowX = signal<number | null>(null);
  readonly windowY = signal<number | null>(null);
  private dragOffsetX = 0;
  private dragOffsetY = 0;

  startDrag(event: PointerEvent): void {
    const caption = event.currentTarget as HTMLElement;
    const panel = caption.closest('.resources-window') as HTMLElement | null;
    if (!panel) return;
    const rect = panel.getBoundingClientRect();
    this.dragOffsetX = event.clientX - rect.left;
    this.dragOffsetY = event.clientY - rect.top;
    this.windowX.set(rect.left);
    this.windowY.set(rect.top);
    caption.setPointerCapture(event.pointerId);
  }

  dragWindow(event: PointerEvent): void {
    const caption = event.currentTarget as HTMLElement;
    if (!caption.hasPointerCapture(event.pointerId)) return;
    const panel = caption.closest('.resources-window') as HTMLElement | null;
    if (!panel) return;
    const rect = panel.getBoundingClientRect();
    this.windowX.set(Math.max(0, Math.min(window.innerWidth - rect.width, event.clientX - this.dragOffsetX)));
    this.windowY.set(Math.max(0, Math.min(window.innerHeight - rect.height, event.clientY - this.dragOffsetY)));
  }

  endDrag(event: PointerEvent): void {
    const caption = event.currentTarget as HTMLElement;
    if (caption.hasPointerCapture(event.pointerId)) caption.releasePointerCapture(event.pointerId);
  }

  exit(): void {
    this.router.navigateByUrl('/home/inicio');
  }
}
