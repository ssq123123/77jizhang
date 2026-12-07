'use strict';

{
  const id = 'theme-xihong-chequebook';
  const root = 'themes/' + id + '/';
  const shared = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '俱乐部钱袋与待办', ledger: '收支支票簿', manual: '签一张记账单',
    plans: '赛季心愿与缴费', settings: '俱乐部账房', picker: '月度对账联'
  };
  const profileArt = {
    '#profile-assets-entry': 'budget', '#profile-recognition-entry': 'widget-voice',
    '#profile-invite-entry': 'gift', '#profile-memory-lane': 'installment',
    '#backup': 'books', '#profile-theme': 'balloon', '.profile-haptics-row': 'stats',
    '#profile-app-lock': 'privacy-lock', '#profile-privacy': 'privacy-shield',
    '#profile-feedback': 'reimburse', '#profile-about': 'wishes'
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };

  function object(name) {
    const image = document.createElement('img');
    image.src = root + 'assets/objects/' + name + '.webp';
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homeAsset(file) {
    return root + 'assets/home-xihong/' + file;
  }

  function homeObject(name) {
    const image = document.createElement('img');
    image.src = homeAsset(name + '.webp');
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function syncXihongRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    chip.dataset.railQuery = '脂肪险';
    chip.removeAttribute('data-service');
    const label = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    if (label && label.textContent !== '脂肪险赔付核算') {
      label.textContent = '脂肪险赔付核算';
    }
  }

  function observeLiveXihongRail() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._xhRailObserver) return;
      syncXihongRail(rail);
      const obs = new MutationObserver(() => syncXihongRail(rail));
      obs.observe(rail, { childList: true, subtree: true });
      rail._xhRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  class XihongChequePurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.syncRuler());
      this.observer.observe(this, { childList: true });
      this.syncRuler();
      observeLiveXihongRail();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    syncRuler() {
      const art = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (art) {
        art.src = homeAsset('duoyu-bust-gold.webp');
        art.width = 600;
        art.height = 350;
      }
      const wrap = this.querySelector('.hub-ruler-wrap');
      const tag = wrap && wrap.querySelector('.hub-pin-tag');
      if (!wrap || !tag) return;
      const m = tag.textContent.match(/\d+%/);
      if (m) {
        wrap.style.setProperty('--xh-day', m[0]);
        wrap.dataset.dayPct = m[0];
      }
    }
  }
  if (!customElements.get('xihong-cheque-purse')) {
    customElements.define('xihong-cheque-purse', XihongChequePurse);
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = shared.shell(pages, assets);
    const dom = tpl.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'xh-mansion-header';
      header.setAttribute('aria-hidden', 'true');
      const panorama = homeObject('mansion-fountain');
      panorama.width = 1440;
      panorama.height = 432;
      panorama.fetchPriority = 'high';
      header.append(panorama);
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「十亿怎么花才合规？」';
      }
      syncXihongRail(home.querySelector('#hub-quick-rail'));
    }

    for (const tile of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // The other child of the reimbursement icon is the live pending-count badge (#hub-reimburse-count).
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeObject(tile.dataset.service));
    }

    const host = dom.getElementById('hub-month-budget');
    if (host) {
      const purse = document.createElement('xihong-cheque-purse');
      purse.id = host.id;
      purse.className = host.className;
      purse.dataset.steadyLabel = '痛失暴跌·资产极稳';
      host.replaceWith(purse);
    }

    for (const [selector, art] of Object.entries(profileArt)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      if (well) {
        well.classList.add('xh-profile-object');
        well.replaceChildren(object(art));
      }
    }

    dom.querySelector('#t2-sticker-title').textContent = '俱乐部分类徽章';
    dom.querySelector('#t2-rp-change').textContent = '换徽章 ›';
    const skinBar = dom.querySelector('#t2-widget-skin-bar');
    if (skinBar) skinBar.setAttribute('aria-label', '桌面小组件外观');

    // FluidMotion measures #manual-add .nav-face > svg as the origin of the real manual-entry sheet.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', isManual ? '0 0 112 64' : '0 0 64 64');
      sprite.setAttribute('width', isManual ? '112' : '64');
      sprite.setAttribute('height', '64');
      sprite.setAttribute('href', homeAsset((isManual ? 'nav-manual' : navIcons[button.dataset.tab]) + '.webp'));
      svg.replaceChildren(sprite);
      if (isManual) {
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

    observeLiveXihongRail();
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card xh-cheque-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="xh-cheque-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(object('budget-still'));
    return card;
  }

  LedgerThemes.register({
    ...shared, id, root, shell, title: '王多鱼的花钱挑战', extended: true,
    styles: [
      ...shared.styles,
      'foundation/layout.css',
      'foundation/club.css',
      'foundation/home.css',
      'foundation/counter.css',
      'foundation/home-xihong.css'
    ],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    catalogCard,
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[scene];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const receipt = object('reimburse');
      receipt.className = 'xh-receipt-stamp';
      fragment.append(receipt, document.createTextNode(text));
      return fragment;
    }
  });
}
