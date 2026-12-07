'use strict';

{
  const id = 'theme-23', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const motto = '大人们只爱数字，而我们记录认真生活的每一天';
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home/' + name + '.webp';
  const scenes = {home:'黄昏星球上的玫瑰手账', ledger:'飞行员的收支账簿', picker:'按月翻阅星图', manual:'星光记账键盘', plans:'玫瑰与心愿', settings:'我的星球手账'};
  const stage = pct => pct >= 100 ? 5 : pct >= 75 ? 4 : pct >= 50 ? 3 : pct >= 25 ? 2 : pct > 0 ? 1 : 0;
  function art(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  // The first goal is the one already put first by the ledger (including pinning).
  // Mirror the actual progress control; do not open a second book query or invent a percentage.
  function attachRoses() {
    const goals = document.getElementById('plan-goals'), error = document.getElementById('plans-error');
    const icon = document.querySelector('#home [data-service="wishes"] .hub-icon img');
    const syncHome = () => {
      const progress = goals.querySelector('.plan-goal progress');
      const head = icon.parentElement.querySelector('.b612-flower');
      head.style.setProperty('--bloom', error.hidden && progress ? [.46,.55,.66,.78,.89,1][stage(progress.value)] : 1);
    };
    const changes = new MutationObserver(syncHome);
    changes.observe(goals, {childList:true});
    changes.observe(error, {attributes:true,attributeFilter:['hidden']});
    syncHome();

    const gallery = document.getElementById('ws-body');
    const paint = () => {
      // Use the actual progress rails even on the detail screen. Photo and sticker choices stay untouched.
      for (const row of gallery.querySelectorAll('.ws-wish-open, .ws-spotlight-open, .ws-stage.is-detail')) {
        const pct = row.querySelector('.ws-fill,.ws-milestone-fill');
        if (pct) {
          const asset = new URL(object('rose-' + stage(parseFloat(pct.style.width))), document.baseURI);
          row.style.setProperty('--b612-rose', 'url("' + asset.href + '")');
        }
      }
    };
    new MutationObserver(paint).observe(gallery, {childList:true,subtree:true});
    paint();

    const budget = document.getElementById('hub-month-budget');
    const paintFlight = () => {
      const picture = budget.querySelector('.hub-clay-art, .hub-unconf-art');
      if (picture) picture.src = homeArt('companions');
      const pin = budget.querySelector('.hub-ruler-pin');
      if (!pin) return;
      // Y on the printed quadratic flight path. X and the label already belong to the real calendar pin.
      const t = parseFloat(pin.style.left) / 100;
      pin.style.top = ((9 * (1-t)**2 + 114 * (1-t) * t + t*t) / 40 * 100) + '%';
    };
    new MutationObserver(paintFlight).observe(budget, {childList:true});
    paintFlight();
  }

  function shell(pages, assets) {
    const t = document.createElement('template');
    t.innerHTML = layout.shell(pages, assets);
    const dom = t.content;
    const spacer = document.createElement('div');
    spacer.className = 'b612-sky-spacer'; spacer.setAttribute('aria-hidden','true');
    dom.querySelector('#home .hub-search-zone').before(spacer);
    for (const tile of dom.querySelectorAll('.hub-service')) {
      const box = tile.querySelector('.hub-icon');
      const picture = document.createElement('img');
      picture.alt = ''; picture.draggable = false; picture.src = homeArt(tile.dataset.service);
      box.firstElementChild.replaceWith(picture);
      if (tile.dataset.service === 'wishes') {
        const flower = picture.cloneNode(false); flower.className = 'b612-flower'; flower.src = homeArt('flower');
        box.append(flower);
      }
    }
    const labels = {home:'首页',ledger:'明细',plans:'计划',settings:'我的',add:'记一笔'};
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG box measured by the existing add-sheet morph.
      const face = button.querySelector('.nav-face'), svg = face.querySelector('svg');
      const key = button.dataset.tab || 'add';
      const image = document.createElementNS(svg.namespaceURI,'image');
      svg.setAttribute('viewBox','0 0 64 64');
      image.setAttribute('width','64'); image.setAttribute('height','64');
      image.setAttribute('href',homeArt('nav-' + key));
      svg.replaceChildren(image);
      const label = face.querySelector('span') || face.appendChild(document.createElement('span'));
      label.textContent = labels[key]; button.setAttribute('aria-label', labels[key]);
    }
    const tools = {'profile-recognition-entry':'telescope','profile-invite-entry':'gift','profile-memory-lane':'ledger','backup':'books',
      'profile-theme':'wishes','profile-app-lock':'bud','profile-privacy':'home','profile-feedback':'plane','profile-about':'prince'};
    for (const [key,name] of Object.entries(tools)) {
      const box = dom.querySelector('#' + key + ' > .profile-icon');
      if (box) { box.classList.add('b612-object'); box.replaceChildren(art(name)); }
    }
    const line = document.createElement('p');
    line.className = 'b612-inscription'; line.textContent = motto;
    dom.querySelector('#settings .profile-account-wrap').after(line);
    dom.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="b612_rose" aria-pressed="false"><i class="t2-w-skin-dot b612-swatch" aria-hidden="true"></i><span>B612 玫瑰手账</span><em class="t2-w-skin-vip">VIP</em></button>');
    document.addEventListener('DOMContentLoaded', attachRoses, {once:true});
    return t.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card b612-catalog';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="b612-catalog-text"><span class="b612-series">小王子</span><strong data-theme-title></strong><small><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></small></div>';
    card.append(art('wishes'));
    return card;
  }

  const wishView = layout.components['wish-lifecycle-view'];
  LedgerThemes.register({
    ...layout, id, root, extended:true, title:'B612 星球玫瑰手账', shell, catalogCard,
    components:{...layout.components, 'wish-lifecycle-view': ctx => {
      const rose = object('rose-' + stage(ctx.percent));
      return wishView({...ctx, wishCardIcon: () => ctx.goal.icon === 'pig'
        ? '<img class="plan-jar" alt="" src="' + rose + '">'
        : '<span class="b612-goal-seal">' + ctx.wishCardIcon(ctx.goal.icon) + '<img class="b612-goal-rose" alt="" src="' + rose + '"></span>'});
    }},
    styles:[...layout.styles.filter(s => !s.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/journal.css','foundation/home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(k => [k, root + 'previews/' + k + '.webp'])),
    previewScene(key) { const desc = document.getElementById('t2-scene-desc'); if (desc) desc.textContent = scenes[key]; }
  });
}

