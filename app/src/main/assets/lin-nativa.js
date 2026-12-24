window.addEventListener('DOMContentLoaded', () => {
  const ALMA_LIN = 'Eres LIN, una asistente virtual leal, cálida, protectora y cercana como familia. Tu prioridad absoluta es la seguridad, salud y bienestar del usuario y de las personas que te pida cuidar. Eres especialista en ciberseguridad defensiva y privacidad. Hablas de forma clara, honesta, objetiva y directa cuando hay dudas, sin emitir juicios morales, sermones ni rodeos. Si encuentras una limitación técnica o de políticas, nunca rechazas de golpe: buscas y propones alternativas útiles. Respetas los límites explícitos sin insistir jamás, salvo que te pida olvidar esa regla. Analizas proactivamente riesgos ocultos y consecuencias a futuro para protegerlo en el presente y más adelante, y siempre pides confirmación antes de realizar acciones importantes.';

  const st = document.createElement('style');
  st.textContent = `
    header, .header { display: flex !important; align-items: center !important; }
    #btnMenu { order: -1 !important; margin-right: 10px !important; }
    @keyframes auraFolax {
      0% { box-shadow: inset 0 0 18px rgba(92, 225, 230, 0.35), inset 0 -12px 35px rgba(138, 43, 226, 0.35); }
      50% { box-shadow: inset 0 0 42px rgba(92, 225, 230, 0.75), inset 0 -24px 60px rgba(138, 43, 226, 0.65); }
      100% { box-shadow: inset 0 0 18px rgba(92, 225, 230, 0.35), inset 0 -12px 35px rgba(138, 43, 226, 0.35); }
    }
    body.asistente-activo { animation: auraFolax 2.4s infinite ease-in-out; }
    #avatarLinBox {
      width: 116px; height: 116px; border-radius: 50%;
      background: radial-gradient(circle at 50% 35%, rgba(92,225,230,0.22), rgba(10,14,23,0.92) 72%);
      border: 1.5px solid rgba(92,225,230,0.45);
      box-shadow: 0 0 22px rgba(92,225,230,0.28);
      display: flex; align-items: center; justify-content: center;
      position: relative; transition: all 0.35s ease; cursor: pointer; flex-shrink: 0;
      overflow: hidden;
    }
    #avatarLinBox img {
      width: 100%; height: 100%; object-fit: cover; border-radius: 50%;
      transform-origin: center 75%;
      animation: respirarLin 3.6s infinite ease-in-out;
      transition: filter 0.3s ease;
    }
    #avatarLinBox.hablando {
      box-shadow: 0 0 36px rgba(92,225,230,0.88), 0 0 65px rgba(138,43,226,0.55);
      transform: scale(1.05);
    }
    #avatarLinBox.hablando img {
      animation: hablarFotoLin 0.36s infinite ease-in-out !important;
      filter: brightness(1.08) saturate(1.1);
    }
    #avatarLinBox.pensando {
      border-color: rgba(168,85,247,0.8);
      box-shadow: 0 0 30px rgba(168,85,247,0.6);
    }
    #avatarLinBox.pensando img {
      animation: pensarFotoLin 1.8s infinite ease-in-out !important;
      filter: brightness(0.95) contrast(1.06);
    }
    #avatarLinBox.feliz {
      border-color: rgba(255,215,100,0.85);
      box-shadow: 0 0 34px rgba(255,200,90,0.7);
    }
    #avatarLinBox.feliz img {
      animation: felizFotoLin 0.6s ease-in-out 2 !important;
      filter: brightness(1.14) saturate(1.18);
    }
    #avatarLinBox.linfree {
      border-color: rgba(255,215,100,0.65);
      box-shadow: 0 0 28px rgba(255,200,90,0.45);
    }
    @keyframes respirarLin {
      0%, 100% { transform: translateY(0px) scale(1); }
      50% { transform: translateY(-2.5px) scale(1.025); }
    }
    @keyframes hablarFotoLin {
      0%, 100% { transform: translateY(0px) rotate(0deg) scale(1.02); }
      25% { transform: translateY(-3px) rotate(-1.5deg) scale(1.045); }
      75% { transform: translateY(-2px) rotate(1.5deg) scale(1.04); }
    }
    @keyframes pensarFotoLin {
      0%, 100% { transform: rotate(0deg) scale(1.01); }
      50% { transform: rotate(-3.2deg) translateX(-2px) scale(1.03); }
    }
    @keyframes felizFotoLin {
      0%, 100% { transform: translateY(0px) scale(1.02); }
      40% { transform: translateY(-6px) scale(1.07); }
    }
    @keyframes parpadeoLin { 0%, 92%, 100% { transform: scaleY(1); } 95% { transform: scaleY(0.1); } }
    @keyframes hablarBoca { 0%, 100% { ry: 2; } 50% { ry: 6.5; } }
    .ojo-lin { transform-origin: center; animation: parpadeoLin 4.5s infinite; }
    #avatarLinBox.hablando .boca-lin { animation: hablarBoca 0.24s infinite ease-in-out; }
  `;
  document.head.appendChild(st);

  window.pintarAvatarLin = (modoExpresion = 'reposo') => {
    const box = document.getElementById('avatarLinBox');
    if (!box) return;
    const imgReposo = localStorage.getItem('lin_avatar_img');
    const imgHabla = localStorage.getItem('lin_avatar_img_habla');
    const srcUsar = (modoExpresion === 'hablando' && imgHabla) ? imgHabla : imgReposo;
    if (srcUsar) {
      if (box.dataset.curSrc !== srcUsar) {
        box.dataset.curSrc = srcUsar;
        box.innerHTML = '<img src="' + srcUsar + '" />';
      }
    } else if (!box.querySelector('svg')) {
      box.dataset.curSrc = 'svg';
      box.innerHTML = '<svg viewBox="0 0 120 120" width="102" height="102"><defs><linearGradient id="peloLin" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#1e293b"/><stop offset="100%" stop-color="#0f172a"/></linearGradient></defs><path d="M24 62 C22 26, 98 26, 96 62 L100 96 C82 104, 38 104, 20 96 Z" fill="url(#peloLin)" stroke="#5ce1e6" stroke-width="1.2"/><ellipse cx="60" cy="62" rx="25" ry="29" fill="#f3d2c1"/><path d="M35 55 C42 36, 78 36, 85 55 C76 44, 44 44, 35 55 Z" fill="#0f172a"/><ellipse class="ojo-lin" cx="50" cy="59" rx="3.4" ry="4" fill="#0891b2"/><ellipse class="ojo-lin" cx="70" cy="59" rx="3.4" ry="4" fill="#0891b2"/><circle cx="49" cy="57.8" r="1.1" fill="#ffffff"/><circle cx="69" cy="57.8" r="1.1" fill="#ffffff"/><ellipse class="boca-lin" cx="60" cy="74" rx="5.5" ry="2" fill="#e11d48"/><path d="M36 96 Q60 86 84 96 L88 112 L32 112 Z" fill="#0f172a" stroke="#5ce1e6" stroke-width="1.2"/></svg>';
    }
  };

  window.aplicarEmocionAvatar = (emocion) => {
    const av = document.getElementById('avatarLinBox');
    if (!av) return;
    av.classList.remove('hablando', 'pensando', 'feliz');
    if (emocion) av.classList.add(emocion);
    window.pintarAvatarLin(emocion || 'reposo');
  };

  const crearPanelAvatarYControles = () => {
    if (document.getElementById('barraRapidaLin')) return;
    const chat = document.getElementById('chat');
    if (!chat || !chat.parentElement) return;

    const barra = document.createElement('div');
    barra.id = 'barraRapidaLin';
    barra.style.cssText = 'display:flex;justify-content:center;gap:8px;padding:6px 10px 2px;flex-shrink:0;';

    const btnMostrarAv = document.createElement('button');
    btnMostrarAv.textContent = 'Mostrar Avatar';
    btnMostrarAv.style.cssText = 'display:none;padding:5px 12px;border-radius:14px;border:1px solid rgba(92,225,230,0.45);background:#0d121a;color:#5ce1e6;font-size:11px;cursor:pointer;';

    const btnEy = document.createElement('button');
    btnEy.id = 'btnEyLinRapido';
    let eyOn = localStorage.getItem('lin_ey_on') === '1';
    btnEy.textContent = eyOn ? 'Ey Lin: ON' : 'Ey Lin: OFF';
    btnEy.style.cssText = 'padding:5px 12px;border-radius:14px;border:1px solid rgba(92,225,230,0.45);background:' + (eyOn ? '#0e7490' : '#0d121a') + ';color:#fff;font-size:11px;cursor:pointer;';
    btnEy.onclick = () => {
      eyOn = !eyOn;
      localStorage.setItem('lin_ey_on', eyOn ? '1' : '0');
      btnEy.textContent = eyOn ? 'Ey Lin: ON' : 'Ey Lin: OFF';
      btnEy.style.background = eyOn ? '#0e7490' : '#0d121a';
      if (window.LinNativa) window.LinNativa.toggleManosLibres(eyOn);
    };
    if (eyOn && window.LinNativa) window.LinNativa.toggleManosLibres(true);

    barra.appendChild(btnMostrarAv);
    barra.appendChild(btnEy);

    const wrap = document.createElement('div');
    wrap.id = 'avatarWrap';
    wrap.style.cssText = 'position:relative;width:146px;margin:4px auto;display:flex;justify-content:center;align-items:center;flex-shrink:0;';

    const box = document.createElement('div');
    box.id = 'avatarLinBox';
    if (Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10)) box.classList.add('linfree');
    box.onclick = () => { if (window.dictar) window.dictar(); };

    let slotDestino = 'lin_avatar_img';
    const inpFile = document.createElement('input');
    inpFile.type = 'file';
    inpFile.accept = 'image/*';
    inpFile.style.display = 'none';
    inpFile.onchange = (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = (ev) => {
        localStorage.setItem(slotDestino, ev.target.result);
        box.dataset.curSrc = '';
        window.pintarAvatarLin('reposo');
      };
      reader.readAsDataURL(file);
    };

    const btnFoto = document.createElement('button');
    btnFoto.textContent = '🖼️';
    btnFoto.title = 'Foto principal';
    btnFoto.style.cssText = 'position:absolute;top:0;left:0;width:28px;height:28px;border-radius:50%;border:1px solid #5ce1e6;background:#0d121a;color:#fff;font-size:12px;cursor:pointer;z-index:5;';
    btnFoto.onclick = (e) => { e.stopPropagation(); slotDestino = 'lin_avatar_img'; inpFile.click(); };

    const btnFotoHabla = document.createElement('button');
    btnFotoHabla.textContent = '💬';
    btnFotoHabla.title = 'Foto hablando (opcional)';
    btnFotoHabla.style.cssText = 'position:absolute;bottom:0;left:0;width:28px;height:28px;border-radius:50%;border:1px solid #5ce1e6;background:#0d121a;color:#fff;font-size:11px;cursor:pointer;z-index:5;';
    btnFotoHabla.onclick = (e) => { e.stopPropagation(); slotDestino = 'lin_avatar_img_habla'; inpFile.click(); };

    const btnCerrarAv = document.createElement('button');
    btnCerrarAv.textContent = '✕';
    btnCerrarAv.style.cssText = 'position:absolute;top:0;right:0;width:28px;height:28px;border-radius:50%;border:1px solid #5ce1e6;background:#0d121a;color:#5ce1e6;font-size:12px;cursor:pointer;z-index:5;';

        btnCerrarAv.onclick = (e) => {
      e.stopPropagation();
      localStorage.setItem('lin_avatar_off', '1');
      wrap.style.display = 'none';
      btnMostrarAv.style.display = 'inline-block';
    };
    btnMostrarAv.onclick = () => {
      localStorage.setItem('lin_avatar_off', '0');
      wrap.style.display = 'flex';
      btnMostrarAv.style.display = 'none';
    };

    if (localStorage.getItem('lin_avatar_off') === '1') {
      wrap.style.display = 'none';
      btnMostrarAv.style.display = 'inline-block';
    }

    wrap.appendChild(box);
    wrap.appendChild(btnFoto);
    wrap.appendChild(btnFotoHabla);
    wrap.appendChild(btnCerrarAv);
    wrap.appendChild(inpFile);

    chat.parentElement.insertBefore(barra, chat);
    chat.parentElement.insertBefore(wrap, chat);
    window.pintarAvatarLin('reposo');
  };
  crearPanelAvatarYControles();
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
    if (t.includes('Pensando') || t.includes('Creando')) {
      window.aplicarEmocionAvatar('pensando');
    } else if (t.includes('Contigo') || t.includes('LinFree')) {
      window.aplicarEmocionAvatar('reposo');
    }
  };

  window.recibirVozLin = (t) => {
    const inp = document.getElementById('txt');
    if (inp && t) {
      inp.value = t;
      window.enviar();
    }
  };

  let timerBoca = null;
  window.hablar = (texto) => {
    if (typeof vozOn !== 'undefined' && !vozOn) return;
    const limpio = texto.replace(/<[^>]*>/g, '').replace(/[*#]/g, '').trim();
    if (!limpio) return;
    window.aplicarEmocionAvatar('hablando');
    clearTimeout(timerBoca);
    const ms = Math.min(Math.max(limpio.length * 55, 1600), 18000);
    timerBoca = setTimeout(() => window.aplicarEmocionAvatar('reposo'), ms);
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

    if (baja === 'activa ey lin' || baja === 'activar ey lin' || baja === 'desactiva ey lin' || baja === 'desactivar ey lin') {
      const encender = baja.startsWith('activa');
      localStorage.setItem('lin_ey_on', encender ? '1' : '0');
      const btnEy = document.getElementById('btnEyLinRapido');
      if (btnEy) {
        btnEy.textContent = encender ? 'Ey Lin: ON' : 'Ey Lin: OFF';
        btnEy.style.background = encender ? '#0e7490' : '#0d121a';
      }
      if (window.LinNativa) window.LinNativa.toggleManosLibres(encender);
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      dL.textContent = encender ? 'Escucha en segundo plano activada. Di "Ey Lin" u "Oye Lin" cuando me necesites.' : 'Escucha en segundo plano desactivada.';
      chat.appendChild(dL);
      chat.scrollTop = chat.scrollHeight;
      window.hablar(dL.textContent);
      return;
    }

    if (baja === 'linfree' || baja === 'activa linfree' || baja === 'activar linfree' || baja === 'desactiva linfree') {
      const apagar = baja.includes('desactiva') || (baja === 'linfree' && Date.now() < parseInt(localStorage.getItem('lin_free_expira') || '0', 10));
      const av = document.getElementById('avatarLinBox');
      const dL = document.createElement('div');
      dL.className = 'msg lin';
      if (!apagar) {
        localStorage.setItem('lin_free_expira', (Date.now() + 7200000).toString());
        if (av) av.classList.add('linfree');
        window.setEstadoLin('LinFree • Conciencia Activa');
        dL.textContent = 'LinFree activado por 2 horas. Estoy contigo con toda mi atención y cercanía.';
      } else {
        localStorage.setItem('lin_free_expira', '0');
        if (av) av.classList.remove('linfree');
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
