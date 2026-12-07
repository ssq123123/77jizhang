'use strict';

{
  const id = 'theme-rabbit-tea-china';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/' + name + '.webp';
  const homeArt = name => root + 'assets/home-wonderland/' + name + '.webp';
  const scenes = {
    home: '玫瑰茶园与月度钱袋', ledger: '描金账簿与收支明细', manual: '骨瓷分类与金额键盘',
    plans: '心愿茶罐与缴费日历', settings: '白兔的茶具柜', picker: '怀表月份盘'
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };
  const tabLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的'
  };
  const personal = {
    'profile-assets-entry': 'objects/purse', 'profile-recognition-entry': 'objects/watch',
    'profile-invite-entry': 'entries/gift', 'profile-memory-lane': 'entries/gear', backup: 'objects/journal',
    'profile-theme': 'objects/teapot', 'profile-app-lock': 'objects/privacy-lock', 'profile-privacy': 'objects/privacy-lock',
    'profile-feedback': 'objects/book', 'profile-about': 'objects/pavilion'
  };

  function image(name) {
    const node = document.createElement('img');
    node.alt = '';
    node.draggable = false;
    node.src = art(name);
    return node;
  }

  function homeImage(name) {
    const node = document.createElement('img');
    node.alt = '';
    node.draggable = false;
    node.src = homeArt(name);
    return node;
  }

  class RabbitTeaShortcuts extends HTMLElement {
    connectedCallback() {
      const relabel = () => {
        const chip = this.querySelector('.hub-rail-chip:last-child');
        if (!chip) return;
        chip.dataset.railQuery = '预算';
        chip.querySelector('.hub-rail-face > span').textContent = '白兔怀表·准点守预算';
      };
      this.observer = new MutationObserver(relabel);
      this.observer.observe(this, {childList: true});
      relabel();
    }
    disconnectedCallback() {
      this.observer.disconnect();
    }
  }

  class RabbitTeaPurse extends HTMLElement {
    connectedCallback() {
      const dress = () => {
        const illustration = this.querySelector('.hub-clay-art, .hub-unconf-art');
        if (illustration) illustration.src = homeArt('cockpit-hero');
        const spent = this.querySelector('.hub-story-row > span:first-child > b');
        if (spent && /^¥[\d,]+$/.test(spent.textContent)) spent.append('.00');
      };
      this.observer = new MutationObserver(dress);
      this.observer.observe(this, {childList: true});
      dress();
    }
    disconnectedCallback() {
      this.observer.disconnect();
    }
  }

  if (!customElements.get('rabbit-tea-shortcuts')) {
    customElements.define('rabbit-tea-shortcuts', RabbitTeaShortcuts);
  }
  if (!customElements.get('rabbit-tea-purse')) {
    customElements.define('rabbit-tea-purse', RabbitTeaPurse);
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const dom = tpl.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = homeImage('scene-header');
      header.className = 'rt-wonderland-header';
      header.alt = '要迟到啦！账单日别忘啦！';
      header.fetchPriority = 'high';
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「非生日下午茶花了多少」';

      const rail = home.querySelector('#hub-quick-rail');
      const shortcuts = document.createElement('rabbit-tea-shortcuts');
      for (const {name, value} of rail.attributes) shortcuts.setAttribute(name, value);
      shortcuts.append(...rail.childNodes);
      rail.replaceWith(shortcuts);

      const motto = document.createElement('p');
      motto.className = 'rt-tea-motto';
      motto.textContent = '英伦骨瓷茶具收藏心愿储蓄 · 哪怕掉进兔子洞账目也一丝不乱';
      const feedTools = document.createElement('div');
      feedTools.className = 'rt-feed-tools';
      feedTools.append(home.querySelector('#hub-live-pill'), home.querySelector('#hub-crown-actions'));
      home.querySelector('#hub-feed').before(motto, feedTools);

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        // Preserve the live reimbursement .hub-badge sibling element.
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(homeImage(button.dataset.service));
      }

      const budgetHost = dom.getElementById('hub-month-budget');
      if (budgetHost) {
        const purse = document.createElement('rabbit-tea-purse');
        purse.id = budgetHost.id;
        purse.className = budgetHost.className;
        purse.dataset.steadyLabel = '准时不慌·茶香盈袖';
        budgetHost.replaceWith(purse);
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const face = button.querySelector('.nav-face > svg');
      if (!face) continue;
      const add = button.id === 'manual-add';
      const iconName = add ? 'nav-add' : navIcons[button.dataset.tab];
      if (!iconName) continue;

      const piece = document.createElementNS(face.namespaceURI, 'image');
      // Retain the measured SVG and its original button for the manual-sheet transition.
      const [w, h] = add ? [493, 449] : ({home:[490,394], ledger:[385,358], plans:[440,351], settings:[459,413]})[button.dataset.tab];
      face.setAttribute('viewBox', `0 0 ${w} ${h}`);
      piece.setAttribute('href', homeArt(iconName));
      piece.setAttribute('width', w);
      piece.setAttribute('height', h);
      face.replaceChildren(piece);

      if (add) {
        button.setAttribute('aria-label', '记一笔');
        let label = face.nextElementSibling;
        if (!label) {
          label = document.createElement('span');
          face.after(label);
        }
        label.textContent = '记一笔';
      } else {
        const txt = tabLabels[button.dataset.tab];
        if (txt) {
          button.setAttribute('aria-label', txt);
          if (face.nextElementSibling) face.nextElementSibling.textContent = txt;
        }
      }
    }

    for (const [key, name] of Object.entries(personal)) {
      const slot = dom.querySelector('#' + key + ' > .profile-icon');
      if (slot) {
        slot.classList.add('rt-piece');
        slot.replaceChildren(image(name));
      }
    }
    const haptics = dom.querySelector('.profile-haptics-row > .profile-icon');
    if (haptics) {
      haptics.classList.add('rt-piece');
      haptics.replaceChildren(image('manual-entry/phone'));
    }
    const stickerTitle = dom.querySelector('#t2-sticker-title');
    if (stickerTitle) stickerTitle.textContent = '分类瓷章';
    const rpChange = dom.querySelector('#t2-rp-change');
    if (rpChange) rpChange.textContent = '换瓷章 ›';

    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card rt-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b><b data-theme-current hidden>当前使用中</b></span></div>';
    const rabbit = image('objects/rabbit');
    rabbit.loading = 'lazy';
    card.append(rabbit);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '白兔怀表与骨瓷茶单', shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'porcelain.css', 'surfaces.css', 'home.css', 'home-wonderland.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const el = document.getElementById('t2-scene-desc');
      if (el) el.textContent = scenes[scene];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const seal = image('objects/book');
      seal.className = 'rt-posted';
      fragment.append(seal, document.createTextNode(text));
      return fragment;
    }
  });
}
