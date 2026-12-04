import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { API_BASE_URL } from '@core/config/api.config';

interface Unit { id:number; codigo:string; descripcion:string; ciudad:string; activa:boolean }
type UnitDraft = { codigo:string; descripcion:string; ciudad:string; activa:boolean };

@Component({
  selector: 'app-unit-admin-page',
  imports: [FormsModule],
  template: `
    <section class="unit-page">
      <div class="caption">UNIDAD ADMINISTRATIVA</div>
      <h1>ADMINISTRACIÓN UNIDAD ADMINISTRATIVA</h1>
      <p class="hint">Los datos se cargan desde la base del sistema. Selecciona una unidad para editarla o pulsa Nuevo para registrar otra.</p>
      @if (error()) { <p class="error" role="alert">{{error()}}</p> }
      @if (notice()) { <p class="notice" role="status">{{notice()}}</p> }
      <div class="table-wrap"><table>
        <thead><tr><th>UNIDAD</th><th>DESCRIPCIÓN</th><th>CIUDAD</th><th>ESTADO</th></tr></thead>
        <tbody>
          @for (unit of units(); track unit.id) {
            <tr [class.selected]="selectedId()===unit.id" (click)="select(unit.id)">
              <td>{{unit.codigo}}</td><td>{{unit.descripcion}}</td><td>{{unit.ciudad}}</td><td>{{unit.activa?'ACTIVA':'INACTIVA'}}</td>
            </tr>
          }
          @if (!units().length && !loading()) { <tr><td colspan="4">No hay unidades registradas.</td></tr> }
          @for (i of blankRows(); track i) { <tr class="blank"><td>&nbsp;</td><td></td><td></td><td></td></tr> }
        </tbody>
      </table></div>
      @if (formMode()) {
        <form class="unit-form" (ngSubmit)="save()">
          <label>Unidad<input name="codigo" [(ngModel)]="draft.codigo" maxlength="20" required></label>
          <label>Descripción<input name="descripcion" [(ngModel)]="draft.descripcion" maxlength="180" required></label>
          <label>Ciudad<input name="ciudad" [(ngModel)]="draft.ciudad" maxlength="100" required></label>
          <label class="check">Activa<input type="checkbox" name="activa" [(ngModel)]="draft.activa"></label>
        </form>
      }
      <footer class="actions">
        <button (click)="newUnit()" [disabled]="!!formMode()">Nuevo</button>
        <button (click)="editUnit()" [disabled]="!!formMode()||!selectedId()">Editar</button>
        <button (click)="deleteUnit()" [disabled]="!!formMode()||!selectedId()">Eliminar</button>
        <button (click)="selectUnit()" [disabled]="!!formMode()||!selectedId()">Seleccionar</button>
        <button (click)="save()" [disabled]="!formMode()">Guardar</button>
        <button (click)="cancel()" [disabled]="!formMode()">Deshacer</button>
        <button (click)="exit()">Salir</button>
      </footer>
    </section>`,
  styles: [`
    :host{display:block;min-height:100%;font:13px Arial,sans-serif;color:#111}
    .unit-page{min-height:100%;box-sizing:border-box;background:#f4f4f4;border:1px solid #174b73;padding-bottom:12px}
    .caption{padding:3px 5px;background:#b6cce4;color:#123b5e}
    h1{margin:0;height:30px;padding:7px 5px;background:linear-gradient(#5593bf,#06436f);color:#fff;text-align:center;font-size:15px}
    .hint,.notice,.error{margin:8px;padding:8px;border-left:4px solid #276a98;background:#e5f2fa}
    .notice{border-color:#43845e;color:#235538}.error{border-color:#bd2929;background:#ffe8e8;color:#8d1111}
    .table-wrap{margin:12px 4.5% 15px;max-height:45vh;overflow:auto;border:1px solid #aab5bd;background:#fff}
    table{width:100%;border-collapse:collapse;table-layout:fixed;font-size:12px}
    th,td{height:20px;border:1px solid #235589;padding:3px 5px;text-align:left}
    th{background:#fff;text-align:center}th:first-child{width:15%}th:nth-child(2){width:42%}th:nth-child(3){width:25%}th:last-child{width:18%}
    tbody tr{cursor:pointer}.selected td{background:#c9e6ff}.blank td{height:18px;background:#fffde7}
    .unit-form{display:flex;gap:9px;align-items:end;flex-wrap:wrap;margin:8px 4.5%;padding:12px;background:#eef5fa;border:1px solid #4b7da0}
    .unit-form label{display:flex;flex-direction:column;gap:4px}.unit-form input:not([type=checkbox]){height:27px;min-width:140px;padding:4px;border:1px solid #8da9be;background:white}
    .unit-form .check{flex-direction:row;align-items:center}
    .actions{display:flex;justify-content:center;gap:7px;flex-wrap:wrap;margin:0 auto;padding:10px;border:1px solid #07539c;background:#fff;width:min(600px,95%)}
    button{min-width:72px;height:26px;border:1px solid #536f8c;background:linear-gradient(#e9f3fb,#b9d0e5);color:#123b5e;cursor:pointer}
    button:disabled{background:linear-gradient(#ececec,#bcbcbc);border-color:#aaa;color:#777;cursor:default}
    @media(max-width:680px){.table-wrap{margin:10px}.unit-form{margin:8px 10px}.unit-form label{flex:1 1 100%}}
  `]
})
export class UnitAdminPage {
  private readonly http=inject(HttpClient);
  private readonly api=inject(API_BASE_URL);
  private readonly router=inject(Router);
  readonly units=signal<Unit[]>([]);
  readonly selectedId=signal<number|null>(null);
  readonly formMode=signal<'new'|'edit'|null>(null);
  readonly error=signal<string|null>(null);
  readonly notice=signal<string|null>(null);
  readonly loading=signal(true);
  draft:UnitDraft={codigo:'',descripcion:'',ciudad:'',activa:true};

  constructor(){this.load()}
  private load(){this.loading.set(true);this.http.get<Unit[]>(`${this.api}/unidades`).subscribe({next:rows=>{this.units.set(rows);this.loading.set(false)},error:e=>{this.fail(e);this.loading.set(false)}})}
  selected(){return this.units().find(u=>u.id===this.selectedId())??null}
  blankRows(){return Array.from({length:Math.max(0,8-this.units().length)},(_,i)=>i)}
  select(id:number){this.selectedId.set(id);this.error.set(null);this.notice.set(null)}
  newUnit(){this.error.set(null);this.notice.set(null);this.selectedId.set(null);this.draft={codigo:'',descripcion:'',ciudad:'',activa:true};this.formMode.set('new')}
  editUnit(){const unit=this.selected();if(!unit)return;this.error.set(null);this.notice.set(null);this.draft={codigo:unit.codigo,descripcion:unit.descripcion,ciudad:unit.ciudad,activa:unit.activa};this.formMode.set('edit')}
  save(){const mode=this.formMode();if(!mode)return;const body={...this.draft,codigo:this.draft.codigo.trim().toUpperCase(),descripcion:this.draft.descripcion.trim(),ciudad:this.draft.ciudad.trim()};if(!body.codigo||!body.descripcion||!body.ciudad){this.error.set('Completa Unidad, Descripción y Ciudad.');return}const req=mode==='new'?this.http.post<Unit>(`${this.api}/unidades`,body):this.http.put<Unit>(`${this.api}/unidades/${this.selectedId()}`,body);req.subscribe({next:unit=>{this.formMode.set(null);this.selectedId.set(unit.id);this.notice.set('Unidad guardada correctamente.');this.load()},error:e=>this.fail(e)})}
  deleteUnit(){const unit=this.selected();if(!unit)return;this.http.delete(`${this.api}/unidades/${unit.id}`).subscribe({next:()=>{this.selectedId.set(null);this.notice.set('Unidad eliminada.');this.load()},error:e=>this.fail(e)})}
  selectUnit(){const unit=this.selected();if(unit)this.notice.set(`Unidad seleccionada: ${unit.codigo} — ${unit.descripcion}`)}
  cancel(){this.formMode.set(null);this.error.set(null);this.draft={codigo:'',descripcion:'',ciudad:'',activa:true}}
  exit(){this.router.navigateByUrl('/home/inicio')}
  private fail(e:HttpErrorResponse){this.error.set(e.error?.detail??e.error?.message??'No se pudo completar la operación. Revisa la conexión y los datos ingresados.')}
}
