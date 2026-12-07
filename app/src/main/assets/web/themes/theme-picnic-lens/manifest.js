'use strict';

{
  const id = 'theme-picnic-lens';
  const directory = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => directory + 'assets/' + name + '.webp';
  const homeArt = name => directory + 'assets/home-picnic/' + name + '.webp';
  const tabArt = {
    home: ['nav-home', 436, 428],
    ledger: ['nav-ledger', 434, 304],
    manual: ['nav-add', 456, 480],
    plans: ['nav-plans', 408, 327],
    settings: ['nav-settings', 349, 374]
  };
  const tabLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的'
  };
  const scenes = {
    home: '森林野餐放大镜手账',
    ledger: '绣线收支手账',
    manual: '野餐布标签键盘',
    plans: '心愿计划手账',
    settings: '我的野餐手账',
    picker: '布签月份索引'
  };
  const profile = {
    'profile-assets-entry': 'coin-purse',
    'profile-recognition-entry': 'objects/detective',
    'profile-invite-entry': 'gift',
    'profile-memory-lane': 'camera',
    backup: 'objects/cloud-spool',
    'profile-theme': 'gear',
    'profile-app-lock': 'objects/privacy-lock',
    'profile-privacy': 'privacy-shield',
    'profile-feedback': 'objects/receipt-envelope',
    'profile-about': 'nav-cottage'
  };

  function figure(name) {
    const img = document.createElement('img');
    img.src = art(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeFigure(name) {
    const img = document.createElement('img');
    img.src = homeArt(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncPicnicRail(rail) {
    // The first chip can be a live reimbursement, review or credit reminder.
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    chip.dataset.railQuery = '放大镜';
    const label = chip.querySelector('.hub-rail-face > span:last-child');
    if (label.textContent !== '蛛丝马迹·查清每一笔！') label.textContent = '蛛丝马迹·查清每一笔！';
  }

  function observeLivePicnicRail() {
    const bind = () => {
      const rail = document.querySelector('html[data-ledger-theme="theme-picnic-lens"] #hub-quick-rail');
      if (!rail || rail._plRailObserver) return;
      syncPicnicRail(rail);
      const obs = new MutationObserver(() => syncPicnicRail(rail));
      obs.observe(rail, { childList: true, subtree: true });
      rail._plRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  class PicnicLensPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.syncCockpit());
      this.observer.observe(this, { childList: true, subtree: true });
      this.syncCockpit();
      observeLivePicnicRail();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    syncCockpit() {
      const img = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (img && img.getAttribute('src') !== homeArt('cockpit-hero')) img.src = homeArt('cockpit-hero');
      const spent = this.querySelector('.hub-story-row > span:first-child b');
      if (spent && /^¥[\d,]+$/.test(spent.textContent)) spent.append('.00');
    }
  }
  if (!customElements.get('picnic-lens-purse')) {
    customElements.define('picnic-lens-purse', PicnicLensPurse);
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      // The shared channel paints before this pack's final stylesheet arrives.
      // Use its plain home token so no textile URL resolves against the shared CSS.
      home.style.setProperty('--t2-canvas', 'var(--t2-home-canvas)');
      const header = document.createElement('div');
      header.className = 'pl-picnic-header';
      header.setAttribute('role', 'img');
      header.setAttribute('aria-label', '森林探险家 · 蜜桃小狐野餐放大镜手账');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「拿放大镜查查奶茶花多少」';
      }

      syncPicnicRail(home.querySelector('#hub-quick-rail'));

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        // The reimbursement count is the icon's sibling; preserve it intact.
        const iconSlot = button.querySelector('.hub-icon > :first-child');
        if (iconSlot) iconSlot.replaceWith(homeFigure(button.dataset.service));
      }

      const host = dom.getElementById('hub-month-budget');
      if (host) {
        const purse = document.createElement('picnic-lens-purse');
        purse.id = host.id;
        purse.className = host.className;
        purse.dataset.steadyLabel = '线索清晰·账目零漏';
        host.replaceWith(purse);
      }

      const motto = document.createElement('p');
      motto.className = 'pl-motto';
      motto.textContent = '春日野餐相机与裙装心愿 · 用放大镜守护每一分可爱预算';
      const feed = home.querySelector('#hub-feed');
      feed.before(motto);
      feed.after(home.querySelector('#hub-crown-actions'));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The measured SVG remains the origin of the existing manual-entry transition.
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const [name, width, height] = tabArt[isManual ? 'manual' : button.dataset.tab];
      image.setAttribute('href', homeArt(name));
      image.setAttribute('width', width);
      image.setAttribute('height', height);
      image.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      svg.setAttribute('viewBox', '0 0 ' + width + ' ' + height);
      svg.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      svg.replaceChildren(image);

      const txt = isManual ? '记一笔' : tabLabels[button.dataset.tab];
      if (txt) {
        button.setAttribute('aria-label', txt);
        let span = svg.nextElementSibling;
        if (!span) {
          span = document.createElement('span');
          svg.after(span);
        }
        span.textContent = txt;
      }
    }

    for (const [key, object] of Object.entries(profile)) {
      const frame = dom.querySelector('#' + key + ' > .profile-icon');
      if (!frame) continue;
      frame.classList.add('picnic-applique');
      frame.replaceChildren(figure(object));
    }

    const stickerTitle = dom.querySelector('#t2-sticker-title');
    if (stickerTitle) stickerTitle.textContent = '分类刺绣贴';
    const rpChange = dom.querySelector('#t2-rp-change');
    if (rpChange) rpChange.textContent = '换绣贴 ›';

    observeLivePicnicRail();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.className = 'theme-card picnic-lens-card';
    card.innerHTML = '<div class="picnic-lens-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('coin-purse'));
    return card;
  }

  LedgerThemes.register({
    ...layout,
    id,
    title: '玲娜贝儿与达菲家族',
    root: directory,
    extended: true,
    shell,
    catalogCard,
    styles: [...layout.styles, 'layout.css', 'atelier.css', 'bookbinding.css', 'garden-pages.css', 'home.css', 'home-picnic.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, directory + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const receipt = figure('objects/floral-stamp');
      receipt.className = 'picnic-postmark';
      const fragment = document.createDocumentFragment();
      fragment.append(receipt, document.createTextNode(text));
      return fragment;
    }
  });
}
