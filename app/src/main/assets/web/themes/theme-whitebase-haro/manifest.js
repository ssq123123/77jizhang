'use strict';

{
  const id = 'theme-whitebase-haro', root = 'themes/' + id + '/', base = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '白色基地整备库与哈罗钱罐',
    ledger: '机体整备收支记录',
    manual: '装甲数字键盘与分类铭牌',
    plans: '整备日程与心愿储蓄',
    settings: '驾驶员档案与装扮',
    picker: '整备记录月份索引',
  };
  const profileArt = {
    '#profile-assets-entry': 'entries/budget',
    '#profile-recognition-entry': 'objects/scan',
    '#profile-invite-entry': 'entries/gift',
    '#profile-memory-lane': 'objects/camera',
    '#backup': 'objects/case',
    '#profile-theme': 'entries/gear',
    '.profile-haptics-row': 'objects/tools',
    '#profile-app-lock': 'objects/privacy-lock',
    '#profile-privacy': 'privacy-shield',
    '#profile-feedback': 'objects/dish',
    '#profile-about': 'objects/haro',
  };
  const art = piece => root + 'assets/' + piece + '.webp';
  const hangarArt = file => root + 'assets/home-hangar/' + file;

  function image(piece, customSrc) {
    const img = document.createElement('img');
    img.src = customSrc || art(piece);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;

    const home = dom.querySelector('#home');
    const hangarScene = document.createElement('div');
    hangarScene.className = 'wb-hangar-scene';
    hangarScene.setAttribute('aria-hidden', 'true');
    home.prepend(hangarScene);

    const omniIcon = dom.querySelector('#home .hub-omni-icon');
    if (omniIcon) {
      omniIcon.innerHTML = '<svg viewBox="0 0 32 32" aria-hidden="true" fill="none" stroke="#cd332c" stroke-width="2.35" stroke-linecap="round"><circle cx="16" cy="16" r="10"/><path d="M16 2.4v5.8M16 23.8v5.8M2.4 16h5.8M23.8 16h5.8"/><circle cx="16" cy="16" r="2.6" fill="#cd332c" stroke="none"/></svg>';
    }
    const omniCopy = dom.querySelector('#home .hub-omni-copy');
    if (omniCopy) {
      omniCopy.textContent = '搜账单 · 查功能 · 问「今年模型整备花多少」';
    }

    for (const button of dom.querySelectorAll('#home [data-service].hub-service')) {
      const key = button.dataset.service;
      const prefix = button.closest('.hub-primary') ? 'pri-' : 'svc-';
      // Leave the live reimbursement badge in the same slot as the shared controller expects.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(image('', hangarArt(prefix + key + '.webp')));
    }

    const monthBudget = dom.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '机体与节奏极稳';
    }

    for (const [selector, piece] of Object.entries(profileArt)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      if (well) {
        well.classList.add('wb-instrument');
        well.replaceChildren(image(piece));
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the measured SVG element for the entry sheet's FluidMotion origin.
      const svg = button.querySelector('.nav-face > svg');
      const img = document.createElementNS(svg.namespaceURI, 'image');
      if (button.id === 'manual-add') {
        svg.setAttribute('viewBox', '0 0 156 102');
        img.setAttribute('width', '156');
        img.setAttribute('height', '102');
        img.setAttribute('href', hangarArt('shield-add.svg'));
        svg.replaceChildren(img);
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else {
        const tab = button.dataset.tab;
        svg.setAttribute('viewBox', '0 0 64 48');
        img.setAttribute('width', '64');
        img.setAttribute('height', '48');
        img.setAttribute('href', hangarArt('nav-' + tab + '.webp'));
        svg.replaceChildren(img);
        if (tab === 'ledger') {
          button.querySelector('.nav-face > span').textContent = '明细';
          button.setAttribute('aria-label', '明细');
        }
      }
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.className = 'theme-card wb-catalog';
    card.innerHTML = '<div class="wb-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(image('objects/haro'));
    return card;
  }

  LedgerThemes.register({
    ...base,
    id,
    root,
    extended: true,
    title: '机动战士高达 · 白色基地整备库',
    shell,
    catalogCard,
    styles: [...base.styles, 'layout.css', 'hangar.css', 'surfaces.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(k => [k, root + 'previews/' + k + '.webp'])),
    previewScene(k) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[k];
    },
    postedNotice(text) {
      const frag = document.createDocumentFragment(), stamp = image('objects/check');
      stamp.className = 'wb-posted';
      frag.append(stamp, document.createTextNode(text));
      return frag;
    },
  });
}
