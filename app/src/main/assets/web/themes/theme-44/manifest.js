'use strict';

{
  const id = 'theme-44';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home/' + name + '.webp';
  const scenes = {
    home: '云岛防线与月度钱袋', ledger: '收支明细', picker: '账单月份',
    manual: '记一笔与数字键盘', plans: '心愿与缴费计划', settings: '我的与主题装扮',
  };
  const profileProps = {
    'profile-recognition-entry':'cannon', 'profile-invite-entry':'gift', 'profile-assets-entry':'budget',
    'profile-memory-lane':'books', backup:'aa', 'profile-theme':'flag', 'profile-app-lock':'wishes',
    'profile-privacy':'credit', 'profile-feedback':'reimburse', 'profile-about':'abo',
  };

  function sticker(name, asset = art) {
    const img = document.createElement('img');
    img.src = asset(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = base.shell(pages, assets);
    const tree = tpl.content;
    const sky = document.createElement('div');
    sky.className = 'carrot-sky';
    sky.setAttribute('aria-hidden', 'true');
    tree.querySelector('#home').prepend(sky);
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      // The badge, accessible name and controller belong to the original service button.
      const icon = sticker('service-' + button.dataset.service, homeArt);
      button.querySelector('.hub-icon').firstElementChild.replaceWith(icon);
    }
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const face = button.querySelector('.nav-face');
      const svg = face.querySelector('svg');
      if (button.id === 'manual-add') {
        // The manual sheet grows from this SVG's bounds.
        const image = document.createElementNS(svg.namespaceURI, 'image');
        image.setAttribute('href', homeArt('dock-manual'));
        image.setAttribute('width', '84');
        image.setAttribute('height', '62');
        svg.setAttribute('viewBox', '0 0 84 62');
        svg.replaceChildren(image);
        const label = document.createElement('span');
        label.textContent = '记一笔';
        face.append(label);
        button.setAttribute('aria-label', '记一笔');
        continue;
      }
      const icon = sticker('dock-' + button.dataset.tab, homeArt);
      icon.className = 'budget-icon';
      svg.replaceWith(icon);
      if (button.dataset.tab === 'ledger') {
        face.lastElementChild.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }
    for (const [id, name] of Object.entries(profileProps)) {
      const icon = tree.querySelector('#' + id + ' > .profile-icon');
      icon.classList.add('carrot-sticker');
      icon.replaceChildren(sticker(name));
    }
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card carrot-card';
    card.setAttribute('role','button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="carrot-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b><b data-theme-current hidden>当前使用中</b></span></div>';
    card.append(sticker('hero'));
    return card;
  }

  LedgerThemes.register({...base, id, root, extended:true, title:'阿波与纯金大萝卜防线', shell, catalogCard,
    styles:[...base.styles, 'foundation/layout.css', 'foundation/cloud-islands.css', 'foundation/home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const el = document.getElementById('t2-scene-desc');
      if (el) el.textContent = scenes[key];
    }
  });
}
