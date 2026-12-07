'use strict';

{
  const id = 'theme-37';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const piece = name => root + 'assets/objects/' + name + '.webp';
  const homePiece = name => root + 'assets/home-eggy/' + name + '.webp';
  const navArt = {home:'nav-home', ledger:'nav-ledger', plans:'nav-plans', settings:'nav-settings'};
  const profile = {
    'profile-assets-entry':'hero', 'profile-recognition-entry':'camera', 'profile-invite-entry':'aa',
    'profile-memory-lane':'journal', backup:'books', 'profile-theme':'wishes', 'profile-app-lock':'credit',
    'profile-privacy':'reimburse', 'profile-feedback':'microphone', 'profile-about':'eggy',
  };
  const scenes = {home:'蛋仔岛与月度钱袋', ledger:'彩虹手账与收支明细', manual:'软胶分类与数字键盘',
    plans:'心愿盲盒与缴费日历', settings:'我的账本与装扮', picker:'选择账单月份'};

  function toy(name, resolver = piece) {
    const img = document.createElement('img');
    img.src = resolver(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = base.shell(pages, assets);
    const tree = frame.content;

    const home = tree.querySelector('#home');
    if (home) {
      const plaza = document.createElement('div');
      plaza.className = 'eggy-plaza';
      plaza.setAttribute('aria-hidden', 'true');
      home.prepend(plaza);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年盲盒潮玩多少」';
      }
    }

    for (const btn of tree.querySelectorAll('#home .hub-service[data-service]')) {
      btn.querySelector('.hub-icon').firstElementChild.replaceWith(toy(btn.dataset.service, homePiece));
    }

    for (const btn of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the original SVG: FluidMotion measures it to open the real manual-entry sheet.
      const svg = btn.querySelector('.nav-face > svg');
      const art = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = btn.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      art.setAttribute('width', '64');
      art.setAttribute('height', '64');
      art.setAttribute('href', homePiece(isManual ? 'nav-plus' : navArt[btn.dataset.tab]));
      svg.replaceChildren(art);
      if (isManual) {
        btn.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (btn.dataset.tab === 'ledger') {
        btn.setAttribute('aria-label', '明细');
        const label = svg.nextElementSibling;
        if (label) label.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        icon.classList.add('egg37-profile-toy');
        icon.replaceChildren(toy(name));
      }
    }
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card egg37-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="egg37-copy"><small>蛋仔派对</small><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(toy('hero'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, extended:true, title:'蛋仔岛彩虹币盲盒屋', shell, catalogCard,
    styles:[
      ...base.styles.filter(path => !path.endsWith('/theme-tokens.css')),
      'foundation/control-tokens.css',
      'foundation/island.css',
      'foundation/home-eggy.css',
    ],
    preview:Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
  });
}
