'use strict';

{
  const id = 'theme-28';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = name => root + 'assets/objects/' + name + '.webp';
  const stand = name => root + 'assets/home-stand/' + name + '.webp';
  const captions = {
    home: '棕榈大道与动物城钱袋中枢', ledger: 'ZPD 账本与收支明细', picker: '按月翻阅账单',
    manual: '动物城分类与冰棍果冻键盘', plans: '胡萝卜日历与心愿储蓄', settings: '尼克的账本与装扮',
  };
  const navViewBoxes = {
    home: '0 0 76 65',
    ledger: '0 0 64 65',
    manual: '0 0 98 118',
    plans: '0 0 65 65',
    settings: '0 0 103 119',
  };
  const profile = {'profile-recognition-entry':'gear','profile-invite-entry':'gift','profile-assets-entry':'budget',
    'profile-memory-lane':'calendar',backup:'reimburse','profile-theme':'pawpsicle','profile-app-lock':'books',
    'profile-privacy':'credit','profile-feedback':'subscriptions','profile-about':'nick'};

  function image(name, source = prop) {
    const img = document.createElement('img');
    img.src = source(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const omni = tree.querySelector('#home .hub-omni-copy');
    if (omni) {
      omni.textContent = '搜账单 · 查功能 · 问「今年冰棍咖啡多少」';
    }
    for (const tile of tree.querySelectorAll('#home .hub-service[data-service]')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(image(tile.dataset.service, stand));
    }
    // FluidMotion measures the actual SVG; neither the origin nor the button gets replaced.
    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = tab.querySelector('.nav-face > svg');
      const art = document.createElementNS(svg.namespaceURI, 'image');
      const manual = tab.id === 'manual-add';
      const key = manual ? 'manual' : tab.dataset.tab;
      svg.setAttribute('viewBox', navViewBoxes[key] || '0 0 64 64');
      art.setAttribute('width', '100%');
      art.setAttribute('height', '100%');
      art.setAttribute('href', stand('nav-' + key));
      svg.replaceChildren(art);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
        tab.setAttribute('aria-label', '记一笔');
      } else if (tab.dataset.tab === 'ledger') {
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
        tab.setAttribute('aria-label', '明细');
      }
    }
    for (const [key, name] of Object.entries(profile)) {
      const well = tree.querySelector('#' + key + ' > .profile-icon');
      if (well) {
        well.classList.add('paw28-profile-prop');
        well.replaceChildren(image(name));
      }
    }
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card paw28-card';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="paw28-ticket"><small>疯狂动物城</small><strong data-theme-title></strong><div><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(image('wallet'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '尼克爪爪冰棍摊', shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/pawpsicle.css', 'foundation/home-stand.css'],
    preview: Object.fromEntries(Object.keys(captions).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = captions[scene];
    },
  });
}
