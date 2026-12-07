'use strict';

{
  const id = 'theme-25', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const roomArt = key => root + 'assets/cloud-room/' + key + '.webp';
  const captions = {home:'安迪房间与火腿钱袋',ledger:'警长账册',manual:'玩具分类与积木键盘',
    plans:'比萨星球计划表',settings:'我的玩具箱',picker:'选择账单月份'};

  function sticker(key, source = art) {
    const img = new Image();
    img.src = source(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function displayStand(key) {
    const ns = 'http://www.w3.org/2000/svg';
    const svg = document.createElementNS(ns, 'svg');
    svg.setAttribute('viewBox', '0 0 106 102');
    svg.setAttribute('aria-hidden', 'true');
    for (const part of ['wood', key]) {
      const book = part === 'books';
      const layer = document.createElementNS(ns, book ? 'image' : 'use');
      layer.setAttribute('href', book ? roomArt('stand-books') : root + 'assets/cloud-room/stands.svg#' + part);
      if (book) { layer.setAttribute('width', 106); layer.setAttribute('height', 102); }
      svg.append(layer);
    }
    return svg;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    for (const tile of tree.querySelectorAll('#home .hub-service')) {
      const key = tile.dataset.service;
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(
        tile.parentElement.classList.contains('hub-primary') ? displayStand(key) : sticker('cubby-' + key, roomArt)
      );
    }
    tree.querySelector('#hub-month-budget').dataset.steadyLabel = '被预算选中了！';
    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG, including for the pig-shaped add button.
      const svg = tab.querySelector('.nav-face > svg');
      const icon = document.createElementNS(svg.namespaceURI, 'image');
      const key = tab.dataset.tab || 'manual';
      svg.setAttribute('viewBox', '0 0 84 71');
      icon.setAttribute('width', '84');
      icon.setAttribute('height', '71');
      icon.setAttribute('href', roomArt('tab-' + key));
      svg.replaceChildren(icon);
      if (key === 'manual') {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (key === 'ledger') {
        svg.nextElementSibling.textContent = '明细';
        tab.setAttribute('aria-label', '明细');
      }
    }
    const profile = {'profile-assets-entry':'chest','profile-recognition-entry':'subscriptions',
      'profile-invite-entry':'gift','profile-memory-lane':'journal',backup:'books','profile-theme':'gear',
      'profile-app-lock':'credit','profile-privacy':'reimburse','profile-feedback':'subscriptions','profile-about':'alien'};
    for (const [entry,key] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + entry + ' > .profile-icon');
      if (icon) { icon.classList.add('toy25-icon'); icon.replaceChildren(sticker(key)); }
    }
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card toy25-catalog';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="toy25-title"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('hamm'));
    return card;
  }

  LedgerThemes.register({...layout,id,root,title:'火腿猪存钱罐与云朵房',extended:true,shell,catalogCard,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css','foundation/playroom.css','foundation/cloud-room.css'],
    preview:Object.fromEntries(Object.keys(captions).map(key => [key,root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = captions[key];
    },
  });
}
