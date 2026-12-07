'use strict';

{
  const id = 'theme-27';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = name => root + 'assets/home-peanut/' + name;
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const scenes = {
    home: '阿尼亚和邦德的钱袋中枢',
    ledger: '伊甸学院收支手账',
    picker: '翻阅账单月份',
    manual: '学院铭牌键盘',
    plans: '任务日历与心愿金星',
    settings: '我的账本与装扮',
  };

  function image(key, source = art) {
    const node = document.createElement('img');
    node.src = source(key);
    node.alt = '';
    node.draggable = false;
    return node;
  }

  function patchPeanutQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('span:last-child');
    if (span && span.textContent !== '攒够一箱大花生') {
      span.textContent = '攒够一箱大花生';
    }
  }

  function bindPeanutQuickRail() {
    if (LedgerThemes.current() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.pvPeanutBound === '1') return;
    rail.dataset.pvPeanutBound = '1';
    patchPeanutQuickRail(rail);
    new MutationObserver(() => {
      if (LedgerThemes.current() !== id) return;
      patchPeanutQuickRail(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);

    const home = tpl.content.querySelector('#home');
    if (home) {
      const lounge = document.createElement('div');
      lounge.className = 'pv-lounge-scene';
      lounge.setAttribute('aria-hidden', 'true');
      home.prepend(lounge);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年花生点心多少」';
      }
      patchPeanutQuickRail(home.querySelector('#hub-quick-rail'));
    }

    for (const tile of tpl.content.querySelectorAll('#home .hub-service[data-service]')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(image(tile.dataset.service + '.webp', homeArt));
    }

    for (const tab of tpl.content.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this exact SVG when morphing the central button into manual entry.
      const svg = tab.querySelector('.nav-face > svg');
      const node = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = tab.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      node.setAttribute('width', '64');
      node.setAttribute('height', '64');
      node.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[tab.dataset.tab]));
      svg.replaceChildren(node);
      if (isManual) {
        tab.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (tab.dataset.tab === 'ledger') {
        tab.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    const tools = {
      'profile-recognition-entry': 'reimburse', 'profile-invite-entry': 'gift', 'profile-memory-lane': 'books',
      backup: 'budget', 'profile-theme': 'wishes', 'profile-app-lock': 'gear', 'profile-privacy': 'credit',
      'profile-feedback': 'installment', 'profile-about': 'anya', 'profile-assets-entry': 'budget',
    };
    for (const [key, subject] of Object.entries(tools)) {
      const well = tpl.content.querySelector('#' + key + ' > .profile-icon');
      if (well) { well.classList.add('pv-prop'); well.replaceChildren(image(subject)); }
    }

    document.addEventListener('DOMContentLoaded', () => {
      if (LedgerThemes.current() !== id) return;
      bindPeanutQuickRail();
    }, { once: true });
    if (document.readyState !== 'loading') {
      queueMicrotask(bindPeanutQuickRail);
    }

    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card pv-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="pv-card-copy"><small>SPY×FAMILY</small><strong data-theme-title></strong><div><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(image('hero'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '阿尼亚的花生金库', extended: true, shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/academy.css', 'foundation/home-peanut.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) { const caption = document.getElementById('t2-scene-desc'); if (caption) caption.textContent = scenes[key]; },
  });
}
