'use strict';

{
  const id = 'theme-41', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const source = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-tangerine/' + name + '.webp';
  const tools = {
    'profile-recognition-entry':'reimburse', 'profile-invite-entry':'gift',
    'profile-assets-entry':'budget', 'profile-memory-lane':'chart', backup:'logbook',
    'profile-theme':'aa', 'profile-app-lock':'credit', 'profile-privacy':'logbook',
    'profile-feedback':'reimburse', 'profile-about':'sunny',
  };
  const scenes = {home:'橘子园甲板与钱袋中枢', ledger:'航海账簿', manual:'记一笔与甲板键盘',
    plans:'航行计划', settings:'我的航海手册', picker:'账单月份'};

  function object(name, from = source) {
    const img = document.createElement('img');
    img.src = from(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const tree = frame.content;

    const rigging = document.createElement('div');
    rigging.className = 'tangerine-rigging';
    rigging.setAttribute('aria-hidden', 'true');
    tree.querySelector('#home').prepend(rigging);

    const omniCopy = tree.querySelector('#home .hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年橘子与航海多少」';

    for (const button of tree.querySelectorAll('#home .hub-service[data-service]')) {
      button.querySelector('.hub-icon').firstElementChild.replaceWith(object(button.dataset.service, homeArt));
    }
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the original SVG as the navigation animation origin and keep the button's accessible name.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const manual = button.id === 'manual-add';
      svg.setAttribute('viewBox', manual ? '0 0 127 126' : '0 0 64 64');
      image.setAttribute('width', '100%');
      image.setAttribute('height', '100%');
      image.setAttribute('href', homeArt('nav-' + (manual ? 'manual' : button.dataset.tab)));
      svg.replaceChildren(image);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
        button.setAttribute('aria-label', '记一笔');
      } else if (button.dataset.tab === 'ledger') {
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }
    for (const [entryId, art] of Object.entries(tools)) {
      const slot = tree.querySelector('#' + entryId + ' > .profile-icon');
      if (slot) { slot.classList.add('tangerine-object'); slot.replaceChildren(object(art)); }
    }
    return frame.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card tangerine-card';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="tangerine-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(object('hero'));
    return card;
  }
  LedgerThemes.register({...layout, id, root, title:'娜美的橘子园与贝利金库', extended:true, shell, catalogCard,
    styles:[...layout.styles, 'foundation/layout.css', 'foundation/orchard.css', 'foundation/home-tangerine.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(s => [s, root + 'previews/' + s + '.webp'])),
    previewScene(s) { const note = document.getElementById('t2-scene-desc'); if (note) note.textContent = scenes[s]; }
  });
}
