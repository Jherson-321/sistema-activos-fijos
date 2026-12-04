import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { API_BASE_URL } from '@core/config/api.config';
import { Router } from '@angular/router';

interface Office { id:number; ENTIDAD:string; UNIDAD:string; CODOFIC:number; NOMOFIC:string; OBSERV:string|null; API_ESTADO:number }
interface Unit { id:number; codigo:string; descripcion:string; activa:boolean }
interface Responsible { id:number; nombre:string; cargo:string; ci:string; expedido:string; oficina:{id:number}; activo:boolean }
const DEPARTMENTS = ['BEN','CHQ','CBB','LPZ','ORU','PAN','PTS','SCZ','TJA'];

@Component({
  selector: 'app-home-page',
  imports: [FormsModule],
  template: `
    <section class="office-page">
      <div class="titlebar">OFICINA</div>
      <div class="unit-heading">UNIDAD: {{unitCode()}}<br>{{unitName()}}<strong>OFICINA</strong></div>
      <p class="notice">Pulsa Nuevo para registrar una oficina o selecciona una para modificarla. Guarda la oficina antes de agregar responsables.</p>
      @if (error()) { <p class="error" role="alert">{{error()}}</p> }
      <div class="office-form">
        <label>Oficina</label><input class="code" [value]="selectedOffice()?.CODOFIC ?? nextCode()" readonly>
        @if (editing() || creating()) { <input class="name" aria-label="Nombre de oficina" [(ngModel)]="name" maxlength="65" placeholder="Nombre de oficina"> }
        @else { <select class="name" aria-label="Seleccionar oficina" [ngModel]="selectedId()" (ngModelChange)="selectOffice($event)"><option [ngValue]="null">Selecciona una oficina</option>@for(o of offices();track o.id){<option [ngValue]="o.id">{{o.NOMOFIC}}</option>}</select> }
        <span class="status">{{selectedOffice()?.API_ESTADO === 1 ? 'ACTIVO' : 'INACTIVO'}}</span>
        <label>Observación</label><textarea [(ngModel)]="observation" [readonly]="!creating()&&!editing()" aria-label="Observación"></textarea>
        <div class="side-actions"><button (click)="newOffice()" [disabled]="creating()||editing()">Nuevo</button><button (click)="editOffice()" [disabled]="creating()||editing()||!selectedId()">Modificar</button><button (click)="toggleOffice(true)" [disabled]="creating()||editing()||!selectedOffice()||selectedOffice()?.API_ESTADO===1">Activar</button><button (click)="toggleOffice(false)" [disabled]="creating()||editing()||!selectedOffice()||selectedOffice()?.API_ESTADO!==1">Inactivar</button></div>
      </div>
      <div class="table-wrap"><table><thead><tr><th>Cod.</th><th>Responsable</th><th>Cargo</th><th>CI</th><th>Expedido</th><th>Estado</th></tr></thead><tbody>
        @for(r of officeResponsibles();track r.id){<tr><td>{{r.id}}</td><td>{{r.nombre}}</td><td>{{r.cargo}}</td><td>{{r.ci}}</td><td>{{r.expedido}}</td><td>{{r.activo?'ACTIVO':'INACTIVO'}}</td></tr>}
        @for(i of emptyRows();track i){<tr class="empty"><td>&nbsp;</td><td></td><td></td><td></td><td></td><td></td></tr>}
      </tbody></table></div>
      @if (responsibleMode()) { <div class="responsible-form"><h3>Responsable</h3><input [(ngModel)]="person.nombre" placeholder="Responsable"><input [(ngModel)]="person.cargo" placeholder="Cargo"><input [(ngModel)]="person.ci" placeholder="CI"><select [(ngModel)]="person.expedido"><option value="">Expedido</option>@for(d of departments;track d){<option [value]="d">{{d}}</option>}</select><button (click)="saveResponsible()">Guardar responsable</button></div> }
      @if (duplicateDialog()) { <div class="dialog-backdrop" (click)="closeDuplicateDialog()" (keydown.escape)="closeDuplicateDialog()"><section class="vsiaf-dialog" role="alertdialog" aria-modal="true" aria-labelledby="duplicate-title" (click)="$event.stopPropagation()"><header id="duplicate-title">VSIAF<button type="button" aria-label="Cerrar" (click)="closeDuplicateDialog()">×</button></header><div class="dialog-content"><span class="dialog-icon" aria-hidden="true">×</span><p>El nombre de la oficina ya fue registrado.</p></div><footer><button type="button" (click)="closeDuplicateDialog()">Aceptar</button></footer></section></div> }
      <footer class="actions"><button (click)="toggleOffice(true)" [disabled]="creating()||editing()||!selectedOffice()||selectedOffice()?.API_ESTADO===1">Activar</button><button (click)="toggleOffice(false)" [disabled]="creating()||editing()||!selectedOffice()||selectedOffice()?.API_ESTADO!==1">Inactivar</button><button (click)="newResponsible()" [disabled]="creating()||editing()||!selectedId()">Nuevo</button><button (click)="editOffice()" [disabled]="creating()||editing()||!selectedId()">Modificar</button><button [disabled]="!creating()&&!editing()" (click)="saveOffice()">Guardar</button><button (click)="cancel()">Deshacer</button><button (click)="exit()">Salir</button></footer>
    </section>`,
  styles: [`:host{display:block;font:13px Arial;color:#000}.office-page{min-height:100%;background:#f3f3f3;padding-bottom:12px}.titlebar{padding:3px 4px;background:#b6cce4}.unit-heading{height:48px;padding:4px;color:white;background:linear-gradient(#4687b7,#064169);position:relative}.unit-heading strong{position:absolute;bottom:4px;left:0;right:0;text-align:center;font-size:15px}.notice,.error{margin:8px;padding:8px;border-left:4px solid #276a98;background:#e5f2fa}.error{border-color:#bd2929;color:#8d1111}.office-form{display:grid;grid-template-columns:95px 54px minmax(120px,1fr) 90px 88px;gap:5px;align-items:start;padding:8px 24px}.office-form label{font-weight:bold;padding:6px 4px}.office-form input,.office-form select,.office-form textarea{box-sizing:border-box;border:1px solid #aeb8c1;background:#fffde7;min-height:25px;padding:3px}.office-form .code{width:52px}.office-form .name{grid-column:3/4}.office-form .status{border:1px solid #aeb8c1;background:#fffde7;padding:4px;white-space:nowrap}.office-form textarea{grid-column:2/5;grid-row:2;height:46px;resize:vertical}.side-actions{grid-column:5;grid-row:1/3;display:grid;gap:4px}.side-actions button,.actions button,.responsible-form button{min-height:25px;border:1px solid #536f8c;background:linear-gradient(#e9f3fb,#b9d0e5);color:#123b5e;cursor:pointer}.side-actions button:disabled,.actions button:disabled{background:linear-gradient(#ececec,#bcbcbc);border-color:#aaa;color:#777;cursor:default;opacity:1}.table-wrap{margin:8px 24px;border:1px solid #aaa;max-height:44vh;overflow:auto}table{width:100%;border-collapse:collapse;background:#fffde7}th{background:#fff;font-size:13px}th,td{border:1px solid #235589;padding:3px;text-align:left;height:18px}th{text-align:center}.empty td{height:17px}.actions{display:flex;justify-content:flex-end;gap:5px;margin:12px 24px;padding:8px;border:1px solid #295c88;background:#fff}.actions button{min-width:50px}.responsible-form{margin:8px 24px;padding:8px;background:#e7f1f8}.responsible-form input,.responsible-form select{margin:4px;padding:5px}.dialog-backdrop{position:fixed;inset:0;background:#0006;display:grid;place-items:center;z-index:1000}.vsiaf-dialog{width:min(300px,calc(100vw - 32px));background:#fff;border:1px solid #c8c1b2;border-radius:9px;box-shadow:0 14px 34px #0006;overflow:hidden;font:12px Arial,sans-serif}.vsiaf-dialog header{height:30px;padding:0 10px;display:flex;align-items:center;justify-content:space-between;background:#f7f2e8;color:#111}.vsiaf-dialog header button{border:0;background:transparent;font-size:20px;line-height:20px;cursor:pointer}.dialog-content{min-height:76px;display:flex;align-items:center;gap:12px;padding:8px 18px;color:#111}.dialog-content p{margin:0}.dialog-icon{width:32px;height:32px;flex:0 0 32px;border-radius:50%;background:#ec4b19;color:white;display:grid;place-items:center;font:bold 25px Arial}.vsiaf-dialog>footer{height:42px;padding:0 14px;display:flex;justify-content:flex-end;align-items:center;background:#fafafa}.vsiaf-dialog>footer button{border:1px solid #0078d4;border-radius:4px;background:#fff;padding:5px 16px;color:#005a9e;cursor:pointer}@media(max-width:680px){.office-form{grid-template-columns:80px 54px 1fr}.office-form .name{grid-column:3}.office-form textarea{grid-column:2/4}.side-actions{grid-column:1/4;grid-row:auto;display:flex;flex-wrap:wrap}.table-wrap{margin:8px 10px}.actions{margin:10px;flex-wrap:wrap}}`],
})
export class HomePage {
  private http=inject(HttpClient); private api=inject(API_BASE_URL); private router=inject(Router);
  readonly offices=signal<Office[]>([]); readonly units=signal<Unit[]>([]); readonly allResponsibles=signal<Responsible[]>([]);
  readonly selectedId=signal<number|null>(null); readonly creating=signal(false); readonly editing=signal(false); readonly responsibleMode=signal(false); readonly error=signal<string|null>(null); readonly duplicateDialog=signal(false);
  readonly departments=DEPARTMENTS; name=''; observation=''; person={nombre:'',cargo:'',ci:'',expedido:''};
  constructor(){this.load();}
  private load(){this.http.get<Office[]>(`${this.api}/oficinas`).subscribe({next:v=>this.offices.set(v),error:e=>this.fail(e)});this.http.get<Unit[]>(`${this.api}/unidades`).subscribe({next:v=>this.units.set(v),error:e=>this.fail(e)});this.http.get<Responsible[]>(`${this.api}/responsables`).subscribe({next:v=>this.allResponsibles.set(v),error:e=>this.fail(e)});}
  selectedOffice(){return this.offices().find(o=>o.id===this.selectedId())??null}
  unitCode(){return this.selectedOffice()?.UNIDAD??this.units()[0]?.codigo??'SIS'} unitName(){return this.units().find(u=>u.codigo===this.unitCode())?.descripcion??'CARRERA DE INGENIERÍA DE SISTEMAS'}
  nextCode(){return Math.max(0,...this.offices().filter(o=>o.UNIDAD===this.unitCode()).map(o=>o.CODOFIC))+1}
  officeResponsibles(){return this.allResponsibles().filter(r=>r.oficina?.id===this.selectedId())} emptyRows(){return Array.from({length:Math.max(0,10-this.officeResponsibles().length)},(_,i)=>i)}
  selectOffice(id:number|null){this.selectedId.set(id);const o=this.offices().find(x=>x.id===id);if(o){this.name=o.NOMOFIC;this.observation=o.OBSERV??'';this.creating.set(false);this.editing.set(false)}}
  newOffice(){this.error.set(null);this.creating.set(true);this.editing.set(false);this.selectedId.set(null);this.name='';this.observation='';this.responsibleMode.set(false)}
  editOffice(){const office=this.selectedOffice();if(!office)return;this.editing.set(true);this.name=office.NOMOFIC;this.observation=office.OBSERV??''}
  saveOffice(){this.error.set(null);const duplicate=this.offices().some(o=>o.UNIDAD===this.unitCode()&&o.NOMOFIC.trim().toLocaleLowerCase()===this.name.trim().toLocaleLowerCase()&&o.id!==this.selectedId());if(duplicate){this.duplicateDialog.set(true);return}const body={ENTIDAD:this.selectedOffice()?.ENTIDAD??'143',UNIDAD:this.unitCode(),NOMOFIC:this.name.trim(),OBSERV:this.observation.trim()};const req=this.creating()?this.http.post<Office>(`${this.api}/oficinas`,body):this.http.put<Office>(`${this.api}/oficinas/${this.selectedId()}`,body);req.subscribe({next:o=>{this.load();this.selectedId.set(o.id);this.creating.set(false);this.editing.set(false)},error:e=>this.fail(e)})}
  toggleOffice(active:boolean){const id=this.selectedId();if(!id)return;this.http.patch(`${this.api}/oficinas/${id}/${active?'activar':'inactivar'}`,{}).subscribe({next:()=>this.load(),error:e=>this.fail(e)})}
  newResponsible(){if(!this.selectedId())return;this.person={nombre:'',cargo:'',ci:'',expedido:''};this.responsibleMode.set(true)}
  saveResponsible(){const body={...this.person,oficina:{id:this.selectedId()},activo:false};this.http.post(`${this.api}/responsables`,body).subscribe({next:()=>{this.responsibleMode.set(false);this.load()},error:e=>this.fail(e)})}
  cancel(){this.creating.set(false);this.editing.set(false);this.responsibleMode.set(false);this.error.set(null);this.selectOffice(this.selectedId())}
  closeDuplicateDialog(){this.duplicateDialog.set(false)}
  exit(){this.responsibleMode.set(false);this.creating.set(false);this.editing.set(false);this.router.navigateByUrl('/home/inicio')}
  private fail(e:HttpErrorResponse){const message=e.error?.detail??e.error?.message??'No se pudo completar la operación. Revisa la conexión con el API y los datos ingresados.';if(e.status===409&&message==='El nombre de la oficina ya fue registrado.'){this.duplicateDialog.set(true);return}this.error.set(message)}
}

