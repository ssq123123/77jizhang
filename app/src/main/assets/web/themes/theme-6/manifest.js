'use strict';

{
  const root = 'themes/theme-6/';
  const base = LedgerThemes.layout('theme-2');
  const navHomeArt = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const profileArt = {
    'profile-recognition-entry': 'gear', 'profile-invite-entry': 'gift',
    'profile-assets-entry': 'budget', 'profile-memory-lane': 'books', backup: 'reimburse',
    'profile-theme': 'installment', 'profile-feedback': 'nav-ledger', 'profile-about': 'nav-profile',
  };
  const scenes = {
    home: '好友菜园 · 本月钱袋', ledger: '收支账本 · 逐笔明细', picker: '账单月份选择',
    manual: '分类贴纸 · 金额键盘', plans: '心愿储蓄 · 缴费计划', settings: '我的账本与装扮',
  };
  const objectUrl = key => root + 'assets/objects/' + key + '.webp';
  const homeUrl = key => root + 'assets/home-farm/' + key + '.webp';

  if (!customElements.get('qqfarm-wallet')) {
    customElements.define('qqfarm-wallet', class extends HTMLElement {
      connectedCallback() {
        const sync = () => {
          const pin = this.querySelector('.hub-ruler-pin');
          if (pin && pin.style.left) this.style.setProperty('--farm-pin', pin.style.left);
          const tag = this.querySelector('.hub-pin-tag');
          const m = tag && tag.textContent.match(/\d+%/);
          if (m) this.style.setProperty('--farm-elapsed', m[0]);
        };
        this.observer = new MutationObserver(sync);
        this.observer.observe(this, { childList: true });
        sync();
      }
      disconnectedCallback() {
        if (this.observer) this.observer.disconnect();
      }
    });
  }

  function illustration(key, urlFn = objectUrl) {
    const img = document.createElement('img');
    img.src = urlFn(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const shell = document.createElement('template');
    shell.innerHTML = base.shell(pages, assets);
    const content = shell.content;

    const omniCopy = content.querySelector('#home .hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年买菜水果多少」';

    for (const entry of content.querySelectorAll('#home .hub-service[data-service]')) {
      // Replace only the art. The live reimbursement count shares this wrapper.
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(illustration(entry.dataset.service, homeUrl));
    }

    const stage = content.querySelector('#hub-month-budget');
    if (stage) {
      const wallet = document.createElement('qqfarm-wallet');
      wallet.id = stage.id;
      wallet.className = stage.className;
      stage.replaceWith(wallet);
    }

    for (const item of content.querySelectorAll('#primary-navigation .nav-item')) {
      // The record-sheet transition measures the existing SVG, including on the plus button.
      const svg = item.querySelector('.nav-face > svg');
      const img = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = item.id === 'manual-add';
      img.setAttribute('href', homeUrl(isManual ? 'nav-manual' : navHomeArt[item.dataset.tab]));
      svg.setAttribute('viewBox', '0 0 64 64');
      img.setAttribute('width', '64');
      img.setAttribute('height', '64');
      svg.replaceChildren(img);
      if (isManual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
        item.setAttribute('aria-label', '记一笔');
      } else if (item.dataset.tab === 'ledger') {
        const label = item.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
        item.setAttribute('aria-label', '明细');
      }
    }

    for (const [id, art] of Object.entries(profileArt)) {
      content.querySelector('#' + id + ' .profile-icon').replaceChildren(illustration(art));
    }

    content.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="qq_farm" aria-pressed="false"><i class="t2-w-skin-dot qqfarm-swatch" aria-hidden="true"></i><span>QQ农场</span><em class="t2-w-skin-vip">VIP</em></button>');
    return shell.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card qqfarm-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="qqfarm-sign"><span class="qqfarm-edition">好友菜园</span>'
      + '<strong data-theme-title></strong><div class="qqfarm-badges"><span data-theme-current hidden>使用中</span>'
      + '<span data-theme-vip hidden>VIP 专属</span><span data-theme-available hidden>可用</span></div>'
      + '<span class="qqfarm-look">查看预览 ›</span></div>';
    card.append(illustration('penguin'));
    return card;
  }

  LedgerThemes.register({
    ...base, id: 'theme-6', title: 'QQ农场', root, extended: true, shell, catalogCard,
    styles: [...base.styles, 'foundation/layout.css', 'foundation/garden.css', 'foundation/home-farm.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[key];
    },
  });
}
