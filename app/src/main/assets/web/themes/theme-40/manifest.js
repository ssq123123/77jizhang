'use strict';

{
  const id = 'theme-40';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/concierge-home/' + name + '.webp';
  const scenes = {home:'礼宾台与钱袋中枢', ledger:'收支明细', manual:'记一笔与礼宾键盘',
    plans:'心愿与缴费计划', settings:'我的账本与装扮', picker:'账单月份'};
  const navTabs = {home:[270,214], ledger:[208,242], manual:[218,217], plans:[261,220], settings:[238,164]};
  const profile = {'profile-recognition-entry':'reimburse', 'profile-invite-entry':'gift',
    'profile-assets-entry':'budget', 'profile-memory-lane':'gear', backup:'books', 'profile-theme':'aa',
    'profile-app-lock':'iou', 'profile-privacy':'credit', 'profile-feedback':'subscriptions', 'profile-about':'stats'};

  function prop(name, resolve = art) {
    const img = document.createElement('img');
    img.src = resolve(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const tree = frame.content;

    const omniCopy = tree.querySelector('#hub-search .hub-omni-copy');
    if (omniCopy) omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年甜点花多少」';

    for (const button of tree.querySelectorAll('#home .hub-service[data-service]')) {
      const isPrimary = Boolean(button.closest('.hub-primary'));
      const key = (isPrimary ? 'primary-' : 'prop-') + button.dataset.service;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(prop(key, homeArt));
      if (isPrimary) button.prepend(button.querySelector('.hub-label'));
    }

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // The real SVG remains FluidMotion's origin; the button keeps its action and accessible label.
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const [w, h] = navTabs[key] || [64, 64];
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      image.setAttribute('href', homeArt('nav-' + key));
      svg.replaceChildren(image);
      if (key === 'manual') {
        if (!svg.nextElementSibling) svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      } else if (key === 'ledger') {
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('mendl-prop'); icon.replaceChildren(prop(name)); }
    }
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card mendl-card';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="mendl-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(prop('aa'));
    return card;
  }

  LedgerThemes.register({...layout, id, root, extended:true, title:'孟德尔甜点盒与门童金钥匙', shell, catalogCard,
    styles:[...layout.styles, 'foundation/layout.css', 'foundation/concierge.css', 'foundation/concierge-home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(s => [s, root + 'previews/' + s + '.webp'])),
    previewScene(s) { const note = document.getElementById('t2-scene-desc'); if (note) note.textContent = scenes[s]; }
  });
}
