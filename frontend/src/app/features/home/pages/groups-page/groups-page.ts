import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { API_BASE_URL } from '@core/config/api.config';
import { AuthService } from '@core/auth/auth.service';

interface Auxiliary {
  id: number;
  codigo: string;
  nombre: string;
  activo: boolean;
}

interface AccountingGroup {
  id: number;
  codigo: number | null;
  nombre: string;
  vidaUtilAnios: number;
  observaciones: string | null;
  depreciar: boolean;
  actualizar: boolean;
  activo: boolean;
  auxiliares: Auxiliary[];
}

type AuxiliaryMode = 'new' | 'edit' | null;

@Component({
  selector: 'app-groups-page',
  imports: [FormsModule],
  template: `
    <section class="groups-window" [class.positioned]="windowX() !== null" [style.left.px]="windowX()" [style.top.px]="windowY()">
      <div class="caption" (pointerdown)="startDrag($event)" (pointermove)="dragWindow($event)" (pointerup)="endDrag($event)" (pointercancel)="endDrag($event)" title="Arrastra para mover esta ventana">GRUPOS CONTABLES</div>
      <div class="unit-heading">UNIDAD: {{ unitCode() }}　 {{ unitName() }}</div>
      <h1>GRUPO CONTABLE</h1>

      <main>
        <p class="catalog-count" aria-live="polite">Grupos disponibles: {{ groups().length }}</p>
        @if (error()) { <p class="message error" role="alert">{{ error() }}</p> }
        @if (notice()) { <p class="message success" role="status">{{ notice() }}</p> }

        <section class="group-fields" aria-label="Datos del grupo contable">
          <label class="group-number">Grupo <input [value]="selectedGroup()?.codigo ?? selectedGroup()?.id ?? ''" readonly aria-label="Código de grupo"></label>
          <label class="group-name">Nombre
            <select aria-label="Elegir grupo contable" [ngModel]="selectedId()" (ngModelChange)="selectGroup($event)" [disabled]="busy()">
              <option [ngValue]="null">Selecciona un grupo</option>
              @for (group of groups(); track group.id) {
                <option [ngValue]="group.id">{{ group.nombre }}</option>
              }
            </select>
          </label>
          <label class="group-life">Vida Útil <input [value]="selectedGroup()?.vidaUtilAnios || ''" readonly aria-label="Vida útil en años"></label>
          <label class="group-observations">Observaciones <textarea [value]="selectedGroup()?.observaciones ?? ''" readonly aria-label="Observaciones del grupo"></textarea></label>
          <span class="group-flags">Deprecia: {{ selectedGroup()?.depreciar ? 'Sí' : 'No' }}　 Actualiza: {{ selectedGroup()?.actualizar ? 'Sí' : 'No' }}</span>
        </section>

        <div class="table-wrap">
          <table>
            <thead><tr><th>CODIGO</th><th>NOMBRE AUXILIAR</th></tr></thead>
            <tbody>
              @for (aux of activeAuxiliaries(); track aux.id) {
                @if (mode() === 'edit' && editingId() === aux.id) {
                  <tr class="selected"><td>{{ aux.codigo }}</td><td><input class="cell-editor" [(ngModel)]="draftName" maxlength="150" aria-label="Nombre del auxiliar" (keydown.enter)="saveAuxiliary($event)"></td></tr>
                } @else {
                  <tr [class.selected]="selectedAuxId() === aux.id" (click)="selectAuxiliary(aux.id)" (dblclick)="beginEdit(aux)" tabindex="0" (keydown.enter)="selectAuxiliary(aux.id)"><td>{{ aux.codigo }}</td><td>{{ aux.nombre }}</td></tr>
                }
              }
              @if (mode() === 'new') {
                <tr class="selected"><td>{{ nextCode() }}</td><td><input class="cell-editor" [(ngModel)]="draftName" maxlength="150" aria-label="Nombre del nuevo auxiliar" placeholder="Escribe el nombre del auxiliar" (keydown.enter)="saveAuxiliary($event)"></td></tr>
              }
              @for (row of blankRows(); track row) { <tr class="blank-row"><td>&nbsp;</td><td></td></tr> }
            </tbody>
          </table>
        </div>

        <footer class="actions">
          <button type="button" (click)="beginNew()" [disabled]="!selectedGroup() || mode() !== null || busy()">Nuevo</button>
          <button type="button" (click)="beginEditSelected()" [disabled]="!selectedAuxiliary() || mode() !== null || busy()">Modificar</button>
          <button type="button" (click)="saveAuxiliary()" [disabled]="mode() === null || busy()">Guardar</button>
          <button type="button" (click)="deleteSelected()" [disabled]="!selectedAuxiliary() || mode() !== null || busy()">Eliminar</button>
          <button type="button" (click)="cancel()" [disabled]="mode() === null || busy()">Deshacer</button>
          <button type="button" class="exit" (click)="exit()">Salir</button>
        </footer>
      </main>
    </section>
  `,
  styles: [`
    :host{display:block;font:12px Arial,Helvetica,sans-serif;color:#003e77}
    .groups-window{position:fixed;z-index:6;left:calc(50% + 90px);top:50%;transform:translate(-50%,-50%);width:min(700px,calc(100vw - 210px));height:min(465px,calc(100vh - 110px));min-height:390px;display:flex;flex-direction:column;overflow:hidden;border:1px solid #174b73;background:#f3f3f3;box-shadow:0 12px 32px #0005}
    .groups-window.positioned{transform:none}
    .caption{flex:none;height:21px;padding:3px 3px;box-sizing:border-box;background:#e7eef5;color:#111;cursor:move;touch-action:none;user-select:none}
    .unit-heading{flex:none;height:27px;padding:6px 4px;box-sizing:border-box;color:#fff;background:linear-gradient(#6294be,#28608e);white-space:nowrap}
    h1{flex:none;height:28px;margin:0;background:linear-gradient(#286592,#003858);color:#fff;text-align:center;padding:5px;font-size:15px;line-height:18px}
    main{flex:1;min-height:0;display:flex;flex-direction:column;padding:0 12px 8px}
    .catalog-count{height:15px;margin:5px 3px 3px;color:#315a78;font-size:11px}
    .message{margin:0 0 4px;padding:4px 7px;border-left:3px solid;font-size:12px}.error{border-color:#b21f2d;background:#fdeaea;color:#8b101a}.success{border-color:#27864b;background:#e9f7ee;color:#1c6035}
    .group-fields{flex:none;display:grid;grid-template-columns:95px minmax(210px,1fr) 96px minmax(140px,1.05fr);grid-template-rows:30px 30px;gap:4px 10px;padding:4px 18px 2px;align-items:center}
    .group-fields label{display:flex;align-items:center;gap:6px;white-space:nowrap;font-weight:bold}
    .group-fields input,.group-fields select,.group-fields textarea{box-sizing:border-box;border:1px solid #a8b5bf;background:#fffde7;color:#111;font:12px Arial,Helvetica,sans-serif}
    .group-fields input{width:38px;height:23px;text-align:center}.group-name{grid-column:2/5}.group-name select{height:25px;flex:1;min-width:60px}.group-life{grid-column:1/2;grid-row:2}.group-life input{width:38px}.group-observations{grid-column:2/5;grid-row:2;align-self:stretch}.group-observations textarea{height:29px;flex:1;resize:none;padding:4px}.group-flags{grid-column:1/5;font-size:11px;color:#315a78;display:none}
    .table-wrap{flex:1;min-height:120px;margin:8px 10px 10px;border:1px solid #9caebb;overflow:auto;background:#fffde7}
    table{width:100%;border-collapse:collapse;background:#fffde7;color:#111}th,td{height:19px;border:1px solid #205482;padding:2px 5px;text-align:left}th{height:21px;background:#fff;text-align:center;font-size:12px}th:first-child{width:18%}.blank-row td{height:17px}.selected td{background:#d8ebff}.cell-editor{width:100%;height:19px;box-sizing:border-box;border:0;outline:1px solid #1283bd;background:#fffde7;font:12px Arial,Helvetica,sans-serif}
    .actions{flex:none;display:flex;justify-content:flex-end;align-items:center;gap:5px;padding:6px;border:1px solid #28608e;background:#fff}.actions button{min-width:74px;height:25px;border:1px solid #456c89;background:linear-gradient(#fff,#b7cfe2);color:#123d5f;font:12px Arial,Helvetica,sans-serif;cursor:pointer;text-decoration:underline}.actions button:disabled{background:linear-gradient(#ececec,#bcbcbc);border-color:#aaa;color:#777;cursor:default;opacity:1}.actions .exit{margin-left:24px;background:linear-gradient(#68a5b8,#004a60);color:#fff}
    @media(max-width:800px){.groups-window{left:50%;width:calc(100vw - 24px);height:min(465px,calc(100vh - 100px))}}
    @media(max-width:580px){.group-fields{grid-template-columns:66px minmax(120px,1fr);grid-template-rows:28px 28px 34px;padding:3px 3px;gap:4px}.group-name{grid-column:2;grid-row:1}.group-number{grid-column:1;grid-row:1}.group-life{grid-column:1;grid-row:2}.group-observations{grid-column:2;grid-row:2/4}.group-observations textarea{height:62px}.actions{justify-content:center;flex-wrap:wrap}.actions button{min-width:64px}.actions .exit{margin-left:3px}.table-wrap{margin:5px 0}}
  `],
})
export class GroupsPage {
  private readonly http = inject(HttpClient);
  private readonly api = inject(API_BASE_URL);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);

  readonly groups = signal<AccountingGroup[]>([]);
  readonly selectedId = signal<number | null>(null);
  readonly selectedAuxId = signal<number | null>(null);
  readonly mode = signal<AuxiliaryMode>(null);
  readonly editingId = signal<number | null>(null);
  readonly error = signal<string | null>(null);
  readonly notice = signal<string | null>(null);
  readonly busy = signal(false);
  readonly windowX = signal<number | null>(null);
  readonly windowY = signal<number | null>(null);
  draftName = '';
  private dragOffsetX = 0;
  private dragOffsetY = 0;

  constructor() { this.loadGroups(); }

  unitCode(): string { return this.auth.session()?.unidad?.codigo ?? 'SIS'; }
  unitName(): string { return this.auth.session()?.unidad?.nombre ?? 'INGENIERÍA DE SISTEMAS'; }
  selectedGroup(): AccountingGroup | null { return this.groups().find((group) => group.id === this.selectedId()) ?? null; }
  activeAuxiliaries(): Auxiliary[] { return (this.selectedGroup()?.auxiliares ?? []).filter((aux) => aux.activo !== false).sort((a, b) => this.compareCodes(a.codigo, b.codigo)); }
  selectedAuxiliary(): Auxiliary | null { return this.activeAuxiliaries().find((aux) => aux.id === this.selectedAuxId()) ?? null; }
  blankRows(): number[] { return Array.from({ length: Math.max(0, 8 - this.activeAuxiliaries().length - (this.mode() === 'new' ? 1 : 0)) }, (_, index) => index); }
  nextCode(): string {
    const numeric = this.activeAuxiliaries().map((aux) => Number(aux.codigo)).filter((code) => Number.isFinite(code));
    return String(Math.max(0, ...numeric) + 1);
  }

  selectGroup(id: number | null): void {
    this.selectedId.set(id);
    this.selectedAuxId.set(null);
    this.mode.set(null);
    this.editingId.set(null);
    this.draftName = '';
    this.error.set(null);
    this.notice.set(null);
  }

  selectAuxiliary(id: number): void { if (this.mode() === null) this.selectedAuxId.set(id); }
  beginNew(): void {
    if (!this.selectedGroup()) return;
    this.clearMessages();
    this.selectedAuxId.set(null);
    this.editingId.set(null);
    this.draftName = '';
    this.mode.set('new');
  }
  beginEdit(auxiliary: Auxiliary): void {
    this.clearMessages();
    this.selectedAuxId.set(auxiliary.id);
    this.editingId.set(auxiliary.id);
    this.draftName = auxiliary.nombre;
    this.mode.set('edit');
  }
  beginEditSelected(): void { const auxiliary = this.selectedAuxiliary(); if (auxiliary) this.beginEdit(auxiliary); }

  saveAuxiliary(event?: Event): void {
    event?.preventDefault();
    const group = this.selectedGroup();
    const name = this.draftName.trim();
    if (!group || !name) { this.error.set('Escribe el nombre del auxiliar antes de guardar.'); return; }
    if (this.activeAuxiliaries().some((aux) => aux.nombre.trim().toLocaleLowerCase() === name.toLocaleLowerCase() && aux.id !== this.editingId())) {
      this.error.set('El nombre del auxiliar ya fue registrado en este grupo.');
      return;
    }
    this.busy.set(true);
    const id = this.editingId();
    const request = id
      ? this.http.put(`${this.api}/auxiliares/${id}?grupoId=${group.id}`, { codigo: this.selectedAuxiliary()?.codigo ?? '', nombre: name, activo: true })
      : this.http.post(`${this.api}/auxiliares?grupoId=${group.id}`, { codigo: this.nextCode(), nombre: name, activo: true });
    request.subscribe({
      next: () => { this.busy.set(false); this.mode.set(null); this.editingId.set(null); this.draftName = ''; this.notice.set(id ? 'Auxiliar actualizado.' : 'Auxiliar registrado.'); this.loadGroups(group.id); },
      error: (failure: HttpErrorResponse) => { this.busy.set(false); this.showError(failure); },
    });
  }

  deleteSelected(): void {
    const auxiliary = this.selectedAuxiliary();
    if (!auxiliary) return;
    this.clearMessages();
    if (!window.confirm(`¿Eliminar el auxiliar "${auxiliary.nombre}"?`)) return;
    this.busy.set(true);
    this.http.delete(`${this.api}/auxiliares/${auxiliary.id}`).subscribe({
      next: () => { const groupId = this.selectedId()!; this.busy.set(false); this.selectedAuxId.set(null); this.notice.set('Auxiliar eliminado.'); this.loadGroups(groupId); },
      error: (failure: HttpErrorResponse) => { this.busy.set(false); this.showError(failure); },
    });
  }

  cancel(): void { this.mode.set(null); this.editingId.set(null); this.draftName = ''; this.clearMessages(); }
  exit(): void { this.router.navigateByUrl('/home/inicio'); }

  startDrag(event: PointerEvent): void {
    const caption = event.currentTarget as HTMLElement;
    const panel = caption.closest('.groups-window') as HTMLElement | null;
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
    const panel = caption.closest('.groups-window') as HTMLElement | null;
    if (!panel) return;
    const rect = panel.getBoundingClientRect();
    this.windowX.set(Math.max(0, Math.min(window.innerWidth - rect.width, event.clientX - this.dragOffsetX)));
    this.windowY.set(Math.max(0, Math.min(window.innerHeight - rect.height, event.clientY - this.dragOffsetY)));
  }
  endDrag(event: PointerEvent): void {
    const caption = event.currentTarget as HTMLElement;
    if (caption.hasPointerCapture(event.pointerId)) caption.releasePointerCapture(event.pointerId);
  }

  private loadGroups(selectedId = this.selectedId()): void {
    this.busy.set(true);
    this.http.get<AccountingGroup[]>(`${this.api}/grupos-contables`).subscribe({
      next: (groups) => {
        const available = (groups ?? []).filter((group) => group.activo !== false).sort((a, b) => (a.codigo ?? a.id) - (b.codigo ?? b.id));
        this.groups.set(available);
        const keep = available.some((group) => group.id === selectedId) ? selectedId : available[0]?.id ?? null;
        this.selectedId.set(keep);
        this.busy.set(false);
      },
      error: (failure: HttpErrorResponse) => { this.busy.set(false); this.showError(failure); },
    });
  }
  private showError(failure: HttpErrorResponse): void {
    const message = failure.error?.detail ?? failure.error?.message ?? failure.error?.error ?? 'No se pudo completar la operación. Revisa la conexión con el API.';
    this.error.set(typeof message === 'string' ? message : 'No se pudo completar la operación.');
  }
  private clearMessages(): void { this.error.set(null); this.notice.set(null); }
  private compareCodes(a: string, b: string): number {
    const first = Number(a); const second = Number(b);
    return Number.isFinite(first) && Number.isFinite(second) ? first - second : a.localeCompare(b, 'es');
  }
}
