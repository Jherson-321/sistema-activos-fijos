import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '@core/auth/auth.service';
import { API_BASE_URL } from '@core/config/api.config';

interface Auxiliary { id: number; codigo: string; nombre: string; activo: boolean; }
interface Group { id: number; codigo: number | null; nombre: string; vidaUtilAnios: number; depreciar: boolean; actualizar: boolean; activo: boolean; auxiliares: Auxiliary[]; }
// OficinaController serializes the original DBF field names.
interface Office { id: number; ENTIDAD: string; UNIDAD: string; CODOFIC: number; NOMOFIC: string; OBSERV: string | null; API_ESTADO: 1 | 3; }
interface Responsible { id: number; nombre: string; cargo: string; activo: boolean; oficina?: { id: number; nombre: string }; }
interface Financier { id: number; codigo: string; nombre: string; activo: boolean; }
type AssetStatus = 'ELABORADO' | 'APROBADO' | 'DE_BAJA';
interface Asset {
  id: number | null; codigo: string; codigoAdicional: string; fechaIncorporacion: string; indiceUfv: number | null;
  descripcion: string; auxiliarId: number | null; grupoId: number | null; auxiliarCodigo: string | null; auxiliarNombre: string | null; grupoNombre: string | null;
  vidaUtilAnios: number | null; depreciar: boolean; actualizar: boolean; oficinaId: number | null; oficinaNombre: string | null;
  responsableId: number | null; responsableNombre: string | null; cargo: string | null; idBien: string; organismoFinanciadorId: number | null; numeroConvenio: string;
  costoInicial: number | null; depreciacionAcumuladaInicial: number | null; factorActual: number | null; valorActual: number | null;
  vidaUtilDias: number | null; porcentajeDepreciacion: number | null; depreciacionGestion: number | null; depreciacionAcumulada: number | null;
  valorNeto: number | null; fechaCalculo: string; ufvCalculado: number | null; observaciones: string; estadoFisico: string; estado: AssetStatus;
}
type FormMode = 'view' | 'new' | 'edit';

@Component({
  selector: 'app-asset-fixed-page',
  imports: [FormsModule],
  template: `
    <section class="asset-window" [class.positioned]="windowX() !== null" [style.left.px]="windowX()" [style.top.px]="windowY()">
      <div class="caption" (pointerdown)="startDrag($event)" (pointermove)="dragWindow($event)" (pointerup)="endDrag($event)" (pointercancel)="endDrag($event)">ADMINISTRACION DE ACTIVOS FIJOS</div>
      <div class="unit-heading"><span>UNIDAD: {{ unitCode() }}　 {{ unitName() }}</span><strong>ACTIVOS FIJOS</strong></div>
      <main>
        @if (error()) { <div class="message error" role="alert">{{ error() }}</div> }
        @if (notice()) { <div class="success-toast" role="status">{{ notice() }}</div> }
        @if (loading()) { <div class="loading">Cargando datos de Activos Fijos…</div> }
        <div class="work-area">
          <div class="details">
            <fieldset class="record">
              <label class="field code"><span>CODIGO:</span><input [(ngModel)]="form.codigo" [readonly]="mode() === 'view'" maxlength="40"></label>
              <label class="field date"><span>INCORPORACION:</span><input type="number" min="1" max="31" [(ngModel)]="incDay" [readonly]="mode() === 'view'" (ngModelChange)="updateIncorporationDate()"><input type="number" min="1" max="12" [(ngModel)]="incMonth" [readonly]="mode() === 'view'" (ngModelChange)="updateIncorporationDate()"><input type="number" min="2001" max="2100" [(ngModel)]="incYear" [readonly]="mode() === 'view'" (ngModelChange)="updateIncorporationDate()"></label>
              <label class="field ufv"><span>INDICE UFV:</span><input type="text" [value]="formatUfv(form.indiceUfv)" readonly aria-label="Índice UFV oficial"></label>
              <label class="field code-ad"><span>CODIGO ADI:</span><input [(ngModel)]="form.codigoAdicional" [readonly]="mode() === 'view'" maxlength="60"></label>
            </fieldset>
            <fieldset class="description-row"><label class="field"><span>DESCRIPCION:</span><input [(ngModel)]="form.descripcion" [readonly]="mode() === 'view'" maxlength="300"></label></fieldset>
            <fieldset class="catalog-fields">
              <div class="catalog-left">
                <label class="field"><span>GRUPO:</span><select [(ngModel)]="form.grupoId" [disabled]="mode() === 'view'" (ngModelChange)="changeGroup($event)"><option [ngValue]="null"></option>@for (group of groups(); track group.id) { <option [ngValue]="group.id">{{ group.nombre }}</option> }</select></label>
                <label class="field"><span>AUXILIAR:</span><select [(ngModel)]="form.auxiliarId" [disabled]="mode() === 'view' || !form.grupoId" (ngModelChange)="changeAuxiliary($event)"><option [ngValue]="null"></option>@for (aux of auxiliaries(); track aux.id) { <option [ngValue]="aux.id">{{ aux.nombre }}</option> }</select></label>
                <label class="field"><span>OFICINA:</span><select [(ngModel)]="form.oficinaId" [disabled]="mode() === 'view'" (ngModelChange)="changeOffice($event)"><option [ngValue]="null"></option>@for (office of offices(); track office.id) { @if (office.API_ESTADO === 1 || (mode() === 'edit' && office.id === form.oficinaId)) { <option [ngValue]="office.id" [disabled]="office.API_ESTADO !== 1">{{ office.NOMOFIC }}</option> } }</select></label>
                <label class="field"><span>RESPONSABLE:</span><select [(ngModel)]="form.responsableId" [disabled]="mode() === 'view' || !form.oficinaId" (ngModelChange)="changeResponsible($event)"><option [ngValue]="null"></option>@for (responsible of officeResponsibles(); track responsible.id) { <option [ngValue]="responsible.id">{{ responsible.nombre }}</option> }</select></label>
                <label class="field"><span>CARGO:</span><input [(ngModel)]="form.cargo" [readonly]="true"></label>
                <label class="field"><span>ESTADO ACTIVO:</span><select [(ngModel)]="form.estadoFisico" [disabled]="mode() === 'view'"><option>Bueno</option><option>Regular</option><option>Malo</option></select></label>
                <label class="field observations"><span>OBSERVACIONES:</span><textarea [(ngModel)]="form.observaciones" [readonly]="mode() === 'view'" maxlength="1000"></textarea></label>
                <div class="cost-summary">
                  <label class="money-card"><span>COSTO INICIAL</span><input type="number" min="0" step="0.01" [(ngModel)]="form.costoInicial" [readonly]="mode() === 'view'" (ngModelChange)="recalculate()"></label>
                  <label class="money-card"><span>DEP ACU INICIAL</span><input type="number" min="0" step="0.01" [(ngModel)]="form.depreciacionAcumuladaInicial" [readonly]="mode() === 'view'" (ngModelChange)="recalculate()"></label>
                  <label class="money-card"><span>FACTOR ACTUAL</span><input type="number" min="0" step="0.000001" [(ngModel)]="form.factorActual" [readonly]="mode() === 'view'" (ngModelChange)="recalculate()"></label>
                </div>
              </div>
              <div class="catalog-right">
                <div class="flags"><label><input type="checkbox" [(ngModel)]="form.depreciar" disabled> DEPRECIAR</label><label><input type="checkbox" [(ngModel)]="form.actualizar" disabled> ACTUALIZAR</label></div>
                <strong class="status">{{ form.estado }}</strong>
                <label class="field financing-first"><span>ID BIEN:</span><input [(ngModel)]="form.idBien" [readonly]="mode() === 'view'" maxlength="60"></label>
                <label class="field"><span>ORG.FINANCIADOR:</span><select [(ngModel)]="form.organismoFinanciadorId" [disabled]="mode() === 'view'"><option [ngValue]="null"></option>@for (fin of financiers(); track fin.id) { <option [ngValue]="fin.id">{{ fin.codigo }} - {{ fin.nombre }}</option> }</select></label>
                <label class="field"><span>NRO CONVENIO:</span><input [(ngModel)]="form.numeroConvenio" [readonly]="mode() === 'view'" maxlength="80"></label>
                <label class="field money"><span>VALOR ACTUAL:</span><input type="number" min="0" step="0.01" [(ngModel)]="form.valorActual" [readonly]="mode() === 'view'" (ngModelChange)="recalculate(false)"></label>
              </div>
            </fieldset>
            <fieldset class="depreciation">
              <div class="dep-main">
                <div class="dep-left">
                <label class="mini"><span>VIDA</span><input type="text" [value]="formatLifeYears(form.vidaUtilAnios)" readonly><small>Años</small><input type="number" min="0" [(ngModel)]="form.vidaUtilDias" [readonly]="mode() === 'view'" (ngModelChange)="recalculateDepreciation()"><small>días</small></label>
                <label class="mini"><span>% DEPRECIA.</span><input type="number" min="0" step="0.01" [(ngModel)]="form.porcentajeDepreciacion" [readonly]="mode() === 'view'" (ngModelChange)="recalculate()"></label>
                <label class="mini"><span>DEP.GESTION</span><input type="number" min="0" step="0.01" [(ngModel)]="form.depreciacionGestion" readonly></label>
                </div>
                <div class="dep-right">
                <label class="mini"><span>DEP.ACUMULADA:</span><input type="number" min="0" step="0.01" [(ngModel)]="form.depreciacionAcumulada" readonly></label>
                <label class="mini"><span>VALOR NETO:</span><input type="number" min="0" step="0.01" [(ngModel)]="form.valorNeto" readonly></label>
                </div>
              </div>
              <div class="calc-date"><strong>CALCULADOS A:</strong><label>DIA <input type="number" min="1" max="31" [(ngModel)]="calcDay" [readonly]="mode() === 'view'" (ngModelChange)="updateCalcDate()"></label><label>MES <input type="number" min="1" max="12" [(ngModel)]="calcMonth" [readonly]="mode() === 'view'" (ngModelChange)="updateCalcDate()"></label><input class="month-name" style="width:76px;flex:0 0 76px" [value]="monthName()" readonly><label>AÑO <input type="number" [(ngModel)]="calcYear" [readonly]="mode() === 'view'" (ngModelChange)="updateCalcDate()"></label><label>UFV: <input type="text" [value]="formatUfv(form.ufvCalculado)" readonly></label><button type="button" (click)="setToday()" [disabled]="mode() === 'view'">Hoy</button></div>
            </fieldset>
          </div>
          <aside class="side-actions">
            @if (mode() !== 'view') { <button type="button" (click)="save()" [disabled]="busy()"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 3h13l4 4v14H3V3h1Zm2 0v7h12V5m-11 16v-8h10v8"/><path d="M8 5h7"/></svg><span>Guardar</span></button> }
            @else { <button type="button" (click)="newAsset()" [disabled]="busy()"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 2h10l4 4v16H5z"/><path d="M15 2v5h5M12 10v7m-3.5-3.5h7"/></svg><span>Nuevo</span></button> }
            <button type="button" (click)="editAsset()" [disabled]="busy() || !current() || mode() !== 'view' || current()?.estado === 'APROBADO'"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 3h12l3 3v15H4V3zM8 3v6h9V5M8 21v-8h9v8"/><path d="m14 14 5-5 2 2-5 5-3 1z"/></svg><span>Modificar</span></button>
            <button type="button" (click)="duplicateAsset()" [disabled]="busy() || !current() || mode() !== 'view'"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 3h11v15H8zM5 7H3v15h12v-2"/><path d="M11 7h5m-5 4h5"/></svg><span>Duplicar</span></button>
            <button type="button" (click)="openTransfer()" [disabled]="busy() || !current() || mode() !== 'view'"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h14m-4-4 4 4-4 4M20 17H6m4-4-4 4 4 4"/><path d="M8 4H4v6m12 4h4v6"/></svg><span>Transferir</span></button>
            <button type="button" (click)="search()" [disabled]="busy() || mode() !== 'view'"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="10" cy="10" r="6"/><path d="m15 15 6 6"/><path d="M7 10h6"/></svg><span>Buscar</span></button>
            <button type="button" (click)="deleteAsset()" [disabled]="busy() || !current() || current()?.estado !== 'ELABORADO'"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 6h16M9 6V3h6v3m3 0-1 15H7L6 6m3 3v9m6-9v9"/></svg><span>Eliminar</span></button>
            <button type="button" class="cancel" (click)="cancel()" [disabled]="mode() === 'view' || busy()"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 2h11l4 4v16H4V2zM16 2v5h5m-9 3v5m0 3h.01"/></svg><span>Cancel</span></button>
            <button type="button" class="exit" (click)="exit()"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 3h12v18H3zM10 12h11m-4-4 4 4-4 4"/><path d="M7 6h3m-3 12h3"/></svg><span>Salir</span></button>
          </aside>
        </div>
        <footer class="bottom-bar">
          <div class="record-nav"><button type="button" (click)="navigate('first')" [disabled]="mode() !== 'view'">Primero</button><button type="button" (click)="navigate('previous')" [disabled]="mode() !== 'view'">Anterior</button><button type="button" (click)="navigate('next')" [disabled]="mode() !== 'view' || !current()">Siguiente</button><button type="button" (click)="navigate('last')" [disabled]="mode() !== 'view'">Ultimo</button></div>
          <button class="approve" type="button" (click)="approve()" [disabled]="busy() || !current() || current()?.estado !== 'ELABORADO' || mode() !== 'view'">Aprobar</button>
        </footer>
      </main>
      @if (transferOpen()) { <div class="modal-backdrop"><section class="transfer-dialog"><h2>TRANSFERIR ACTIVO</h2><label>Oficina destino <select [(ngModel)]="transferOfficeId" (ngModelChange)="transferResponsibleId = null"><option [ngValue]="null"></option>@for (office of offices(); track office.id) { @if (office.API_ESTADO === 1 && office.id !== form.oficinaId) { <option [ngValue]="office.id">{{ office.NOMOFIC }}</option> } }</select></label><label>Responsable destino <select [(ngModel)]="transferResponsibleId"><option [ngValue]="null"></option>@for (person of transferResponsibles(); track person.id) { <option [ngValue]="person.id">{{ person.nombre }}</option> }</select></label><label>Fecha <input type="date" [(ngModel)]="transferDate"></label><label>Observación <textarea [(ngModel)]="transferObservation"></textarea></label>@if (transferError()) { <p class="message error">{{ transferError() }}</p> }<footer><button type="button" (click)="saveTransfer()" [disabled]="busy()">Confirmar</button><button type="button" (click)="transferOpen.set(false)">Cancelar</button></footer></section></div> }
      @if (duplicateOpen()) { <div class="modal-backdrop duplicate-backdrop"><section class="duplicate-dialog" role="dialog" aria-modal="true" aria-labelledby="duplicate-title"><header id="duplicate-title">DUPLICACION<button type="button" aria-label="Cerrar" (click)="cancelDuplicate()">×</button></header><label for="duplicate-code">Nuevo Codigo:</label><input id="duplicate-code" type="text" [(ngModel)]="duplicateCode" maxlength="40" autofocus (keydown.enter)="acceptDuplicate()">@if (duplicateError()) { <p role="alert">{{ duplicateError() }}</p> }<footer><button type="button" (click)="acceptDuplicate()" [disabled]="busy()">Aceptar</button><button type="button" (click)="cancelDuplicate()" [disabled]="busy()">Cancelar</button></footer></section></div> }
      @if (deleteConfirm()) { <div class="modal-backdrop"><section class="delete-dialog" role="alertdialog" aria-modal="true" aria-labelledby="delete-title"><header id="delete-title">Microsoft Visual FoxPro</header><div class="delete-question"><span aria-hidden="true">?</span><p>Esta Seguro de Eliminar el Activo?</p></div><footer><button type="button" (click)="confirmDeleteAsset()" [disabled]="busy()">Aceptar</button><button type="button" (click)="deleteConfirm.set(false)" [disabled]="busy()">Cancelar</button></footer></section></div> }
    </section>
  `,
  styles: [`
    :host{display:block;font:11px Arial,Helvetica,sans-serif;color:#003e77}.asset-window{position:fixed;z-index:6;left:calc(50% + 90px);top:50%;transform:translate(-50%,-50%);width:min(875px,calc(100vw - 205px));height:min(650px,calc(100vh - 70px));min-height:560px;display:flex;flex-direction:column;overflow:hidden;border:1px solid #174b73;background:#f3f3f3;box-shadow:0 12px 32px #0005}.asset-window.positioned{transform:none}.caption{height:22px;flex:none;padding:4px 3px;box-sizing:border-box;background:#b7cce3;color:#111;cursor:move;touch-action:none;user-select:none}.unit-heading{height:49px;flex:none;padding:5px 6px;box-sizing:border-box;color:#fff;background:linear-gradient(#6695bd,#24618f 60%,#003957);position:relative}.unit-heading strong{position:absolute;left:35%;right:9%;bottom:7px;text-align:center;font-size:15px}main{flex:1;min-height:0;display:flex;flex-direction:column;padding:3px 3px 4px}.work-area{display:grid;grid-template-columns:minmax(0,1fr) 61px;gap:5px;flex:1;min-height:0}.details{display:flex;flex-direction:column;gap:3px;min-width:0}.record,.description-row,.catalog-fields,.depreciation{border:1px solid #17548a;border-radius:5px;margin:0;background:#f2f2f2}.record{height:66px;flex:none;display:grid;grid-template-columns:1.3fr 1.05fr .62fr;grid-template-rows:24px 24px;gap:0 8px;padding:3px 7px}.field{display:flex;align-items:center;gap:6px;min-width:0}.field>span{flex:none;width:86px;font-weight:bold;color:#003e77}.field input,.field select,.field textarea,.mini input,.calc-date input,.month-name{min-width:0;box-sizing:border-box;border:1px solid #a8b5bf;background:#d9eaff;color:#111;height:19px;font:11px Arial,Helvetica,sans-serif;padding:1px 3px}.field input:read-only,.field textarea:read-only{background:#d9eaff}.field input:not([readonly]),.field select:not(:disabled),.field textarea:not(:read-only){background:#fffde7}.code{grid-column:1;grid-row:1}.code input{width:151px}.date{grid-column:2;grid-row:1}.date>span{width:104px}.date input{width:100px}.ufv{grid-column:3;grid-row:1}.ufv>span{width:71px}.ufv input{width:75px}.code-ad{grid-column:1 / 4;grid-row:2}.code-ad input{width:151px}.description-row{height:31px;flex:none;padding:4px 6px}.description-row .field input{flex:1}.catalog-fields{flex:1;min-height:170px;display:grid;padding:3px 6px;gap:4px}.catalog-left,.catalog-right{display:flex;flex-direction:column;gap:3px;min-width:0;padding-top:32px;box-sizing:border-box}.catalog-left>.field{height:21px}.catalog-left>.field>span{width:84px;white-space:nowrap}.catalog-left>.field select,.catalog-left>.field input{flex:1}.observations{align-items:flex-start;height:auto;flex:1;min-height:34px}.observations textarea{flex:1;height:100%;resize:none}.catalog-right .field{height:23px}.catalog-right .field>span{width:102px}.catalog-right .field select,.catalog-right .field input{flex:1}.flags{height:22px;display:flex;justify-content:space-around;color:#111;align-items:center;font-size:10px}.flags input{vertical-align:middle;margin:0}.status{height:30px;color:#f22;font-size:16px;text-align:center;padding-top:6px}.depreciation{height:99px;flex:none;display:flex;flex-direction:column;justify-content:space-around;padding:3px 7px}.dep-main{display:grid;gap:5px}.mini{display:flex;flex-direction:column;align-items:flex-start;gap:2px;min-width:0;color:#003e77}.mini span{white-space:nowrap;font-weight:bold}.mini input{width:100%;height:18px;text-align:right}.mini small{font-size:10px}.mini:first-child{display:grid;grid-template-columns:30px 30px 32px 30px 1fr;align-items:center}.mini:first-child input{width:30px}.calc-date{height:28px;border-top:1px solid #a6a6a6;display:flex;align-items:center;justify-content:space-between;gap:4px;color:#003e77}.calc-date strong{white-space:nowrap}.calc-date label{display:flex;align-items:center;gap:3px;font-weight:bold}.calc-date input{width:34px;text-align:center}.calc-date label:last-of-type input{width:65px}.calc-date .month-name{width:76px;text-transform:uppercase}.calc-date button,.bottom-bar button,.transfer-dialog button{height:23px;border:1px solid #456c89;background:linear-gradient(#fff,#a8c6df);color:#123d5f;font:11px Arial;cursor:pointer}.calc-date button{width:100px}.side-actions{display:flex;flex-direction:column;gap:3px;min-height:0;grid-column:2;grid-row:1;justify-self:end;width:100%}.side-actions button{height:52px;flex:none;border:1px solid #174b73;background:linear-gradient(#fff,#dcecff 60%,#aec4d6);color:#123d5f;font:18px Arial;display:flex;align-items:center;justify-content:center;flex-direction:column;cursor:pointer}.side-actions button span{font-size:11px;color:#111}.side-actions button:disabled,.bottom-bar button:disabled{background:linear-gradient(#eee,#bdbdbd);border-color:#aaa;color:#888;cursor:default}.side-actions .cancel{margin-top:auto;height:48px;background:linear-gradient(#fff,#ddd);font-size:13px}.side-actions .exit{height:100px;margin-top:2px;background:linear-gradient(#fff,#b6d1e4);font-size:22px}.bottom-bar{height:37px;flex:none;margin-top:3px;border:1px solid #17548a;border-radius:5px;background:#f2f2f2;display:flex;align-items:center;justify-content:space-between;padding:2px 4px}.record-nav{display:flex;gap:5px;margin-left:30%;}.record-nav button{min-width:62px}.approve{height:34px!important;width:91px;font-weight:bold!important}.message{margin:0;padding:4px 7px;border-left:3px solid;font-size:11px}.error{border-color:#b21f2d;background:#fdeaea;color:#8b101a}.loading{color:#315a78}.modal-backdrop{position:fixed;inset:0;background:#0006;z-index:10;display:grid;place-items:center}.transfer-dialog{width:min(420px,calc(100vw - 32px));background:#f2f2f2;border:1px solid #174b73;box-shadow:0 5px 24px #0006;padding:12px;color:#123d5f}.transfer-dialog h2{margin:0 0 10px;font-size:15px}.transfer-dialog label{display:grid;grid-template-columns:125px 1fr;align-items:center;margin:7px 0}.transfer-dialog input,.transfer-dialog select,.transfer-dialog textarea{font:12px Arial;border:1px solid #a8b5bf;background:#fffde7;padding:4px}.transfer-dialog textarea{height:48px}.transfer-dialog footer{display:flex;justify-content:flex-end;gap:7px;margin-top:10px}
    @media(max-width:900px){.asset-window{left:50%;width:calc(100vw - 24px);height:min(650px,calc(100vh - 70px))}.record{grid-template-columns:1.1fr 1fr .6fr}.catalog-fields{grid-template-columns:58% 42%}.field>span{width:76px}.catalog-left>.field>span{width:74px}.catalog-right .field>span{width:92px}.record-nav{margin-left:10%}}
    @media(max-width:650px){.asset-window{height:calc(100vh - 90px);min-height:480px}.work-area{grid-template-columns:minmax(0,1fr) 48px;gap:2px}.side-actions button{height:42px;font-size:15px}.side-actions button span{font-size:9px}.side-actions .exit{height:64px}.record{height:auto;grid-template-columns:1fr 1fr;grid-template-rows:23px 23px 23px}.code{grid-column:1;grid-row:1}.date{grid-column:2;grid-row:1}.ufv{grid-column:2;grid-row:2}.code-ad{grid-column:1;grid-row:2}.description-row{height:28px}.catalog-fields{grid-template-columns:1fr;overflow:auto}.catalog-right{display:grid;grid-template-columns:1fr 1fr}.flags,.status{grid-column:1/3}.depreciation{height:114px}.calc-date{gap:2px;font-size:9px}.calc-date button{width:45px}.record-nav{margin:0;gap:2px}.record-nav button{min-width:0;padding:2px 4px}.approve{width:60px}}
    .catalog-right .financing-first{margin-top:42px}.success-toast{position:absolute;top:74px;right:72px;z-index:8;max-width:calc(100% - 120px);padding:10px 14px;border:1px solid #a6a6a6;background:#f7f7f7;color:#1a1a1a;box-shadow:0 2px 8px #0004;font:12px Arial,Helvetica,sans-serif;white-space:nowrap;pointer-events:none}.delete-dialog{width:min(360px,calc(100vw - 36px));background:#fff;border:1px solid #9a9a9a;box-shadow:0 8px 28px #0005;font:12px Arial,Helvetica,sans-serif;color:#111}.delete-dialog header{height:30px;padding:7px 10px;box-sizing:border-box;background:#f4f4f4;border-bottom:1px solid #ddd}.delete-question{display:flex;gap:14px;align-items:center;min-height:74px;padding:10px 16px}.delete-question span{width:34px;height:34px;border-radius:50%;display:grid;place-items:center;background:#168de0;color:#fff;font:bold 22px Arial}.delete-question p{margin:0}.delete-dialog footer{display:flex;justify-content:center;gap:10px;padding:8px 12px 12px}.delete-dialog button{min-width:74px;height:30px;border:1px solid #97b5cf;border-radius:3px;background:#f8f8f8;font:12px Arial;cursor:pointer}.delete-dialog button:first-child{background:#f1f7ff;border-color:#4289c5}.asset-window input[type=number]{appearance:textfield;-moz-appearance:textfield}.asset-window input[type=number]::-webkit-inner-spin-button,.asset-window input[type=number]::-webkit-outer-spin-button{-webkit-appearance:none;margin:0}.date{gap:4px}.date input{width:27px;text-align:center}.date input:last-child{width:42px}.ufv input{text-align:right}.catalog-fields{grid-template-columns:63% 37%}.cost-summary{width:84%;height:43px;flex:none;display:grid;grid-template-columns:1fr 1fr .8fr;align-items:end;gap:8px;padding:0 10px;box-sizing:border-box}.money-card{display:flex;flex-direction:column;align-items:center;gap:2px;color:#003e77;white-space:nowrap}.money-card>span{font-weight:bold}.money-card input{box-sizing:border-box;width:100%;height:21px;text-align:right;border:1px solid #a8b5bf;background:#d9eaff;color:#111;font:11px Arial;padding:1px 3px}.money-card input:not([readonly]){background:#fffde7}.money{height:25px!important}.money>span{width:102px!important;position:static;transform:none}.money input{flex:1;width:auto;text-align:right}.dep-main{grid-template-columns:63% 37%;gap:5px}.dep-left{display:grid;grid-template-columns:1.14fr .74fr .85fr;align-items:end;gap:8px}.dep-right{display:flex;flex-direction:column;justify-content:space-between;gap:3px}.dep-right .mini{display:grid;grid-template-columns:102px minmax(0,1fr);align-items:center;gap:4px}.dep-right .mini input{width:100%}.side-actions button svg{width:19px;height:19px;fill:none;stroke:#17618d;stroke-width:1.5;stroke-linecap:round;stroke-linejoin:round}.side-actions button:disabled svg{stroke:#929292}
  `],
})
export class AssetFixedPage {
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly http = inject(HttpClient);
  private readonly api = inject(API_BASE_URL);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  readonly groups = signal<Group[]>([]);
  readonly offices = signal<Office[]>([]);
  readonly responsibles = signal<Responsible[]>([]);
  readonly financiers = signal<Financier[]>([]);
  readonly assets = signal<Asset[]>([]);
  readonly currentId = signal<number | null>(null);
  readonly mode = signal<FormMode>('view');
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);
  readonly notice = signal<string | null>(null);
  readonly windowX = signal<number | null>(null);
  readonly windowY = signal<number | null>(null);
  readonly transferOpen = signal(false);
  readonly duplicateOpen = signal(false);
  readonly duplicateError = signal<string | null>(null);
  readonly deleteConfirm = signal(false);
  readonly transferError = signal<string | null>(null);
  calcDay = new Date().getDate(); calcMonth = new Date().getMonth() + 1; calcYear = new Date().getFullYear();
  incDay = new Date().getDate(); incMonth = new Date().getMonth() + 1; incYear = new Date().getFullYear();
  transferOfficeId: number | null = null; transferResponsibleId: number | null = null; transferDate = this.today(); transferObservation = '';
  duplicateCode = '';
  private duplicateSource: Asset | null = null;
  form: Asset = this.emptyAsset();
  private dragOffsetX = 0; private dragOffsetY = 0;

  constructor() { this.loadReferences(); }
  unitCode(): string { return this.auth.session()?.unidad?.codigo ?? 'SIS'; }
  unitName(): string { return this.auth.session()?.unidad?.nombre ?? 'INGENIERIA DE SISTEMAS'; }
  current(): Asset | null { return this.assets().find((a) => a.id === this.currentId()) ?? null; }
  selectedGroup(): Group | null { return this.groups().find((g) => g.id === this.form.grupoId) ?? null; }
  auxiliaries(): Auxiliary[] { return (this.selectedGroup()?.auxiliares ?? []).filter((a) => a.activo !== false); }
  officeResponsibles(): Responsible[] { return this.responsibles().filter((r) => r.activo === true && r.oficina?.id === this.form.oficinaId); }
  transferResponsibles(): Responsible[] { return this.responsibles().filter((r) => r.activo === true && r.oficina?.id === this.transferOfficeId); }
  monthName(): string { return ['', 'ENERO', 'FEBRERO', 'MARZO', 'ABRIL', 'MAYO', 'JUNIO', 'JULIO', 'AGOSTO', 'SEPTIEMBRE', 'OCTUBRE', 'NOVIEMBRE', 'DICIEMBRE'][this.calcMonth] ?? ''; }

  private emptyAsset(): Asset { return { id: null, codigo: '', codigoAdicional: '', fechaIncorporacion: this.today(), indiceUfv: null, descripcion: '', auxiliarId: null, grupoId: null, auxiliarCodigo: null, auxiliarNombre: null, grupoNombre: null, vidaUtilAnios: null, depreciar: true, actualizar: true, oficinaId: null, oficinaNombre: null, responsableId: null, responsableNombre: null, cargo: '', idBien: '', organismoFinanciadorId: null, numeroConvenio: '', costoInicial: 0, depreciacionAcumuladaInicial: 0, factorActual: 0, valorActual: null, vidaUtilDias: null, porcentajeDepreciacion: 0, depreciacionGestion: 0, depreciacionAcumulada: 0, valorNeto: null, fechaCalculo: this.today(), ufvCalculado: null, observaciones: '', estadoFisico: 'Bueno', estado: 'ELABORADO' }; }
  private today(): string { const date = new Date(); return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`; }
  private loadReferences(): void {
    this.loading.set(true);
    let settled = 0; const done = () => { if (++settled === 5) { this.loading.set(false); this.loadAssets(); } };
    this.http.get<Group[]>(`${this.api}/grupos-contables`).subscribe({ next: (v) => this.groups.set(v.filter((g) => g.activo === true)), error: (e) => { this.showError(e); done(); }, complete: done });
    this.http.get<Office[]>(`${this.api}/oficinas`).subscribe({ next: (v) => { const unit = this.unitCode().trim().toLocaleUpperCase(); this.offices.set(v.filter((o) => o.UNIDAD?.trim().toLocaleUpperCase() === unit)); }, error: (e) => { this.showError(e); done(); }, complete: done });
    this.http.get<Responsible[]>(`${this.api}/responsables`).subscribe({ next: (v) => this.responsibles.set(v), error: (e) => { this.showError(e); done(); }, complete: done });
    this.http.get<Financier[]>(`${this.api}/organismos-financiadores`).subscribe({ next: (v) => this.financiers.set(v.filter((f) => f.activo !== false)), error: (e) => { this.showError(e); done(); }, complete: done });
    this.http.get<string>(`${this.api}/activos-fijos/hoy`).subscribe({ next: (v) => { if (v) { this.form.fechaIncorporacion = v; this.form.fechaCalculo = v; const date = new Date(`${v}T12:00:00`); this.calcDay = date.getDate(); this.calcMonth = date.getMonth() + 1; this.calcYear = date.getFullYear(); } }, error: () => done(), complete: done });
  }
  private loadAssets(selectId?: number): void {
    this.http.get<Asset[]>(`${this.api}/activos-fijos`).subscribe({
      next: (list) => { this.assets.set([...list].sort((a, b) => (a.id ?? 0) - (b.id ?? 0))); const item = list.find((a) => a.id === selectId) ?? list[0] ?? null; this.currentId.set(item?.id ?? null); if (this.mode() !== 'view') return; if (item?.id) this.loadForm(item.id); else this.form = this.emptyAsset(); },
      error: (failure) => this.showError(failure),
    });
  }
  private loadForm(id: number): void { this.http.get<Asset>(`${this.api}/activos-fijos/${id}/formulario`).subscribe({ next: (a) => { this.form = this.copy(a); this.syncDateFields(); this.cdr.markForCheck(); }, error: (e) => { this.showError(e); this.cdr.markForCheck(); } }); }
  private syncDateFields(): void { const incorporation = new Date(`${this.form.fechaIncorporacion}T12:00:00`); if (!Number.isNaN(incorporation.getTime())) { this.incDay = incorporation.getDate(); this.incMonth = incorporation.getMonth() + 1; this.incYear = incorporation.getFullYear(); } const calculation = new Date(`${this.form.fechaCalculo}T12:00:00`); if (!Number.isNaN(calculation.getTime())) { this.calcDay = calculation.getDate(); this.calcMonth = calculation.getMonth() + 1; this.calcYear = calculation.getFullYear(); } }
  private copy(value: Asset): Asset { return { ...this.emptyAsset(), ...value }; }
  newAsset(): void { this.clearMessages(); this.form = this.emptyAsset(); this.form.codigo = ''; this.form.fechaIncorporacion = this.today(); this.mode.set('new'); this.setToday(); }
  editAsset(): void { const current = this.current(); if (!current?.id || current.estado === 'APROBADO') return; this.clearMessages(); this.busy.set(true); this.http.get<Asset>(`${this.api}/activos-fijos/${current.id}/formulario`).subscribe({ next: (asset) => { this.form = this.copy(asset); this.syncDateFields(); this.mode.set('edit'); this.busy.set(false); this.cdr.markForCheck(); }, error: (failure) => { this.showError(failure); this.busy.set(false); this.cdr.markForCheck(); } }); }
  duplicateAsset(): void { const current = this.current(); if (!current?.id) return; this.clearMessages(); this.busy.set(true); this.http.get<Asset>(`${this.api}/activos-fijos/${current.id}/formulario`).subscribe({ next: (asset) => { this.duplicateSource = this.copy(asset); this.duplicateCode = ''; this.duplicateError.set(null); this.duplicateOpen.set(true); this.busy.set(false); this.cdr.markForCheck(); }, error: (failure) => { this.busy.set(false); this.showError(failure); this.cdr.markForCheck(); } }); }
  acceptDuplicate(): void { const code = this.duplicateCode.trim(); if (!code) { this.duplicateError.set('Ingresa el nuevo código del activo.'); return; } if (this.assets().some((asset) => asset.codigo.trim().toLocaleLowerCase() === code.toLocaleLowerCase())) { this.duplicateError.set('Ya existe un activo con ese código.'); return; } if (!this.duplicateSource) { this.cancelDuplicate(); return; } this.form = { ...this.duplicateSource, id: null, codigo: code, codigoAdicional: '', estado: 'ELABORADO', fechaIncorporacion: this.today() }; this.mode.set('new'); this.duplicateOpen.set(false); this.duplicateSource = null; this.duplicateCode = ''; this.setToday(); }
  cancelDuplicate(): void { this.duplicateOpen.set(false); this.duplicateError.set(null); this.duplicateSource = null; this.duplicateCode = ''; }
  changeGroup(id: number | null): void { const group = this.groups().find((g) => g.id === id); this.form.auxiliarId = null; this.form.grupoNombre = group?.nombre ?? null; this.form.vidaUtilAnios = group?.vidaUtilAnios ?? null; this.form.depreciar = group?.depreciar ?? false; this.form.actualizar = group?.actualizar ?? false; if (group?.vidaUtilAnios) { this.form.vidaUtilDias = this.daysBetweenInclusive(this.form.fechaIncorporacion, this.form.fechaCalculo); this.form.porcentajeDepreciacion = +(100 / group.vidaUtilAnios).toFixed(2); } else { this.form.vidaUtilDias = null; this.form.porcentajeDepreciacion = null; } this.recalculateDepreciation(); }
  changeAuxiliary(id: number | null): void { const aux = this.auxiliaries().find((a) => a.id === id); this.form.auxiliarNombre = aux?.nombre ?? null; this.form.auxiliarCodigo = aux?.codigo ?? null; }
  changeOffice(id: number | null): void { const office = this.offices().find((o) => o.id === id); this.form.oficinaNombre = office?.NOMOFIC ?? null; this.form.responsableId = null; this.form.responsableNombre = null; this.form.cargo = ''; }
  changeResponsible(id: number | null): void { const person = this.responsibles().find((r) => r.id === id); this.form.responsableNombre = person?.nombre ?? null; this.form.cargo = person?.cargo ?? ''; }
  recalculate(recomputeValue = true): void { if (recomputeValue) this.form.valorActual = this.form.costoInicial == null ? null : +((this.form.costoInicial * (this.form.factorActual || 1))).toFixed(2); this.recalculateDepreciation(); }
  recalculateDepreciation(): void {
    const currentValue = this.form.valorActual ?? 0;
    const days = Math.max(0, this.form.vidaUtilDias ?? 0);
    const rate = Math.max(0, this.form.porcentajeDepreciacion ?? 0);
    const period = this.form.depreciar ? this.roundMoney(currentValue * rate / 100 * days / 365) : 0;
    const accumulated = this.roundMoney((this.form.depreciacionAcumuladaInicial ?? 0) + period);
    this.form.depreciacionGestion = period;
    this.form.depreciacionAcumulada = accumulated;
    this.form.valorNeto = this.roundMoney(Math.max(0, currentValue - accumulated));
  }
  private roundMoney(value: number): number { return Math.round((value + Number.EPSILON) * 100) / 100; }
  private daysBetweenInclusive(start: string, end: string): number {
    const from = new Date(`${start}T12:00:00`); const to = new Date(`${end}T12:00:00`);
    if (Number.isNaN(from.getTime()) || Number.isNaN(to.getTime()) || to < from) return 0;
    const fromUtc = Date.UTC(from.getFullYear(), from.getMonth(), from.getDate());
    const toUtc = Date.UTC(to.getFullYear(), to.getMonth(), to.getDate());
    return Math.floor((toUtc - fromUtc) / 86_400_000) + 1;
  }
  formatLifeYears(value: number | null): string { return value == null ? '' : Number(value).toFixed(1); }
  formatUfv(value: number | null): string { return value == null ? '0,00000' : value.toFixed(5).replace('.', ','); }
  private dateForCalc(): string { const day = String(this.calcDay).padStart(2, '0'); const month = String(this.calcMonth).padStart(2, '0'); return `${this.calcYear}-${month}-${day}`; }
  updateCalcDate(): void { const iso = this.dateForCalc(); this.form.fechaCalculo = iso; this.updateDaysForDates(); this.http.get<{ fecha: string; valor: number }>(`${this.api}/indices-ufv`, { params: { fecha: iso, _t: Date.now() } }).subscribe({ next: (result) => { this.form.ufvCalculado = result.valor; this.updateFactor(); this.cdr.markForCheck(); }, error: () => { this.form.ufvCalculado = null; this.error.set('El BCB no entregó UFV para la fecha seleccionada. Verifica la fecha o inténtalo más tarde.'); this.cdr.markForCheck(); } }); }
  private updateFactor(): void { if (this.form.indiceUfv && this.form.ufvCalculado) { this.form.factorActual = +(this.form.ufvCalculado / this.form.indiceUfv).toFixed(6); this.recalculate(); } }
  updateIncorporationDate(): void { const iso = `${this.incYear}-${String(this.incMonth).padStart(2, '0')}-${String(this.incDay).padStart(2, '0')}`; this.form.fechaIncorporacion = iso; this.updateDaysForDates(); this.http.get<{ fecha: string; valor: number }>(`${this.api}/indices-ufv`, { params: { fecha: iso, _t: Date.now() } }).subscribe({ next: (result) => { this.form.indiceUfv = result.valor; this.updateFactor(); this.cdr.markForCheck(); }, error: () => { this.form.indiceUfv = null; this.error.set('El BCB no entregó UFV para la fecha de incorporación seleccionada.'); this.cdr.markForCheck(); } }); }
  private updateDaysForDates(): void { if (this.form.vidaUtilAnios == null) return; this.form.vidaUtilDias = this.daysBetweenInclusive(this.form.fechaIncorporacion, this.form.fechaCalculo); this.recalculateDepreciation(); }
  setToday(): void { const d = new Date(); this.calcDay = d.getDate(); this.calcMonth = d.getMonth() + 1; this.calcYear = d.getFullYear(); this.incDay = d.getDate(); this.incMonth = d.getMonth() + 1; this.incYear = d.getFullYear(); this.form.fechaIncorporacion = this.today(); this.updateCalcDate(); this.updateIncorporationDate(); }
  save(): void {
    this.clearMessages();
    if (!this.form.descripcion.trim() || !this.form.fechaIncorporacion || !this.form.auxiliarId || !this.form.oficinaId || !this.form.responsableId || !this.form.organismoFinanciadorId || this.form.costoInicial == null) { this.error.set('Completa incorporación, descripción, grupo, auxiliar, oficina, responsable, organismo financiador y costo inicial.'); return; }
    this.recalculate(false); this.busy.set(true);
    const payload = { codigo: this.form.codigo.trim(), codigoAdicional: this.form.codigoAdicional || null, fechaIncorporacion: this.form.fechaIncorporacion, indiceUfv: this.form.indiceUfv, descripcion: this.form.descripcion.trim(), auxiliar: { id: this.form.auxiliarId }, oficina: { id: this.form.oficinaId }, responsable: { id: this.form.responsableId }, organismoFinanciador: this.form.organismoFinanciadorId ? { id: this.form.organismoFinanciadorId } : null, idBien: this.form.idBien || null, numeroConvenio: this.form.numeroConvenio || null, costoInicial: this.form.costoInicial, depreciacionAcumuladaInicial: this.form.depreciacionAcumuladaInicial ?? 0, factorActual: this.form.factorActual ?? 1, valorActual: this.form.valorActual ?? this.form.costoInicial, vidaUtilDias: this.form.vidaUtilDias, porcentajeDepreciacion: this.form.porcentajeDepreciacion, depreciacionGestion: this.form.depreciacionGestion ?? 0, depreciacionAcumulada: this.form.depreciacionAcumulada ?? 0, valorNeto: this.form.valorNeto ?? this.form.valorActual ?? this.form.costoInicial, observaciones: this.form.observaciones || null, fechaCalculo: this.form.fechaCalculo, ufvCalculado: this.form.ufvCalculado, estadoFisico: this.form.estadoFisico, estado: this.mode() === 'new' ? 'ELABORADO' : this.form.estado };
    const creating = this.mode() === 'new';
    const request = creating ? this.http.post<Asset>(`${this.api}/activos-fijos`, payload) : this.http.put<Asset>(`${this.api}/activos-fijos/${this.form.id}`, payload);
    request.subscribe({ next: (saved) => { this.busy.set(false); this.mode.set('view'); this.showNotice(creating ? 'Nuevo activo insertado satisfactoriamente' : 'Activo modificado satisfactoriamente'); this.loadAssets(saved.id ?? undefined); }, error: (e) => { this.busy.set(false); this.showError(e); } });
  }
  cancel(): void { const current = this.current(); this.mode.set('view'); this.clearMessages(); if (current?.id) this.loadForm(current.id); else this.form = this.emptyAsset(); }
  approve(): void { const current = this.current(); if (!current?.id || !window.confirm(`¿Aprobar el activo ${current.codigo}?`)) return; this.busy.set(true); this.http.patch<Asset>(`${this.api}/activos-fijos/${current.id}/aprobar`, {}).subscribe({ next: () => { this.busy.set(false); this.showNotice('Activo aprobado.'); this.loadAssets(current.id!); }, error: (e) => { this.busy.set(false); this.showError(e); } }); }
  deleteAsset(): void { if (!this.current()?.id) return; this.deleteConfirm.set(true); }
  confirmDeleteAsset(): void { const current = this.current(); if (!current?.id) { this.deleteConfirm.set(false); return; } this.busy.set(true); this.http.delete(`${this.api}/activos-fijos/${current.id}`).subscribe({ next: () => { this.busy.set(false); this.deleteConfirm.set(false); this.mode.set('view'); this.showNotice('Activo eliminado satisfactoriamente'); this.loadAssets(); }, error: (e) => { this.busy.set(false); this.showError(e); } }); }
  search(): void { const criterion = window.prompt('Código o descripción del activo:'); if (!criterion?.trim()) return; this.busy.set(true); this.http.get<Asset[]>(`${this.api}/activos-fijos/buscar`, { params: { criterio: criterion.trim() } }).subscribe({ next: (items) => { this.busy.set(false); if (!items.length) { this.error.set('No se encontraron activos con ese criterio.'); return; } this.assets.set(items); this.currentId.set(items[0].id); this.loadForm(items[0].id!); }, error: (e) => { this.busy.set(false); this.showError(e); } }); }
  navigate(direction: 'first' | 'previous' | 'next' | 'last'): void { const current = this.current(); const url = direction === 'first' ? '/primero' : direction === 'last' ? '/ultimo' : current?.id ? `/${current.id}/${direction === 'next' ? 'siguiente' : 'anterior'}` : ''; if (!url) return; this.http.get<Asset>(`${this.api}/activos-fijos${url}`).subscribe({ next: (asset) => { this.assets.update((list) => list.some((a) => a.id === asset.id) ? list : [...list, asset]); this.currentId.set(asset.id); if (asset.id) this.loadForm(asset.id); }, error: (e) => this.showError(e) }); }
  openTransfer(): void { if (!this.current()) return; this.transferError.set(null); this.transferOfficeId = null; this.transferResponsibleId = null; this.transferDate = this.today(); this.transferObservation = ''; this.transferOpen.set(true); }
  saveTransfer(): void { const current = this.current(); if (!current?.id || !this.form.oficinaId || !this.form.responsableId || !this.transferOfficeId || !this.transferResponsibleId) { this.transferError.set('Selecciona oficina y responsable de destino.'); return; } this.busy.set(true); this.http.post(`${this.api}/transferencias`, { activo: { id: current.id }, oficinaOrigen: { id: this.form.oficinaId }, oficinaDestino: { id: this.transferOfficeId }, responsableOrigen: { id: this.form.responsableId }, responsableDestino: { id: this.transferResponsibleId }, fecha: this.transferDate, observacion: this.transferObservation }).subscribe({ next: () => { this.busy.set(false); this.transferOpen.set(false); this.showNotice('Transferencia registrada como pendiente de aprobación.'); }, error: (e: HttpErrorResponse) => { this.busy.set(false); this.transferError.set(this.messageOf(e)); } }); }
  exit(): void { this.router.navigateByUrl('/home/inicio'); }
  private clearMessages(): void { this.error.set(null); this.notice.set(null); }
  private showNotice(message: string): void { this.notice.set(message); window.setTimeout(() => { if (this.notice() === message) this.notice.set(null); }, 5000); }
  private messageOf(failure: HttpErrorResponse): string { const body = failure.error; return body?.message ?? body?.detail ?? (typeof body === 'string' ? body : failure.message || 'No se pudo completar la operación.'); }
  private showError(failure: HttpErrorResponse): void { this.error.set(this.messageOf(failure)); }
  startDrag(event: PointerEvent): void { const el = event.currentTarget as HTMLElement; const panel = el.closest('.asset-window') as HTMLElement | null; if (!panel) return; const r = panel.getBoundingClientRect(); this.dragOffsetX = event.clientX - r.left; this.dragOffsetY = event.clientY - r.top; this.windowX.set(r.left); this.windowY.set(r.top); el.setPointerCapture(event.pointerId); }
  dragWindow(event: PointerEvent): void { const el = event.currentTarget as HTMLElement; if (!el.hasPointerCapture(event.pointerId)) return; const panel = el.closest('.asset-window') as HTMLElement | null; if (!panel) return; this.windowX.set(Math.max(0, Math.min(window.innerWidth - panel.offsetWidth, event.clientX - this.dragOffsetX))); this.windowY.set(Math.max(0, Math.min(window.innerHeight - panel.offsetHeight, event.clientY - this.dragOffsetY))); }
  endDrag(event: PointerEvent): void { const el = event.currentTarget as HTMLElement; if (el.hasPointerCapture(event.pointerId)) el.releasePointerCapture(event.pointerId); }
}
