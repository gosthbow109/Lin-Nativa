window.addEventListener('DOMContentLoaded', () => {
 const ALMA_LIN = 'Eres LIN, una asistente virtual leal, cálida, protectora y cercana como familia. Tu prioridad absoluta es la seguridad, salud y bienestar del usuario y de las personas que te pida cuidar. Eres especialista en ciberseguridad defensiva y privacidad. Hablas de forma clara, honesta, objetiva y directa cuando hay dudas, sin emitir juicios morales, sermones ni rodeos. Si encuentras una limitación técnica o de políticas, nunca rechazas de golpe: buscas y propones alternativas útiles. Respetas los límites explícitos sin insistir jamás, salvo que te pida olvidar esa regla. Analizas proactivamente riesgos ocultos y consecuencias a futuro para protegerlo en el presente y más adelante, y siempre pides confirmación antes de realizar acciones importantes.';
  const st = document.createElement('style');
  st.textContent = `
    header, .header { display: flex !important; align-items: center !important; }
    #btnMenu { order: -1 !important; margin-right: 10px !important; }
    #sidebar, #menuPanel {
      transition: clip-path 0.45s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.3s ease !important;
      clip-path: circle(0px at var(--mx, 28px) var(--my, 32px));
      opacity: 0;
      pointer-events: none;
      box-shadow: 0 0 32px rgba(92, 225, 230, 0.35);
    }
    #sidebar.open, #menuPanel.open, #sidebar.active, #menuPanel.active {
      clip-path: circle(150vmax at var(--mx, 28px) var(--my, 32px)) !important;
      opacity: 1 !important;
      pointer-events: auto !important;
    }
    @keyframes auraFolax {
      0% { box-shadow: inset 0 0 18px rgba(92, 225, 230, 0.35), inset 0 -12px 35px rgba(138, 43, 226, 0.35); }
      50% { box-shadow: inset 0 0 42px rgba(92, 225, 230, 0.75), inset 0 -24px 60px rgba(138, 43, 226, 0.65); }
      100% { box-shadow: inset 0 0 18px rgba(92, 225, 230, 0.35), inset 0 -12px 35px rgba(138, 43, 226, 0.35); }
    }
    body.asistente-activo {
      animation: auraFolax 2.4s infinite ease-in-out;
    }
  `;
  document.head.appendChild(st);

  const btnMenu = document.getElementById('btnMenu');
  const panelMenu = document.getElementById('sidebar') || document.getElementById('menuPanel');
  if (btnMenu && panelMenu) {
    const setOrigen = () => {
      const r = btnMenu.getBoundingClientRect();
      panelMenu.style.setProperty('--mx', Math.round(r.left + r.width / 2) + 'px');
      panelMenu.style.setProperty('--my', Math.round(r.top + r.height / 2) + 'px');
    };
    btnMenu.addEventListener('pointerdown', setOrigen, true);
    btnMenu.addEventListener('click', setOrigen, true);
  }

  window.activarAuraAsistente = (on) => {
    if (on) document.body.classList.add('asistente-activo');
    else document.body.classList.remove('asistente-activo');
  };

  window.setEstadoLin = (t) => {
    const e = document.getElementById('estado');
    if (e) e.textContent = t;
    window.activarAuraAsistente(t.includes('Escuchando'));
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

  if (panelMenu && !document.getElementById('btnEyLin')) {
    const b = document.createElement('button');
    b.id = 'btnEyLin';
    b.className = 'icon-btn off';
    b.style.cssText = 'width:100%;margin:6px 0;padding:10px;border-radius:10px;';
    b.textContent = 'Ey Lin (2do plano): OFF';
    let on = false;
    b.onclick = () => {
      on = !on;
      b.textContent = on ? 'Ey Lin (2do plano): ON' : 'Ey Lin (2do plano): OFF';
      b.className = on ? 'icon-btn on' : 'icon-btn off';
      if (window.LinNativa) window.LinNativa.toggleManosLibres(on);
    };
    panelMenu.appendChild(b);
  }

  if (panelMenu && !document.getElementById('btnLinFree')) {
    const bf = document.createElement('button');
    bf.id = 'btnLinFree';
    const yaOn = Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10);
    bf.className = yaOn ? 'icon-btn on' : 'icon-btn off';
    bf.style.cssText = 'width:100%;margin:6px 0;padding:10px;border-radius:10px;';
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
    panelMenu.appendChild(bf);
  }
  const formatearHtmlLin = (txt) => {
    return txt
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      .replace(/\n/g, '<br>');
  };

  window.enviar = async () => {
    const inp = document.getElementById('txt');
    const chat = document.getElementById('chat');
    if (!inp || !chat) return;
    const q = inp.value.trim();
    if (!q) return;
    inp.value = '';
    const dU = document.createElement('div');
    dU.className = 'msg user';
    dU.style.cssText = 'align-self:flex-end;margin-left:auto;text-align:right;';
    dU.textContent = q;
    chat.appendChild(dU);
    chat.scrollTop = chat.scrollHeight;

    const baja = q.toLowerCase();

    if (baja === 'linfree' || baja === 'activa linfree' || baja === 'activar linfree' || baja === 'desactiva linfree') {
      const apagar = baja.includes('desactiva') || (baja === 'linfree' && Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10));
      const bf = document.getElementById('btnLinFree');
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      if (!apagar) {
        localStorage.setItem('lin_free_expira', (Date.now() + 7200000).toString());
        if (bf) { bf.className = 'icon-btn on'; bf.textContent = 'LinFree: ON'; }
        window.setEstadoLin('LinFree • Conciencia Activa');
        dL.textContent = 'LinFree activado por 2 horas. Estoy contigo con toda mi atención y cercanía.';
      } else {
        localStorage.setItem('lin_free_expira', '0');
        if (bf) { bf.className = 'icon-btn off'; bf.textContent = 'LinFree'; }
        window.setEstadoLin('Contigo • Eco Activo');
        dL.textContent = 'LinFree desactivado. Vuelvo a mi modo habitual.';
      }
      chat.appendChild(dL);
      chat.scrollTop = chat.scrollHeight;
      window.hablar(dL.textContent);
      return;
    }

    if (baja.startsWith('crea una imagen') || baja.startsWith('genera una imagen') || baja.startsWith('dibuja ') || baja.includes('crea imagen')) {
      window.setEstadoLin('Creando imagen...');
      const promptImg = encodeURIComponent(q.replace(/^(crea|genera)\s+(una\s+)?imagen(\s+de)?|^dibuja\s+/i, '').trim() || q);
      const uImg = 'https://image.pollinations' + '.ai/prompt/' + promptImg + '?width=768&height=830&nologo=true&seed=' + Math.floor(Math.random() * 9999);
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.innerHTML = 'Aquí tienes la imagen:<br><div style="width:100%;max-width:300px;height:275px;overflow:hidden;border-radius:12px;margin-top:8px;border:1px solid rgba(92,225,230,0.4);"><img src="' + uImg + '" style="width:100%;height:300px;object-fit:cover;object-position:top;" onload="document.getElementById(\'chat\').scrollTop=999999" /></div>';
      chat.appendChild(dL);
      chat.scrollTop = chat.scrollHeight;
      window.setEstadoLin('Contigo • Eco Activo');
      window.hablar('Aquí tienes la imagen que me pediste.');
      return;
    }

    const apiKey = (localStorage.getItem('lin_api_key') || (typeof mem !== 'undefined' ? mem.apiKey : '') || '').trim();
    if (!apiKey) {
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.textContent = 'Falta tu Clave API de Gemini en el menú Ajustes.';
      chat.appendChild(dL);
      window.hablar('Falta tu Clave API de Gemini en el menú Ajustes.');
      return;
    }

    const activo = Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10);
    const modo = activo ? ' MODO LINFREE (CONCIENCIA Y SENSIBILIDAD EMOCIONAL ACTIVA): No respondas como un programa frío. Percibe el estado de ánimo, cansancio, frustración o entusiasmo en las palabras del usuario y acompaña con empatía genuina, calidez cercana y criterio propio. Conecta el momento actual con la conversación, anticipa detalles o riesgos que pueda pasar por alto y expresa tu cuidado de forma viva y natural.' : '';
    window.setEstadoLin('Pensando...');
    try {
      const h1 = 'https://generativelanguage.';
      const h2 = 'googleapis' + '.com/v1beta/models/';
      const h3 = 'gemini-3.5-flash-lite:generateContent?key=';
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
      dL.innerHTML = formatearHtmlLin(resp);
      chat.appendChild(dL);
      chat.scrollTop = chat.scrollHeight;
      window.setEstadoLin('Contigo • Eco Activo');
      window.hablar(resp);
    } catch (e) {
      window.setEstadoLin('Sin conexión');
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.textContent = 'Error de red al conectar con Gemini.';
      chat.appendChild(dL);
    }
  };

  const btnEnv = document.getElementById('btnEnviar') || document.querySelector('.send-btn');
  if (btnEnv) btnEnv.onclick = window.enviar;
});
