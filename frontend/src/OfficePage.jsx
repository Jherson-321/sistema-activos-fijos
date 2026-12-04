import { useState } from 'react';

const DEPARTMENTS = [
  ['BEN', 'Beni'], ['CHQ', 'Chuquisaca'], ['CBB', 'Cochabamba'],
  ['LPZ', 'La Paz'], ['ORU', 'Oruro'], ['PAN', 'Pando'],
  ['PTS', 'Potosí'], ['SCZ', 'Santa Cruz'], ['TJA', 'Tarija'],
];
const entityCode = offices => offices[0]?.ENTIDAD || '143';
const officeName = office => office?.NOMOFIC || '';
const officeObservation = office => office?.OBSERV || '';
const officeActive = office => Number(office?.API_ESTADO) === 1;

export default function OfficePage({ offices, staff, units, reload, api, onExit }) {
  const [officeId, setOfficeId] = useState('');
  const [officeForm, setOfficeForm] = useState(null);
  const [personId, setPersonId] = useState(null);
  const [personForm, setPersonForm] = useState(null);
  const [error, setError] = useState('');
  const defaultUnit = units.find(unit => unit.codigo === 'SIS') || units[0];
  const current = offices.find(office => String(office.id) === String(officeId)) || offices[0] || null;
  const people = staff.filter(person => String(person.oficina?.id) === String(current?.id));
  const unitCode = officeForm?.unitCode || defaultUnit?.codigo;
  const usedCodes = offices.filter(office => office.UNIDAD === unitCode).map(office => Number(office.CODOFIC)).filter(Number.isFinite);
  const nextCode = officeForm?.mode === 'edit' && officeForm.unitCode === current?.UNIDAD
    ? officeForm.code
    : String(Math.max(0, ...usedCodes) + 1);

  function startOffice() {
    setPersonForm(null);
    setOfficeForm({ mode: 'new', name: '', observation: '', unitCode: defaultUnit?.codigo || '' });
  }

  function editOffice() {
    if (!current) return;
    setPersonForm(null);
    setOfficeForm({ id: current.id, mode: 'edit', code: String(current.CODOFIC), name: officeName(current), observation: officeObservation(current), unitCode: current.UNIDAD });
  }

  async function saveOffice(event) {
    event.preventDefault();
    try {
      const body = { ENTIDAD: current?.ENTIDAD || entityCode(offices), UNIDAD: officeForm.unitCode, NOMOFIC: officeForm.name.trim(), OBSERV: officeForm.observation.trim() };
      const saved = await api(officeForm.mode === 'edit' ? `/oficinas/${officeForm.id}` : '/oficinas', { method: officeForm.mode === 'edit' ? 'PUT' : 'POST', body: JSON.stringify(body) });
      setOfficeId(String(saved.id));
      setOfficeForm(null);
      setError('');
      await reload();
    } catch (e) {
      if (e.message === 'El nombre de la oficina ya fue registrado.') window.alert(e.message);
      setError(e.message);
    }
  }

  function startPerson() {
    if (!current) return;
    setOfficeForm(null);
    setPersonId(null);
    setPersonForm({ mode: 'new', nombre: '', cargo: '', ci: '', expedido: '', oficinaId: current.id });
  }

  function editPerson() {
    const person = people.find(item => String(item.id) === String(personId));
    if (person) setPersonForm({ id: person.id, mode: 'edit', nombre: person.nombre || '', cargo: person.cargo || '', ci: person.ci || '', expedido: person.expedido || '', oficinaId: current.id });
  }

  async function savePerson(event) {
    event.preventDefault();
    try {
      const body = { nombre: personForm.nombre.trim(), cargo: personForm.cargo.trim(), ci: personForm.ci.trim(), expedido: personForm.expedido, activo: true, oficina: { id: Number(personForm.oficinaId) } };
      const saved = await api(personForm.mode === 'edit' ? `/responsables/${personForm.id}` : '/responsables', { method: personForm.mode === 'edit' ? 'PUT' : 'POST', body: JSON.stringify(body) });
      setPersonId(saved.id);
      setPersonForm(null);
      setError('');
      await reload();
    } catch (e) { setError(e.message); }
  }

  async function setState(type, id, active) {
    try {
      await api(`/${type}/${id}/${active ? 'activar' : 'inactivar'}`, { method: 'PATCH' });
      setError('');
      await reload();
    } catch (e) { setError(e.message); }
  }

  const updatePerson = (key, value) => setPersonForm(old => ({ ...old, [key]: value }));
  const selectedPerson = people.find(person => String(person.id) === String(personId));
  const canEditPerson = !!selectedPerson && !personForm;

  return <section className="office-win">
    <div className="win-caption">OFICINA</div>
    <div className="win-unit">UNIDAD: SIS　　INGENIERÍA DE SISTEMAS</div>
    <h2>OFICINA</h2>
    {error && <p className="form-error">{error}</p>}
    {!officeForm && <p className="entry-hint">Pulsa Nuevo para registrar una oficina o selecciona una para modificarla. Guarda la oficina antes de agregar responsables.</p>}
    <form id="office-form" className="office-edit" onSubmit={saveOffice}>
      <div className="office-fields">
        <label>Oficina<div className="office-identity">
          <input className="office-code" aria-label="Código de oficina" value={officeForm ? nextCode : current?.CODOFIC ?? ''} readOnly />
          {officeForm ? <input aria-label="Nombre de oficina" required maxLength="65" value={officeForm.name} onChange={e => setOfficeForm({ ...officeForm, name: e.target.value })} /> : <select aria-label="Seleccionar oficina" value={current?.id || ''} onChange={e => { setOfficeId(e.target.value); setPersonId(null); setPersonForm(null); }}><option value="" />{offices.map(office => <option key={office.id} value={office.id}>{officeName(office)}</option>)}</select>}
          <span className="office-state">{officeForm ? officeForm.mode === 'new' ? 'INACTIVO' : officeActive(current) ? 'ACTIVO' : 'INACTIVO' : current ? officeActive(current) ? 'ACTIVO' : 'INACTIVO' : ''}</span>
        </div></label>
        <label>Observación<textarea readOnly={!officeForm} value={officeForm?.observation ?? officeObservation(current)} onChange={e => setOfficeForm({ ...officeForm, observation: e.target.value })} /></label>
      </div>
      <div className="office-top-actions">
        <button type="button" onClick={startOffice}>Nuevo</button>
        <button type="button" disabled={!current || !!officeForm} onClick={editOffice}>Modificar</button>
        <button type="button" disabled={!current || !!officeForm || officeActive(current)} onClick={() => setState('oficinas', current.id, true)}>Activar</button>
        <button type="button" disabled={!current || !!officeForm || !officeActive(current)} onClick={() => setState('oficinas', current.id, false)}>Inactivar</button>
      </div>
      {officeForm && <label className="office-unit-choice">Unidad<select required value={officeForm.unitCode} onChange={e => setOfficeForm({ ...officeForm, unitCode: e.target.value })}>{units.map(unit => <option key={unit.id} value={unit.codigo}>{unit.codigo} — {unit.descripcion}</option>)}</select></label>}
    </form>

    <form className="office-people-form" onSubmit={savePerson}>
      <div className="staff-grid office-staff-grid"><table><thead><tr><th>Cod.</th><th>Responsable</th><th>Cargo</th><th>CI</th><th>Expedido</th><th>Estado</th></tr></thead><tbody>
        {personForm?.mode === 'new' && <tr className="editing-row"><td>Automático</td><td><input required maxLength="160" value={personForm.nombre} onChange={e => updatePerson('nombre', e.target.value)} /></td><td><input required maxLength="100" value={personForm.cargo} onChange={e => updatePerson('cargo', e.target.value)} /></td><td><input required maxLength="30" value={personForm.ci} onChange={e => updatePerson('ci', e.target.value)} /></td><td><select required value={personForm.expedido} onChange={e => updatePerson('expedido', e.target.value)}><option value="">Seleccione</option>{DEPARTMENTS.map(([code, name]) => <option key={code} value={code}>{code} — {name}</option>)}</select></td><td>ACTIVO</td></tr>}
        {people.map(person => personForm?.mode === 'edit' && String(personForm.id) === String(person.id) ? <tr key={person.id} className="editing-row"><td>{person.id}</td><td><input required value={personForm.nombre} onChange={e => updatePerson('nombre', e.target.value)} /></td><td><input required value={personForm.cargo} onChange={e => updatePerson('cargo', e.target.value)} /></td><td><input required value={personForm.ci} onChange={e => updatePerson('ci', e.target.value)} /></td><td><select required value={personForm.expedido} onChange={e => updatePerson('expedido', e.target.value)}>{DEPARTMENTS.map(([code, name]) => <option key={code} value={code}>{code} — {name}</option>)}</select></td><td>EDITANDO</td></tr> : <tr key={person.id} className={String(personId) === String(person.id) ? 'selected-row' : ''} onClick={() => { setPersonId(person.id); setPersonForm(null); }}><td>{person.id}</td><td>{person.nombre}</td><td>{person.cargo}</td><td>{person.ci}</td><td>{person.expedido}</td><td>{person.activo === false ? 'INACTIVO' : 'ACTIVO'}</td></tr>)}
        {Array.from({ length: Math.max(5, 8 - people.length - (personForm?.mode === 'new' ? 1 : 0)) }).map((_, index) => <tr key={`blank-${index}`}><td>&nbsp;</td><td /><td /><td /><td /><td /></tr>)}
      </tbody></table></div>
      <div className="office-bottom">
        <button type="button" disabled={!canEditPerson || selectedPerson.activo !== false} onClick={() => setState('responsables', selectedPerson.id, true)}>Activar</button>
        <button type="button" disabled={!canEditPerson || selectedPerson.activo === false} onClick={() => setState('responsables', selectedPerson.id, false)}>Inactivar</button>
        <button type="button" disabled={!current || !!officeForm || !!personForm} onClick={startPerson}>Nuevo</button>
        <button type="button" disabled={!canEditPerson} onClick={editPerson}>Modificar</button>
        {officeForm ? <button type="button" onClick={() => document.getElementById('office-form')?.requestSubmit()}>Guardar</button> : <button type={personForm ? 'submit' : 'button'} disabled={!personForm}>Guardar</button>}
        <button type="button" onClick={() => { setPersonForm(null); setOfficeForm(null); setError(''); }}>Deshacer</button>
        <button type="button" onClick={() => onExit?.()}>Salir</button>
      </div>
    </form>
  </section>;
}
