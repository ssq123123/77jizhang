'use strict';

{
  const id = 'theme-58';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-mural/' + name;
  const scenes = {
    home: '丝路钱袋与待办', ledger: '收支明细', manual: '记一笔与流金键盘',
    plans: '心愿与缴费计划', settings: '我的账本与装扮', picker: '账单月份选择'
  };
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'mirror',
    'profile-invite-entry': 'gift', 'profile-memory-lane': 'map', backup: 'library',
    'profile-theme': 'flower', 'profile-app-lock': 'lock', 'profile-privacy': 'lock',
    'profile-feedback': 'parcel', 'profile-about': 'gate'
  };

  function figure(name) {
    const image = document.createElement('img');
    image.src = art(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homeFigure(name) {
    const image = document.createElement('img');
    image.src = homeArt(name + '.webp');
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.querySelector('#home');

    const muralHeader = document.createElement('div');
    muralHeader.className = 'dh-mural-header';
    muralHeader.setAttribute('aria-hidden', 'true');
    home.prepend(muralHeader);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年丝路旅费多少」';

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '节奏极稳';

    for (const entry of home.querySelectorAll('.hub-service[data-service]')) {
      entry.querySelector('.hub-icon > :first-child').replaceWith(homeFigure(entry.dataset.service));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the measured SVG: FluidMotion uses it as the manual sheet's origin.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[button.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('dh58-object'); icon.replaceChildren(figure(name)); }
    }
    dom.querySelector('#t2-sticker-title').textContent = '分类彩绘图案';
    dom.querySelector('#t2-rp-change').textContent = '换图案 ›';
    dom.querySelector('#t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card dh58-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="dh58-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('hero'));
    return card;
  }

  LedgerThemes.register({...layout, id, root, shell, title: '敦煌藻井流金与丝路驼铃', extended: true, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/mural.css', 'foundation/home-mural.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      const seal = figure('receipt');
      seal.className = 'dh58-posted';
      notice.append(seal, document.createTextNode(text));
      return notice;
    }
  });
}
