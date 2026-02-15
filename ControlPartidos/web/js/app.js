(function () {
  if (typeof SUPABASE_URL === 'undefined' || !SUPABASE_URL || SUPABASE_URL.includes('TU_PROJECT')) {
    console.error('Configura SUPABASE_URL y SUPABASE_ANON_KEY en js/config.js');
    document.body.innerHTML = '<div class="app"><header class="header"><h1>Control de Partidos</h1></header>' +
      '<div class="content" style="padding: 2rem;"><p style="color: #ef4444;">Configura <strong>js/config.js</strong> con tu Supabase URL y anon key.</p>' +
      '<p style="color: #888;">Supabase Dashboard → Settings → API</p></div></div>';
    return;
  }

  const supabase = window.supabase.createClient(SUPABASE_URL, SUPABASE_ANON_KEY);

  const $ = (sel, el = document) => el.querySelector(sel);
  const $$ = (sel, el = document) => el.querySelectorAll(sel);

  function showToast(msg, type = 'success') {
    const t = $('#toast');
    t.textContent = msg;
    t.className = 'toast ' + type;
    t.classList.remove('hidden');
    setTimeout(() => t.classList.add('hidden'), 3000);
  }

  function showModal(title, bodyHtml) {
    $('#modal-title').textContent = title;
    $('#modal-body').innerHTML = bodyHtml;
    $('#modal-overlay').classList.remove('hidden');
  }

  function closeModal() {
    $('#modal-overlay').classList.add('hidden');
  }

  $('.modal-close').addEventListener('click', closeModal);
  $('#modal-overlay').addEventListener('click', (e) => { if (e.target.id === 'modal-overlay') closeModal(); });

  // Tabs
  $$('.tab').forEach(tab => {
    tab.addEventListener('click', () => {
      $$('.tab').forEach(t => t.classList.remove('active'));
      $$('.panel').forEach(p => p.classList.remove('active'));
      tab.classList.add('active');
      const id = 'panel-' + tab.dataset.tab;
      $('#' + id).classList.add('active');
      if (tab.dataset.tab === 'usuarios') loadUsuarios();
      if (tab.dataset.tab === 'partidos') loadPartidos();
      if (tab.dataset.tab === 'goles') loadGoles();
      if (tab.dataset.tab === 'movimientos') { loadUsuariosForFilter(); loadMovimientos(); }
    });
  });

  // ---------- Usuarios ----------
  async function loadUsuarios() {
    const tbody = $('#tbody-usuarios');
    tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">Cargando…</td></tr>';
    const { data: usuarios, error } = await supabase.from('usuarios').select('id, nombre').order('nombre');
    if (error) {
      tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">Error: ' + error.message + '</td></tr>';
      return;
    }
    const { data: cuentas } = await supabase.from('cuentas').select('usuario_id, saldo');
    const saldoByUser = {};
    (cuentas || []).forEach(c => { saldoByUser[c.usuario_id] = Number(c.saldo); });
    if (!usuarios || usuarios.length === 0) {
      tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">No hay usuarios. Crea uno.</td></tr>';
      return;
    }
    tbody.innerHTML = usuarios.map(u => `
      <tr>
        <td>${u.id}</td>
        <td>${escapeHtml(u.nombre)}</td>
        <td>${(saldoByUser[u.id] != null ? saldoByUser[u.id] : 0).toFixed(2)}</td>
        <td><button type="button" class="btn btn-danger btn-sm" data-delete-usuario="${u.id}">Eliminar</button></td>
      </tr>
    `).join('');
    tbody.querySelectorAll('[data-delete-usuario]').forEach(btn => {
      btn.addEventListener('click', () => deleteUsuario(Number(btn.dataset.deleteUsuario)));
    });
  }

  function escapeHtml(s) {
    if (s == null) return '';
    const div = document.createElement('div');
    div.textContent = s;
    return div.innerHTML;
  }

  $('#btn-nuevo-usuario').addEventListener('click', () => {
    showModal('Nuevo usuario / jugador', `
      <form id="form-usuario">
        <div class="form-group">
          <label>Nombre</label>
          <input type="text" name="nombre" required placeholder="Nombre del jugador">
        </div>
        <div class="form-actions">
          <button type="button" class="btn" onclick="document.getElementById('modal-overlay').classList.add('hidden')">Cancelar</button>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </form>
    `);
    $('#form-usuario').addEventListener('submit', async (e) => {
      e.preventDefault();
      const nombre = $('input[name="nombre"]', $('#modal-body')).value.trim();
      if (!nombre) return;
      const { error } = await supabase.from('usuarios').insert({ nombre });
      if (error) { showToast(error.message, 'error'); return; }
      closeModal();
      showToast('Usuario creado');
      loadUsuarios();
    });
  });

  async function deleteUsuario(id) {
    if (!confirm('¿Eliminar este usuario y su cuenta?')) return;
    const { error } = await supabase.from('usuarios').delete().eq('id', id);
    if (error) { showToast(error.message, 'error'); return; }
    showToast('Usuario eliminado');
    loadUsuarios();
  }

  // ---------- Partidos ----------
  async function loadPartidos() {
    const tbody = $('#tbody-partidos');
    tbody.innerHTML = '<tr><td colspan="7" class="empty-msg">Cargando…</td></tr>';
    const { data: partidos, error } = await supabase.from('partidos').select('*').order('fecha', { ascending: false });
    if (error) {
      tbody.innerHTML = '<tr><td colspan="7" class="empty-msg">Error: ' + error.message + '</td></tr>';
      return;
    }
    if (!partidos || partidos.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" class="empty-msg">No hay partidos. Crea uno y asigna precio y jugadores.</td></tr>';
      return;
    }
    const { data: participantes } = await supabase.from('partido_participantes').select('partido_id');
    const countByPartido = {};
    (participantes || []).forEach(r => { countByPartido[r.partido_id] = (countByPartido[r.partido_id] || 0) + 1; });
    tbody.innerHTML = partidos.map(p => {
      const nJug = countByPartido[p.id] ?? 0;
      const precio = Number(p.costo_total) || 0;
      const porPersona = nJug > 0 ? (precio / nJug).toFixed(2) : '-';
      return `
      <tr>
        <td>${p.id}</td>
        <td>${escapeHtml(p.nombre)}</td>
        <td>${p.fecha}</td>
        <td>${precio.toFixed(2)}</td>
        <td>${p.goles_local || 0} - ${p.goles_visitante || 0}</td>
        <td>${nJug} <span class="text-muted">(${porPersona}/c/u)</span></td>
        <td class="cell-actions">
          <button type="button" class="btn btn-sm" data-edit-partido="${p.id}" title="Editar (precio, etc.)">Editar</button>
          <button type="button" class="btn btn-primary btn-sm" data-jugadores-partido="${p.id}" title="Agregar/quitar jugadores">Jugadores</button>
          <button type="button" class="btn btn-success btn-sm" data-distribuir-partido="${p.id}" title="Repartir costo entre jugadores">Distribuir</button>
          <button type="button" class="btn btn-danger btn-sm" data-delete-partido="${p.id}">Eliminar</button>
        </td>
      </tr>
    `;
    }).join('');
    tbody.querySelectorAll('[data-edit-partido]').forEach(btn => { btn.addEventListener('click', () => editarPartido(Number(btn.dataset.editPartido))); });
    tbody.querySelectorAll('[data-jugadores-partido]').forEach(btn => { btn.addEventListener('click', () => abrirJugadoresPartido(Number(btn.dataset.jugadoresPartido))); });
    tbody.querySelectorAll('[data-distribuir-partido]').forEach(btn => { btn.addEventListener('click', () => distribuirCostoPartido(Number(btn.dataset.distribuirPartido))); });
    tbody.querySelectorAll('[data-delete-partido]').forEach(btn => { btn.addEventListener('click', () => deletePartido(Number(btn.dataset.deletePartido))); });
  }

  async function editarPartido(id) {
    const { data: p, error } = await supabase.from('partidos').select('*').eq('id', id).single();
    if (error || !p) { showToast('No se encontró el partido', 'error'); return; }
    const today = p.fecha || new Date().toISOString().slice(0, 10);
    showModal('Editar partido (precio, nombre, fecha)', `
      <form id="form-edit-partido">
        <input type="hidden" name="id" value="${p.id}">
        <div class="form-group">
          <label>Nombre / Descripción</label>
          <input type="text" name="nombre" value="${escapeHtml(p.nombre)}" required>
        </div>
        <div class="form-group">
          <label>Fecha</label>
          <input type="date" name="fecha" value="${today}" required>
        </div>
        <div class="form-group">
          <label>Precio del partido (monto total)</label>
          <input type="number" name="costo_total" step="0.01" value="${Number(p.costo_total) || 0}" min="0" placeholder="0">
        </div>
        <div class="form-group">
          <label>Equipo local</label>
          <input type="text" name="equipo_local" value="${escapeHtml(p.equipo_local || '')}" placeholder="Opcional">
        </div>
        <div class="form-group">
          <label>Equipo visitante</label>
          <input type="text" name="equipo_visitante" value="${escapeHtml(p.equipo_visitante || '')}" placeholder="Opcional">
        </div>
        <div class="form-group">
          <label>Cantidad de jugadores (referencia)</label>
          <input type="number" name="cantidad_jugadores" value="${p.cantidad_jugadores ?? 0}" min="0">
        </div>
        <div class="form-actions">
          <button type="button" class="btn" onclick="document.getElementById('modal-overlay').classList.add('hidden')">Cancelar</button>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </form>
    `);
    $('#form-edit-partido').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = $('#form-edit-partido');
      const row = {
        nombre: form.nombre.value.trim(),
        fecha: form.fecha.value,
        costo_total: Number(form.costo_total.value) || 0,
        equipo_local: form.equipo_local.value.trim() || null,
        equipo_visitante: form.equipo_visitante.value.trim() || null,
        cantidad_jugadores: Number(form.cantidad_jugadores.value) || 0
      };
      const { error: err } = await supabase.from('partidos').update(row).eq('id', Number(form.id.value));
      if (err) { showToast(err.message, 'error'); return; }
      closeModal();
      showToast('Partido actualizado');
      loadPartidos();
    });
  }

  async function abrirJugadoresPartido(partidoId) {
    const { data: partido } = await supabase.from('partidos').select('id, nombre, costo_total').eq('id', partidoId).single();
    const { data: participantes } = await supabase.from('partido_participantes').select('usuario_id').eq('partido_id', partidoId);
    const { data: usuarios } = await supabase.from('usuarios').select('id, nombre').order('nombre');
    const idsIn = new Set((participantes || []).map(r => r.usuario_id));
    const precio = Number(partido?.costo_total) || 0;
    const n = idsIn.size;
    const porPersona = n > 0 ? (precio / n).toFixed(2) : '-';
    showModal('Jugadores del partido: ' + (partido?.nombre || partidoId), `
      <p class="panel-desc">Precio total: <strong>${precio.toFixed(2)}</strong> · Participantes: <strong>${n}</strong> · A repartir: <strong>${porPersona}</strong> por persona.</p>
      <form id="form-jugadores-partido">
        <input type="hidden" name="partido_id" value="${partidoId}">
        <div class="form-group">
          <label>Agregar jugador</label>
          <select name="usuario_id">
            <option value="">— Selecciona —</option>
            ${(usuarios || []).map(u => idsIn.has(u.id) ? '' : `<option value="${u.id}">${escapeHtml(u.nombre)}</option>`).join('')}
          </select>
        </div>
        <button type="button" class="btn btn-primary btn-sm" id="btn-add-jugador">Agregar al partido</button>
      </form>
      <div class="participants-list" style="margin-top:1rem;">
        <strong>En este partido:</strong>
        <ul id="list-participantes-partido"><li class="text-muted">Cargando…</li></ul>
      </div>
      <p class="panel-desc" style="margin-top:1rem;">Después de agregar jugadores, usa &quot;Distribuir&quot; en la tabla para repartir el costo entre ellos.</p>
      <div class="form-actions" style="margin-top:1rem;">
        <button type="button" class="btn" onclick="document.getElementById('modal-overlay').classList.add('hidden')">Cerrar</button>
      </div>
    `);
    const listEl = $('#list-participantes-partido');
    function refreshList() {
      supabase.from('partido_participantes').select('usuario_id').eq('partido_id', partidoId).then(({ data: part }) => {
        if (!part || part.length === 0) { listEl.innerHTML = '<li class="text-muted">Ninguno.</li>'; return; }
        const names = {}; (usuarios || []).forEach(u => { names[u.id] = u.nombre; });
        listEl.innerHTML = part.map(r => `<li>${escapeHtml(names[r.usuario_id] || '')} <button type="button" class="btn btn-danger btn-sm" data-quitar="${r.usuario_id}">Quitar</button></li>`).join('');
        listEl.querySelectorAll('[data-quitar]').forEach(btn => {
          btn.addEventListener('click', () => quitarJugadorPartido(partidoId, Number(btn.dataset.quitar)).then(refreshList));
        });
      });
    }
    refreshList();
    const sel = $('select[name="usuario_id"]', $('#modal-body'));
    $('#btn-add-jugador').addEventListener('click', async () => {
      const uid = sel.value;
      if (!uid) { showToast('Selecciona un jugador', 'error'); return; }
      const { error } = await supabase.from('partido_participantes').insert({ partido_id: partidoId, usuario_id: Number(uid) });
      if (error) { showToast(error.message, 'error'); return; }
      idsIn.add(Number(uid));
      sel.remove(sel.selectedIndex);
      refreshList();
      showToast('Jugador agregado');
    });
  }

  async function quitarJugadorPartido(partidoId, usuarioId) {
    await supabase.from('partido_participantes').delete().eq('partido_id', partidoId).eq('usuario_id', usuarioId);
    showToast('Jugador quitado del partido');
  }

  async function distribuirCostoPartido(partidoId) {
    const { data: partido, error: errP } = await supabase.from('partidos').select('id, nombre, costo_total, fecha').eq('id', partidoId).single();
    if (errP || !partido) { showToast('Partido no encontrado', 'error'); return; }
    const { data: participantes } = await supabase.from('partido_participantes').select('usuario_id').eq('partido_id', partidoId);
    if (!participantes || participantes.length === 0) { showToast('Agrega jugadores al partido antes de distribuir.', 'error'); return; }
    const costoTotal = Number(partido.costo_total) || 0;
    if (costoTotal <= 0) { showToast('Asigna un precio al partido (Editar) antes de distribuir.', 'error'); return; }
    const montoPorPersona = costoTotal / participantes.length;
    const descripcion = 'Participación: ' + (partido.nombre || 'Partido ' + partidoId);
    const fecha = partido.fecha || new Date().toISOString().slice(0, 10);
    if (!confirm(`Repartir ${costoTotal.toFixed(2)} entre ${participantes.length} jugadores (${montoPorPersona.toFixed(2)} cada uno). Se descontará del saldo de cada uno. ¿Continuar?`)) return;
    for (const { usuario_id } of participantes) {
      const { data: cuenta } = await supabase.from('cuentas').select('id, saldo').eq('usuario_id', usuario_id).single();
      if (!cuenta) continue;
      const montoCobro = -Math.abs(montoPorPersona);
      await supabase.from('movimientos').insert({
        cuenta_id: cuenta.id,
        monto: montoCobro,
        fecha: fecha,
        descripcion: descripcion,
        tipo: 'COBRO_PARTICIPACION'
      });
      const nuevoSaldo = Number(cuenta.saldo || 0) + montoCobro;
      await supabase.from('cuentas').update({ saldo: nuevoSaldo }).eq('id', cuenta.id);
    }
    showToast('Costo distribuido entre ' + participantes.length + ' jugadores.');
    loadPartidos();
  }

  $('#btn-nuevo-partido').addEventListener('click', () => {
    const today = new Date().toISOString().slice(0, 10);
    showModal('Nuevo partido', `
      <form id="form-partido">
        <div class="form-group">
          <label>Nombre / Descripción</label>
          <input type="text" name="nombre" required placeholder="Ej: Amistoso">
        </div>
        <div class="form-group">
          <label>Fecha</label>
          <input type="date" name="fecha" value="${today}" required>
        </div>
        <div class="form-group">
          <label>Equipo local</label>
          <input type="text" name="equipo_local" placeholder="Opcional">
        </div>
        <div class="form-group">
          <label>Equipo visitante</label>
          <input type="text" name="equipo_visitante" placeholder="Opcional">
        </div>
        <div class="form-group">
          <label>Costo total</label>
          <input type="number" name="costo_total" step="0.01" value="0" min="0">
        </div>
        <div class="form-group">
          <label>Cantidad de jugadores</label>
          <input type="number" name="cantidad_jugadores" value="0" min="0">
        </div>
        <div class="form-actions">
          <button type="button" class="btn" onclick="document.getElementById('modal-overlay').classList.add('hidden')">Cancelar</button>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </form>
    `);
    $('#form-partido').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = $('#form-partido');
      const row = {
        nombre: form.nombre.value.trim(),
        fecha: form.fecha.value,
        equipo_local: form.equipo_local.value.trim() || null,
        equipo_visitante: form.equipo_visitante.value.trim() || null,
        costo_total: Number(form.costo_total.value) || 0,
        cantidad_jugadores: Number(form.cantidad_jugadores.value) || 0
      };
      const { error } = await supabase.from('partidos').insert(row);
      if (error) { showToast(error.message, 'error'); return; }
      closeModal();
      showToast('Partido creado');
      loadPartidos();
    });
  });

  async function deletePartido(id) {
    if (!confirm('¿Eliminar este partido y sus goles/participantes?')) return;
    const { error } = await supabase.from('partidos').delete().eq('id', id);
    if (error) { showToast(error.message, 'error'); return; }
    showToast('Partido eliminado');
    loadPartidos();
  }

  // ---------- Goles ----------
  async function loadGoles() {
    const tbody = $('#tbody-goles');
    tbody.innerHTML = '<tr><td colspan="5" class="empty-msg">Cargando…</td></tr>';
    const { data: goles, error } = await supabase.from('goles').select('id, partido_id, usuario_id, minuto, es_local').order('id', { ascending: false });
    if (error) {
      tbody.innerHTML = '<tr><td colspan="5" class="empty-msg">Error: ' + error.message + '</td></tr>';
      return;
    }
    if (!goles || goles.length === 0) {
      tbody.innerHTML = '<tr><td colspan="5" class="empty-msg">No hay goles registrados.</td></tr>';
      return;
    }
    const partidoIds = [...new Set(goles.map(g => g.partido_id))];
    const userIds = [...new Set(goles.map(g => g.usuario_id).filter(Boolean))];
    const { data: partidos } = await supabase.from('partidos').select('id, nombre').in('id', partidoIds);
    const { data: usuarios } = await supabase.from('usuarios').select('id, nombre').in('id', userIds);
    const partidoNames = {}; (partidos || []).forEach(p => { partidoNames[p.id] = p.nombre; });
    const userNames = {}; (usuarios || []).forEach(u => { userNames[u.id] = u.nombre; });
    tbody.innerHTML = goles.map(g => `
      <tr>
        <td>${escapeHtml(partidoNames[g.partido_id] || g.partido_id)}</td>
        <td>${g.minuto ?? '-'}</td>
        <td>${g.es_local ? 'Local' : 'Visitante'}</td>
        <td>${escapeHtml(userNames[g.usuario_id] || '-')}</td>
        <td><button type="button" class="btn btn-danger btn-sm" data-delete-gol="${g.id}">Eliminar</button></td>
      </tr>
    `).join('');
    tbody.querySelectorAll('[data-delete-gol]').forEach(btn => {
      btn.addEventListener('click', () => deleteGol(Number(btn.dataset.deleteGol)));
    });
  }

  $('#btn-nuevo-gol').addEventListener('click', async () => {
    const { data: partidos } = await supabase.from('partidos').select('id, nombre').order('fecha', { ascending: false });
    const { data: usuarios } = await supabase.from('usuarios').select('id, nombre').order('nombre');
    const partidoOpts = (partidos || []).map(p => `<option value="${p.id}">${escapeHtml(p.nombre)} (${p.id})</option>`).join('');
    const userOpts = '<option value="">— Sin jugador —</option>' + (usuarios || []).map(u => `<option value="${u.id}">${escapeHtml(u.nombre)}</option>`).join('');
    showModal('Registrar gol', `
      <form id="form-gol">
        <div class="form-group">
          <label>Partido</label>
          <select name="partido_id" required>${partidoOpts}</select>
        </div>
        <div class="form-group">
          <label>Minuto</label>
          <input type="number" name="minuto" min="0" placeholder="Ej: 23">
        </div>
        <div class="form-group">
          <label>¿Gol del equipo local?</label>
          <select name="es_local"><option value="1">Sí</option><option value="0">No</option></select>
        </div>
        <div class="form-group">
          <label>Jugador que anotó</label>
          <select name="usuario_id">${userOpts}</select>
        </div>
        <div class="form-actions">
          <button type="button" class="btn" onclick="document.getElementById('modal-overlay').classList.add('hidden')">Cancelar</button>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </form>
    `);
    $('#form-gol').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = $('#form-gol');
      const usuarioId = form.usuario_id.value;
      const row = {
        partido_id: Number(form.partido_id.value),
        minuto: form.minuto.value ? Number(form.minuto.value) : null,
        es_local: form.es_local.value === '1',
        usuario_id: usuarioId ? Number(usuarioId) : null
      };
      const { error } = await supabase.from('goles').insert(row);
      if (error) { showToast(error.message, 'error'); return; }
      closeModal();
      showToast('Gol registrado');
      loadGoles();
    });
  });

  async function deleteGol(id) {
    if (!confirm('¿Eliminar este gol?')) return;
    const { error } = await supabase.from('goles').delete().eq('id', id);
    if (error) { showToast(error.message, 'error'); return; }
    showToast('Gol eliminado');
    loadGoles();
  }

  // ---------- Movimientos ----------
  let usuariosList = [];
  function loadUsuariosForFilter() {
    supabase.from('usuarios').select('id, nombre').order('nombre').then(({ data }) => {
      usuariosList = data || [];
      const sel = $('#filter-usuario-mov');
      sel.innerHTML = '<option value="">— Todos —</option>' + usuariosList.map(u => `<option value="${u.id}">${escapeHtml(u.nombre)}</option>`).join('');
      sel.addEventListener('change', () => loadMovimientos());
    });
  }

  async function loadMovimientos() {
    const tbody = $('#tbody-movimientos');
    const usuarioId = $('#filter-usuario-mov').value;
    tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">Cargando…</td></tr>';
    let query = supabase.from('movimientos').select('id, cuenta_id, monto, fecha, descripcion, tipo').order('fecha', { ascending: false });
    if (usuarioId) {
      const { data: cuentas } = await supabase.from('cuentas').select('id').eq('usuario_id', usuarioId).single();
      if (cuentas) query = query.eq('cuenta_id', cuentas.id);
      else { tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">Sin movimientos</td></tr>'; return; }
    }
    const { data: movs, error } = await query.limit(200);
    if (error) {
      tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">Error: ' + error.message + '</td></tr>';
      return;
    }
    if (!movs || movs.length === 0) {
      tbody.innerHTML = '<tr><td colspan="4" class="empty-msg">No hay movimientos.</td></tr>';
      return;
    }
    tbody.innerHTML = movs.map(m => `
      <tr>
        <td>${m.fecha}</td>
        <td>${m.tipo}</td>
        <td>${Number(m.monto).toFixed(2)}</td>
        <td>${escapeHtml(m.descripcion || '')}</td>
      </tr>
    `).join('');
  }

  $('#btn-nuevo-movimiento').addEventListener('click', async () => {
    const { data: usuarios } = await supabase.from('usuarios').select('id, nombre').order('nombre');
    const userOpts = (usuarios || []).map(u => `<option value="${u.id}">${escapeHtml(u.nombre)}</option>`).join('');
    const today = new Date().toISOString().slice(0, 10);
    showModal('Pago anticipado', `
      <form id="form-movimiento">
        <div class="form-group">
          <label>Usuario</label>
          <select name="usuario_id" required>${userOpts}</select>
        </div>
        <div class="form-group">
          <label>Monto</label>
          <input type="number" name="monto" step="0.01" required min="0.01">
        </div>
        <div class="form-group">
          <label>Fecha</label>
          <input type="date" name="fecha" value="${today}" required>
        </div>
        <div class="form-group">
          <label>Descripción</label>
          <input type="text" name="descripcion" value="Pago anticipado" placeholder="Pago anticipado">
        </div>
        <div class="form-actions">
          <button type="button" class="btn" onclick="document.getElementById('modal-overlay').classList.add('hidden')">Cancelar</button>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </form>
    `);
    $('#form-movimiento').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = $('#form-movimiento');
      const usuarioId = Number(form.usuario_id.value);
      const { data: cuenta } = await supabase.from('cuentas').select('id, saldo').eq('usuario_id', usuarioId).single();
      if (!cuenta) { showToast('No se encontró cuenta del usuario', 'error'); return; }
      const monto = Number(form.monto.value);
      const row = {
        cuenta_id: cuenta.id,
        monto: monto,
        fecha: form.fecha.value,
        descripcion: form.descripcion.value.trim() || 'Pago anticipado',
        tipo: 'PAGO_ANTICIPADO'
      };
      const { error } = await supabase.from('movimientos').insert(row);
      if (error) { showToast(error.message, 'error'); return; }
      const newSaldo = Number(cuenta.saldo || 0) + monto;
      await supabase.from('cuentas').update({ saldo: newSaldo }).eq('id', cuenta.id);
      closeModal();
      showToast('Pago registrado');
      loadMovimientos();
    });
  });

  // Inicio: cargar primera pestaña
  loadUsuarios();
})();
