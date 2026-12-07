'use strict';

{
  const id = 'theme-palico-canteen';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/' + name + '.webp';
  const homeArt = name => root + 'assets/home-canteen/' + name + '.webp';
  const scenes = {
    home: '海湾猫饭亭与公会委托', ledger: '公会账簿与收支明细', manual: '工坊记账台与数字键盘',
    plans: '心愿钱袋与缴费委托', settings: '猎人名册与装扮', picker: '账簿月份索引'
  };
  const profile = {
    'profile-assets-entry': 'entries/budget', 'profile-recognition-entry': 'objects/camera',
    'profile-invite-entry': 'entries/gift', 'profile-memory-lane': 'objects/map', backup: 'objects/library',
    'profile-theme': 'objects/chef', 'profile-app-lock': 'objects/privacy-lock',
    'profile-privacy': 'objects/shield', 'profile-feedback': 'objects/dispatch', 'profile-about': 'objects/palico'
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };

  function figure(name) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = art(name);
    return img;
  }

  function homeFigure(name, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.alt = '';
    img.draggable = false;
    img.src = homeArt(name);
    return img;
  }

  function syncCanteenRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    chip.dataset.railQuery = '烤肉聚餐';
    const label = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    if (label && label.textContent !== '猫饭攻击力大UP') label.textContent = '猫饭攻击力大UP';
  }

  function observeLiveCanteenRail() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._pcRailObserver) return;
      syncCanteenRail(rail);
      const obs = new MutationObserver(() => syncCanteenRail(rail));
      obs.observe(rail, { childList: true, subtree: true });
      rail._pcRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  class PalicoCanteenPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.alignLane());
      this.observer.observe(this, { childList: true });
      this.alignLane();
      observeLiveCanteenRail();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    alignLane() {
      const lane = this.querySelector('.hub-ruler-wrap');
      if (!lane) return;
      const amount = node => node ? Number(node.textContent.replace(/[¥,]/g, '')) : 0;
      const limit = amount(this.querySelector('.hub-stage-total b'));
      if (limit > 0) {
        const percent = node => Math.max(0, Math.min(100, 100 * amount(node) / limit));
        const spent = this.querySelector('.hub-story-row > span:first-child b');
        const used = percent(spent);
        spent.textContent = '¥' + amount(spent).toLocaleString('zh-CN', {
          minimumFractionDigits: 2, maximumFractionDigits: 2
        });
        lane.style.setProperty('--pc-used', used + '%');
        const reserved = this.querySelector('.hub-story-row > .is-sky b');
        if (reserved) lane.style.setProperty('--pc-reserved', Math.min(100 - used, percent(reserved)) + '%');
      }
      const pinTag = lane.querySelector('.hub-pin-tag');
      const dayMatch = pinTag && pinTag.textContent.match(/\d+%/);
      if (dayMatch) lane.style.setProperty('--pc-day', dayMatch[0]);
    }
  }
  if (!customElements.get('palico-canteen-purse')) {
    customElements.define('palico-canteen-purse', PalicoCanteenPurse);
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'pc-roast-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年烤肉聚餐多少」';

      syncCanteenRail(home.querySelector('#hub-quick-rail'));
    }

    for (const entry of dom.querySelectorAll('#home .hub-service')) {
      // The sibling badge (#hub-reimburse-count) stays live; only replace the icon art child.
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(homeFigure(entry.dataset.service));
    }

    const host = dom.getElementById('hub-month-budget');
    if (host) {
      const purse = document.createElement('palico-canteen-purse');
      purse.id = host.id;
      purse.className = host.className;
      purse.dataset.steadyLabel = '猫饭增益·极稳';
      host.replaceWith(purse);
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const add = button.id === 'manual-add';
      const svg = button.querySelector('.nav-face > svg');
      const stamp = document.createElementNS(svg.namespaceURI, 'image');
      const width = add ? 128 : 64;
      const height = add ? 96 : 64;
      stamp.setAttribute('href', homeArt(add ? 'nav-manual' : navIcons[button.dataset.tab]));
      stamp.setAttribute('width', width);
      stamp.setAttribute('height', height);
      // FluidMotion uses the existing SVG's bounds as the origin of the manual-entry sheet.
      svg.setAttribute('viewBox', '0 0 ' + width + ' ' + height);
      if (add) svg.setAttribute('preserveAspectRatio', 'none');
      svg.replaceChildren(stamp);
      if (add) {
        button.setAttribute('aria-label', '记一笔');
        if (!svg.nextElementSibling) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('pc-menu-art'); icon.replaceChildren(figure(name)); }
    }

    observeLiveCanteenRail();
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card palico-canteen-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="palico-card-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('objects/purse'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '怪物猎人 · 海湾猫饭亭', root, extended: true,
    styles: [...layout.styles, 'layout.css', 'material-assets.css', 'suite.css', 'home.css', 'home-canteen.css'],
    shell, catalogCard,
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (!caption) return;
      caption.textContent = scenes[scene];
      if (scene === 'manual' && typeof window.LedgerNative?.auditionPalicoCanteen === 'function') {
        const listen = document.createElement('button');
        listen.type = 'button';
        listen.className = 'pc-catalog-listen';
        listen.textContent = '试听公会盖印';
        listen.onclick = () => { listen.textContent = window.LedgerNative.auditionPalicoCanteen() || '试听公会盖印'; };
        caption.append(listen);
      }
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const seal = figure('objects/paw-seal');
      seal.className = 'pc-posted-seal';
      fragment.append(seal, document.createTextNode(text));
      return fragment;
    }
  });
}
