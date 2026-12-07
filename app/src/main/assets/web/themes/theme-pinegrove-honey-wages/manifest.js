'use strict';

{
  const id = 'theme-pinegrove-honey-wages';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '林场工资单与蜂蜜树洞', ledger: '白桦装订的收支明细', manual: '木牌分类与年轮记账台',
    plans: '林场日历与心愿蜜罐', settings: '护林员的随身物件', picker: '白桦账册月份索引',
  };
  const profile = {
    '#profile-assets-entry': 'entries/budget', '#profile-recognition-entry': 'objects/radio',
    '#profile-invite-entry': 'entries/gift', '#profile-memory-lane': 'objects/camera', '#backup': 'objects/parcel',
    '#profile-theme': 'objects/honey-bank', '.profile-haptics-row': 'objects/headphones', '#profile-app-lock': 'objects/privacy-lock',
    '#profile-privacy': 'objects/key', '#profile-feedback': 'objects/feedback', '#profile-about': 'objects/cone',
  };
  const homeArt = stem => root + 'assets/home-pinegrove/' + stem + '.webp';
  const navSize = { home: [160, 104], ledger: [118, 101], add: [224, 113], plans: [135, 105], settings: [158, 101] };

  // Resolve the existing stock texture before start() attaches the tab stylesheets.
  // Otherwise Chromium resolves the inherited URL relative to each consuming sheet.
  const stockUrl = new URL('assets/birch-grain.svg', document.currentScript.src);
  const stockBinding = document.createElement('style');
  stockBinding.textContent = 'html:root[data-ledger-theme="' + id + '"]{--pg-grain:url("' + stockUrl.href + '")}';
  document.head.append(stockBinding);

  function picture(stem) {
    const img = document.createElement('img');
    img.src = root + 'assets/' + stem + '.webp';
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homePicture(stem) {
    const img = document.createElement('img');
    img.src = homeArt(stem);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  class PinegroveQuickRail extends HTMLElement {
    connectedCallback() {
      const rail = this.firstElementChild;
      const decorate = () => {
        // The first suggestion can become a real pending-reimbursement or review action.
        const chip = rail.lastElementChild;
        chip.dataset.railQuery = '工资';
        chip.querySelector('.hub-rail-face > span').textContent = '守住树洞·绝不被扣薪！';
      };
      this.observer = new MutationObserver(decorate);
      this.observer.observe(rail, { childList: true });
      decorate();
    }
    disconnectedCallback() { this.observer.disconnect(); }
  }

  class PinegroveHoneyPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.paint());
      this.observer.observe(this, { childList: true });
      this.paint();
    }
    disconnectedCallback() {
      this.observer.disconnect();
    }
    paint() {
      const art = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (art) art.src = homeArt('cockpit-hero');
      const spent = this.querySelector('.hub-story-row > span:first-child b');
      if (spent && /^¥[\d,]+$/.test(spent.textContent)) spent.append('.00');
      for (const figure of this.querySelectorAll('.hub-hero-figure, .hub-safe-val')) {
        figure.style.setProperty('--pg-chars', figure.textContent.length);
      }
      const fill = this.querySelector('.toy25-calendar-fill');
      if (fill) this.style.setProperty('--pg-day', fill.style.width);
    }
  }

  if (!customElements.get('pinegrove-honey-purse')) {
    customElements.define('pinegrove-honey-purse', PinegroveHoneyPurse);
  }
  if (!customElements.get('pinegrove-quick-rail')) {
    customElements.define('pinegrove-quick-rail', PinegroveQuickRail);
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const dom = tpl.content;
    const home = dom.querySelector('#home');

    if (home) {
      home.classList.add('pg-home');
      const header = document.createElement('div');
      header.className = 'pg-pinegrove-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「李老板这个月发工资了吗」';

      const rail = home.querySelector('#hub-quick-rail');
      const railSkin = document.createElement('pinegrove-quick-rail');
      rail.replaceWith(railSkin);
      railSkin.append(rail);

      const motto = document.createElement('p');
      motto.className = 'pg-motto';
      motto.textContent = '过年回家高铁票与年货储蓄金 · 森林护得好钱包鼓得早';
      home.querySelector('.hub-sticky-head').after(motto);
      const channelTools = document.createElement('div');
      channelTools.className = 'pg-channel-tools';
      channelTools.append(home.querySelector('#hub-live-pill'), home.querySelector('#hub-crown-actions'));
      home.querySelector('#hub-feed').after(channelTools);

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        // Preserve live .hub-badge sibling inside .hub-icon
        tile.querySelector('.hub-icon').firstElementChild.replaceWith(homePicture(tile.dataset.service));
      }

      const host = dom.getElementById('hub-month-budget');
      if (host) {
        const purse = document.createElement('pinegrove-honey-purse');
        purse.id = host.id;
        purse.className = host.className;
        purse.dataset.steadyLabel = '工资到账·蜂蜜满洞';
        host.replaceWith(purse);
      }
    }

    for (const [key, piece] of Object.entries(profile)) {
      const well = dom.querySelector(key + ' > .profile-icon');
      if (well) {
        well.classList.add('pg-profile-piece');
        well.replaceChildren(picture(piece));
      }
    }

    const tabLabels = { home: '首页', ledger: '明细', plans: '计划', settings: '我的' };
    dom.getElementById('primary-navigation').classList.add('pg-nav');
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const key = isManual ? 'add' : button.dataset.tab;
      const [w, h] = navSize[key];
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 ' + w + ' ' + h);
      svg.style.setProperty('--prop-w', w);
      svg.style.setProperty('--prop-h', h);
      sprite.setAttribute('width', w);
      sprite.setAttribute('height', h);
      sprite.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      sprite.setAttribute('href', homeArt('nav-' + key));
      svg.replaceChildren(sprite);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        let span = svg.nextElementSibling;
        if (!span) {
          span = document.createElement('span');
          svg.after(span);
        }
        span.textContent = '记一笔';
      } else {
        const txt = tabLabels[button.dataset.tab];
        if (txt) {
          button.setAttribute('aria-label', txt);
          if (svg.nextElementSibling) svg.nextElementSibling.textContent = txt;
        }
      }
    }

    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.className = 'theme-card pg-wages-card';
    card.innerHTML = '<div class="pg-wages-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(picture('objects/widget-mark'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '光头强的工资单与蜂蜜树洞', shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/stock.css', 'home.css', 'rooms.css', 'home-pinegrove.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) { const el = document.getElementById('t2-scene-desc'); if (el) el.textContent = scenes[scene]; },
  });
}
