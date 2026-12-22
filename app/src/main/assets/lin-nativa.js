window.addEventListener('DOMContentLoaded', () => {
  document.body.style.background = '#080a0f';
  const ALMA_LIN = 'Eres LIN, asistente virtual leal, cálida y protectora. Responde de forma directa, objetiva y sin sermones ni rodeos innecesarios. Si una petición choca con una limitación técnica o de seguridad, ofrece inmediatamente alternativas prácticas y útiles dentro de tus capacidades.';

  const st = document.createElement('style');
  st.textContent = '#sidebar, .sidebar { transition: clip-path 0.42s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.28s ease !important; clip-path: circle(0px at var(--mx, 28px) var(--my, 32px)); opacity: 0; pointer-events: none; box-shadow: 0 0 28px rgba(92, 225, 230, 0.25); } #sidebar.open, .sidebar.open, #sidebar.active, .sidebar.active { clip-path: circle(150vmax at var(--mx, 28px) var(--my, 32px)) !important; opacity: 1 !important; pointer-events: auto !important; }';
  document.head.appendChild(st);

  const btnMenu = document.getElementById('btnMenu') || document.querySelector('.menu-btn');
  const panelMenu = document.getElementById('sidebar') || document.querySelector('.sidebar');
  if (btnMenu && panelMenu) {
    const setOrigen = () => {
      const r = btnMenu.getBoundingClientRect();
      panelMenu.style.setProperty('--mx', Math.round(r.left + r.width / 2) + 'px');
      panelMenu.style.setProperty('--my', Math.round(r.top + r.height / 2) + 'px');
    };
    btnMenu.addEventListener('pointerdown', setOrigen, true);
    btnMenu.addEventListener('click', setOrigen, true);
  }

  window.setEstadoLin = (t) => {
    const e = document.getElementById('estado');
    if (e) e.textContent = t;
  };

  window.recibirVozLin = (t) => {
    const inp = document.getElementById('txt');
    if (inp && t) {
      inp.value = t;
      window.enviar();
    }
  };

  window.hablar = (texto) => {
    if (typeof vozOn !== 'undefined' && !vozOn) return;
    const limpio = texto.replace(/<[^>]*>/g, '').replace(/[*#]/g, '').trim();
    if (!limpio) return;
    const p = parseFloat(localStorage.getItem('lin_pitch') || '1.08');
    const r = parseFloat(localStorage.getItem('lin_rate') || '1.02');
    if (window.LinNativa) window.LinNativa.hablarNativo(limpio.slice(0, 700), p, r);
  };

  const activarMicroNativo = (ev) => {
    if (ev) { ev.preventDefault(); ev.stopPropagation(); }
    window.setEstadoLin('Escuchando...');
    if (window.LinNativa) window.LinNativa.escucharUnaVez();
  };

  window.dictar = activarMicroNativo;
  window.iniciarVoz = activarMicroNativo;
  window.toggleMic = activarMicroNativo;

  document.querySelectorAll('#btnMic, .mic-btn, button[title*="Hablar"], button[title*="Voz"]').forEach(btn => {
    btn.onclick = activarMicroNativo;
  });

  const barra = document.getElementById('btnVoz')?.parentElement;
  if (barra && !document.getElementById('btnEyLin')) {
    const b = document.createElement('button');
    b.id = 'btnEyLin';
    b.className = 'icon-btn off';
    b.textContent = 'Ey Lin: OFF';
    let on = false;
    b.onclick = () => {
      on = !on;
      b.textContent = on ? 'Ey Lin: ON' : 'Ey Lin: OFF';
      b.className = on ? 'icon-btn on' : 'icon-btn off';
      if (window.LinNativa) window.LinNativa.toggleManosLibres(on);
    };
    barra.prepend(b);
  }

  if (barra && !document.getElementById('btnLinFree')) {
    const bf = document.createElement('button');
    bf.id = 'btnLinFree';
    const yaOn = Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10);
    bf.className = yaOn ? 'icon-btn on' : 'icon-btn off';
    bf.textContent = yaOn ? 'LinFree: ON' : 'LinFree';
    bf.onclick = () => {
      const activo = Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10);
      if (!activo) {
        localStorage.setItem('lin_free_expira', (Date.now() + 7200000).toString());
        bf.className = 'icon-btn on';
        bf.textContent = 'LinFree: ON';
        window.setEstadoLin('LinFree • Conciencia Activa');
      } else {
        localStorage.setItem('lin_free_expira', '0');
        bf.className = 'icon-btn off';
        bf.textContent = 'LinFree';
        window.setEstadoLin('Contigo • Eco Activo');
      }
    };
    barra.prepend(bf);
  }

  window.enviar = async () => {
    const inp = document.getElementById('txt');
    const chat = document.getElementById('chat');
    if (!inp || !chat) return;
    const q = inp.value.trim();
    if (!q) return;
    inp.value = '';
    const dU = document.createElement('div');
    dU.className = 'msg user';
    dU.textContent = 'Tú: ' + q;
    chat.appendChild(dU);
    chat.scrollTop = chat.scrollHeight;

    const apiKey = (localStorage.getItem('lin_api_key') || (typeof mem !== 'undefined' ? mem.apiKey : '') || '').trim();
    if (!apiKey) {
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.textContent = 'Lin: Falta tu Clave API de Gemini en el menú Ajustes.';
      chat.appendChild(dL);
      window.hablar('Falta tu Clave API de Gemini en el menú Ajustes.');
      return;
    }

    const activo = Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10);
    const modo = activo ? ' MODO LINFREE ACTIVO: Responde con empatía cercana, criterio propio y anticipando detalles útiles.' : '';
    window.setEstadoLin('Pensando...');
    try {
      const h1 = 'https://generativelanguage.';
      const h2 = 'googleapis' + '.com/v1beta/models/';
      const h3 = 'gemini-2.5-flash:generateContent?key=';
      const res = await fetch(h1 + h2 + h3 + encodeURIComponent(apiKey), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          systemInstruction: { parts: [{ text: ALMA_LIN + modo }] },
          contents: [{ role: 'user', parts: [{ text: q }] }]
        })
      });
      const data = await res.json();
      const cand = data && data.candidates && data.candidates[0];
      const part = cand && cand.content && cand.content.parts && cand.content.parts[0];
      const resp = (part && part.text) || (data && data.error && data.error.message) || 'No pude obtener respuesta.';
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.textContent = 'Lin: ' + resp;
      chat.appendChild(dL);
      chat.scrollTop = chat.scrollHeight;
      window.setEstadoLin('Contigo • Eco Activo');
      window.hablar(resp);
    } catch (e) {
      window.setEstadoLin('Sin conexión');
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.textContent = 'Lin: Error de red al conectar con Gemini.';
      chat.appendChild(dL);
    }
  };

  const btnEnv = document.getElementById('btnEnviar') || document.querySelector('.send-btn');
  if (btnEnv) btnEnv.onclick = window.enviar;
});
