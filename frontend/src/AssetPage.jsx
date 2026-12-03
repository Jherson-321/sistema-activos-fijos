import { useMemo, useState } from 'react';

const API = 'http://localhost:8080/api';
const blank = () => ({
  codigo: '', codigoAdicional: '', fechaIncorporacion: '', indiceUfv: '', descripcion: '', grupoId: '', auxiliarId: '',
  oficinaId: '', responsableId: '', estadoFisico: '', idBien: '', organismoFinanciadorId: '', numeroConvenio: '',
  costoInicial: '', depreciacionAcumuladaInicial: '', factorActual: '', valorActual: '', vidaUtilDias: '',
  porcentajeDepreciacion: '', depreciacionGestion: '', depreciacionAcumulada: '', valorNeto: '', fechaCalculo: '',
  ufvCalculado: '', observaciones: '', estado: ''
});

async function api(path, options = {}) {
  const response = await fetch(API + path, { ...options, headers: { 'Content-Type': 'application/json', ...(options.headers || {}) } });
  if (!response.ok) {
    const raw = await response.text();
    let message = raw;
    try { const problem = JSON.parse(raw); message = problem.detail || problem.message || problem.error || raw; } catch {}
    throw new Error(message || `HTTP ${response.status}`);
  }
  if (response.status === 204) return null;
  const body = await response.text();
  return body ? JSON.parse(body) : null;
}

const numberOrNull = value => value === '' || value == null ? null : Number(value);
const localToday = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};

export default function AssetPage({ rows, groups, offices, staff, funders, reload }) {
  const [form, setForm] = useState(blank);
  const [mode, setMode] = useState('new');
  const [selectedId, setSelectedId] = useState('');
  const [search, setSearch] = useState('');
  const [searchOpen, setSearchOpen] = useState(false);
  const [error, setError] = useState('');
  const [transferOpen, setTransferOpen] = useState(false);
  const [transfer, setTransfer] = useState({ oficinaDestinoId: '', responsableDestinoId: '', fecha: '', observacion: '' });

  const selectedGroup = groups.find(g => String(g.id) === String(form.grupoId));
  const auxiliaries = useMemo(() => (selectedGroup?.auxiliares || []).filter(a => a.activo !== false), [selectedGroup]);
  const people = staff.filter(p => p.activo !== false && String(p.oficina?.id) === String(form.oficinaId));
  const current = rows.find(a => String(a.id) === String(selectedId));
  const canEdit = mode === 'new' || mode === 'edit';
  const filteredRows = rows.filter(a => !search || `${a.codigo} ${a.descripcion}`.toLowerCase().includes(search.toLowerCase()));

  const set = (key, value) => setForm(old => ({ ...old, [key]: value }));
  const resetNew = () => { setForm(blank()); setSelectedId(''); setMode('new'); setError(''); };

  async function chooseAsset(id) {
    if (!id) return;
    try {
      const item = await api(`/activos-fijos/${id}/formulario`);
      setSelectedId(String(id));
      setMode('view');
      setForm({
        ...blank(),
        ...Object.fromEntries(Object.entries(item).map(([key, value]) => [key, value == null ? '' : String(value)]))
      });
      setError('');
    } catch (e) { setError(e.message); }
  }

  async function save(e) {
    e.preventDefault();
    if (!canEdit) return;
    const payload = {
      codigo: form.codigo.trim(), codigoAdicional: form.codigoAdicional.trim() || null,
      fechaIncorporacion: form.fechaIncorporacion, indiceUfv: numberOrNull(form.indiceUfv),
      descripcion: form.descripcion.trim(), auxiliar: { id: Number(form.auxiliarId) },
      oficina: { id: Number(form.oficinaId) }, responsable: { id: Number(form.responsableId) },
      organismoFinanciador: form.organismoFinanciadorId ? { id: Number(form.organismoFinanciadorId) } : null,
      idBien: form.idBien.trim() || null, numeroConvenio: form.numeroConvenio.trim() || null,
      costoInicial: numberOrNull(form.costoInicial), depreciacionAcumuladaInicial: numberOrNull(form.depreciacionAcumuladaInicial),
      factorActual: numberOrNull(form.factorActual), valorActual: numberOrNull(form.valorActual), vidaUtilDias: numberOrNull(form.vidaUtilDias),
      porcentajeDepreciacion: numberOrNull(form.porcentajeDepreciacion), depreciacionGestion: numberOrNull(form.depreciacionGestion),
      depreciacionAcumulada: numberOrNull(form.depreciacionAcumulada), valorNeto: numberOrNull(form.valorNeto),
      fechaCalculo: form.fechaCalculo || null, ufvCalculado: numberOrNull(form.ufvCalculado),
      observaciones: form.observaciones.trim() || null, estadoFisico: form.estadoFisico, estado: form.estado || 'ELABORADO'
    };
    try {
      const url = mode === 'edit' ? `/activos-fijos/${selectedId}` : '/activos-fijos';
      const saved = await api(url, { method: mode === 'edit' ? 'PUT' : 'POST', body: JSON.stringify(payload) });
      setSelectedId(String(saved.id));
      setMode('view');
      setForm({ ...blank(), ...Object.fromEntries(Object.entries(saved).map(([key, value]) => [key, value == null ? '' : String(value)])) });
      setError('');
      await reload();
    } catch (e) { setError(e.message); }
  }

  async function modify() {
    if (!selectedId) return setError('Selecciona primero un activo de la tabla.');
    try {
      const item = await api(`/activos-fijos/${selectedId}/formulario`);
      setForm({ ...blank(), ...Object.fromEntries(Object.entries(item).map(([key, value]) => [key, value == null ? '' : String(value)])) });
      setMode('edit'); setError('');
    } catch (e) { setError(e.message); }
  }

  async function remove() {
    if (!selectedId) return setError('Selecciona un activo de la tabla para eliminarlo.');
    try { await api(`/activos-fijos/${selectedId}`, { method: 'DELETE' }); resetNew(); await reload(); }
    catch (e) { setError(e.message); }
  }

  const duplicate = () => {
    if (!selectedId) return setError('Selecciona un activo para duplicar sus datos.');
    setForm(old => ({ ...old, codigo: '', codigoAdicional: '', estado: 'ELABORADO' }));
    setSelectedId(''); setMode('new'); setError('');
  };
  const nav = direction => {
    if (!rows.length) return;
    const i = rows.findIndex(r => String(r.id) === String(selectedId));
    const next = direction === 'first' ? rows[0] : direction === 'last' ? rows[rows.length - 1]
      : rows[Math.max(0, Math.min(rows.length - 1, (i < 0 ? 0 : i) + direction))];
    chooseAsset(next.id);
  };
  const cancellation = () => selectedId ? chooseAsset(selectedId) : resetNew();
  async function approve() {
    if (!selectedId) return;
    try { await api(`/activos-fijos/${selectedId}/aprobar`, { method: 'PATCH' }); setError('Activo aprobado.'); await reload(); await chooseAsset(selectedId); }
    catch (e) { setError(e.message); }
  }
  async function saveTransfer(e) {
    e.preventDefault();
    try {
      await api('/transferencias', { method: 'POST', body: JSON.stringify({
        activo: { id: Number(selectedId) }, oficinaOrigen: { id: Number(form.oficinaId) },
        oficinaDestino: { id: Number(transfer.oficinaDestinoId) }, responsableOrigen: { id: Number(form.responsableId) },
        responsableDestino: { id: Number(transfer.responsableDestinoId) }, fecha: transfer.fecha,
        observacion: transfer.observacion.trim() || null
      }) });
      setTransferOpen(false); setTransfer({ oficinaDestinoId: '', responsableDestinoId: '', fecha: '', observacion: '' });
      setError('Transferencia guardada.'); await reload();
    } catch (e) { setError(e.message); }
  }

  return <section className="asset-win asset-record-window">
    <div className="win-caption">ADMINISTRACION DE ACTIVOS FIJOS</div>
    <div className="win-unit">UNIDAD: SIS　　INGENIERÍA DE SISTEMAS</div>
    <h2>ACTIVOS FIJOS</h2>
    {error && <p className="form-error">{error}</p>}
    <form className="asset-record" onSubmit={save}>
      <div className="asset-record-main">
        <div className="asset-box asset-meta-row">
          <label>CÓDIGO<input required disabled={!canEdit} maxLength="40" value={form.codigo} onChange={e => set('codigo', e.target.value)}/></label>
          <label>CÓDIGO ADI:<input disabled={!canEdit} maxLength="60" value={form.codigoAdicional} onChange={e => set('codigoAdicional', e.target.value)}/></label>
          <label>INCORPORACIÓN<input required disabled={!canEdit} type="date" value={form.fechaIncorporacion} onChange={e => set('fechaIncorporacion', e.target.value)}/></label>
          <label>ÍNDICE UFV<input disabled={!canEdit} type="number" step="0.000001" value={form.indiceUfv} onChange={e => set('indiceUfv', e.target.value)}/></label>
        </div>
        <div className="asset-box asset-detail-box">
          <label className="asset-description">DESCRIPCIÓN<input required disabled={!canEdit} maxLength="300" value={form.descripcion} onChange={e => set('descripcion', e.target.value)}/></label>
          <div className="asset-pick-row">
            <label>GRUPO<select disabled={!canEdit} value={form.grupoId} onChange={e => setForm(old => ({ ...old, grupoId: e.target.value, auxiliarId: '' }))}><option value=""/>{groups.filter(g => g.activo !== false).map(g => <option key={g.id} value={g.id}>{g.nombre}</option>)}</select></label>
            <label className="asset-check">DEPRECIAR<input type="checkbox" checked={!!selectedGroup?.depreciar} disabled/></label>
            <label className="asset-check">ACTUALIZAR<input type="checkbox" checked={!!selectedGroup?.actualizar} disabled/></label>
            <strong className="asset-state">{form.estado || ''}</strong>
          </div>
          <label>AUXILIAR<select disabled={!canEdit || !form.grupoId} value={form.auxiliarId} onChange={e => set('auxiliarId', e.target.value)}><option value=""/>{auxiliaries.map(a => <option key={a.id} value={a.id}>{a.codigo} — {a.nombre}</option>)}</select></label>
          <div className="asset-pick-row">
            <label>OFICINA<select disabled={!canEdit} value={form.oficinaId} onChange={e => setForm(old => ({ ...old, oficinaId: e.target.value, responsableId: '' }))}><option value=""/>{offices.filter(o => Number(o.API_ESTADO) === 1).map(o => <option key={o.id} value={o.id}>{o.NOMOFIC}</option>)}</select></label>
            <label>RESPONSABLE<select disabled={!canEdit || !form.oficinaId} value={form.responsableId} onChange={e => set('responsableId', e.target.value)}><option value=""/>{people.map(p => <option key={p.id} value={p.id}>{p.nombre}</option>)}</select></label>
          </div>
          <label>CARGO<input disabled value={people.find(p => String(p.id) === String(form.responsableId))?.cargo || ''}/></label>
          <div className="asset-pick-row">
            <label>ESTADO ACTIVO<select disabled={!canEdit} required value={form.estadoFisico} onChange={e => set('estadoFisico', e.target.value)}><option value=""/><option>Bueno</option><option>Regular</option><option>Malo</option></select></label>
            <label>ID BIEN<input disabled={!canEdit} maxLength="60" value={form.idBien} onChange={e => set('idBien', e.target.value)}/></label>
          </div>
          <div className="asset-pick-row asset-notes-row">
            <label>OBSERVACIONES<textarea disabled={!canEdit} maxLength="1000" value={form.observaciones} onChange={e => set('observaciones', e.target.value)}/></label>
            <label>ORG. FINANCIADOR<select disabled={!canEdit} value={form.organismoFinanciadorId} onChange={e => set('organismoFinanciadorId', e.target.value)}><option value=""/>{funders.map(o => <option key={o.id} value={o.id}>{o.codigo} — {o.nombre}</option>)}</select></label>
            <label>NRO. CONVENIO<input disabled={!canEdit} maxLength="80" value={form.numeroConvenio} onChange={e => set('numeroConvenio', e.target.value)}/></label>
          </div>
          <div className="asset-values-row">
            <label>COSTO INICIAL<input required disabled={!canEdit} min="0" step="0.01" type="number" value={form.costoInicial} onChange={e => set('costoInicial', e.target.value)}/></label>
            <label>DEP. ACU. INICIAL<input disabled={!canEdit} min="0" step="0.01" type="number" value={form.depreciacionAcumuladaInicial} onChange={e => set('depreciacionAcumuladaInicial', e.target.value)}/></label>
            <label>FACTOR ACTUAL<input disabled={!canEdit} min="0" step="0.000001" type="number" value={form.factorActual} onChange={e => set('factorActual', e.target.value)}/></label>
            <label>VALOR ACTUAL<input disabled={!canEdit} min="0" step="0.01" type="number" value={form.valorActual} onChange={e => set('valorActual', e.target.value)}/></label>
          </div>
        </div>
        <div className="asset-box asset-depreciation-row">
          <label>VIDA<input disabled value={selectedGroup?.vidaUtilAnios ?? form.vidaUtilAnios}/></label><span>Años</span>
          <label>DÍAS<input disabled={!canEdit} min="0" type="number" value={form.vidaUtilDias} onChange={e => set('vidaUtilDias', e.target.value)}/></label>
          <label>% DEPRECIA<input disabled={!canEdit} min="0" max="100" step="0.0001" type="number" value={form.porcentajeDepreciacion} onChange={e => set('porcentajeDepreciacion', e.target.value)}/></label>
          <label>DEP. GESTIÓN<input disabled={!canEdit} min="0" step="0.01" type="number" value={form.depreciacionGestion} onChange={e => set('depreciacionGestion', e.target.value)}/></label>
          <label>DEP. ACUMULADA<input disabled={!canEdit} min="0" step="0.01" type="number" value={form.depreciacionAcumulada} onChange={e => set('depreciacionAcumulada', e.target.value)}/></label>
          <label>VALOR NETO<input disabled={!canEdit} min="0" step="0.01" type="number" value={form.valorNeto} onChange={e => set('valorNeto', e.target.value)}/></label>
        </div>
        <div className="asset-box asset-calculated-row">
          <b>CALCULADOS A:</b><label>FECHA<input disabled={!canEdit} type="date" value={form.fechaCalculo} onChange={e => set('fechaCalculo', e.target.value)}/></label>
          <label>UFV<input disabled={!canEdit} type="number" step="0.000001" value={form.ufvCalculado} onChange={e => set('ufvCalculado', e.target.value)}/></label>
          <button type="button" disabled={!canEdit} onClick={() => set('fechaCalculo', localToday())}>Hoy</button>
        </div>
        <div className="asset-bottom asset-record-bottom">
          <button type="button" disabled={!rows.length} onClick={() => nav('first')}>Primero</button>
          <button type="button" disabled={!rows.length} onClick={() => nav(-1)}>Anterior</button>
          <button type="button" disabled={!rows.length} onClick={() => nav(1)}>Siguiente</button>
          <button type="button" disabled={!rows.length} onClick={() => nav('last')}>Último</button>
          <button type="submit" disabled={!canEdit}>Guardar</button>
          <button type="button" disabled={!selectedId || mode !== 'view'} onClick={approve}>Aprobar</button>
        </div>
      </div>
      <aside className="asset-actions">
        <button type="button" onClick={resetNew}>Nuevo</button>
        <button type="button" disabled={!selectedId || canEdit} onClick={modify}>Modificar</button>
        <button type="button" disabled={!selectedId || canEdit} onClick={duplicate}>Duplicar</button>
        <button type="button" disabled={!selectedId || canEdit} onClick={() => { setTransfer({ oficinaDestinoId: '', responsableDestinoId: '', fecha: '', observacion: '' }); setTransferOpen(true); }}>Transferir</button>
        <button type="button" onClick={() => { setSearch(''); setSearchOpen(true); }}>Buscar</button>
        <button type="button" disabled={!selectedId || canEdit} onClick={remove}>Eliminar</button>
        <button type="button" onClick={cancellation}>Cancelar</button>
        <button type="button" onClick={() => history.back()}>Salir</button>
      </aside>
    </form>
    {searchOpen && <div className="modal-shade"><div className="modal-form asset-search-modal"><h3>BUSCAR ACTIVO FIJO</h3><label>Código o descripción<input autoFocus value={search} onChange={e => setSearch(e.target.value)}/></label><div className="asset-search-results">{filteredRows.map(row => <button type="button" key={row.id} onClick={() => { setSearchOpen(false); chooseAsset(row.id); }}>{row.codigo} — {row.descripcion}</button>)}{!filteredRows.length && <p>No hay activos que coincidan.</p>}</div><button type="button" onClick={() => setSearchOpen(false)}>Cerrar</button></div></div>}
    {transferOpen && <div className="modal-shade"><form className="modal-form" onSubmit={saveTransfer}><h3>TRANSFERIR ACTIVO {form.codigo}</h3><label>Oficina destino<select required value={transfer.oficinaDestinoId} onChange={e => setTransfer({ ...transfer, oficinaDestinoId: e.target.value, responsableDestinoId: '' })}><option value=""/>{offices.filter(o => Number(o.API_ESTADO) === 1 && String(o.id) !== String(form.oficinaId)).map(o => <option key={o.id} value={o.id}>{o.NOMOFIC}</option>)}</select></label><label>Responsable destino<select required disabled={!transfer.oficinaDestinoId} value={transfer.responsableDestinoId} onChange={e => setTransfer({ ...transfer, responsableDestinoId: e.target.value })}><option value=""/>{staff.filter(p => p.activo !== false && String(p.oficina?.id) === String(transfer.oficinaDestinoId)).map(p => <option key={p.id} value={p.id}>{p.nombre}</option>)}</select></label><label>Fecha<input required type="date" value={transfer.fecha} onChange={e => setTransfer({ ...transfer, fecha: e.target.value })}/></label><label>Observación<textarea value={transfer.observacion} onChange={e => setTransfer({ ...transfer, observacion: e.target.value })}/></label><button type="submit">Guardar transferencia</button><button type="button" onClick={() => setTransferOpen(false)}>Cancelar</button></form></div>}
  </section>;
}
