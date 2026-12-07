'use strict';

{
  const id = 'theme-39';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-handbag/' + name + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const profile = {'profile-assets-entry':'budget','profile-recognition-entry':'receipt','profile-invite-entry':'aa',
    'profile-memory-lane':'journal',backup:'books','profile-theme':'mother','profile-app-lock':'purse',
    'profile-privacy':'home','profile-feedback':'reimburse','profile-about':'profile'};
  const scenes = {home:'松林里的钱袋与待办',ledger:'桦木纸页上的收支明细',manual:'条纹手账与包扣键盘',
    plans:'旅行储蓄与缴费日历',settings:'姆明谷里的账本与装扮',picker:'选择账单月份'};

  function ink(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '手提包百宝箱守护') {
      span.textContent = '手提包百宝箱守护';
    }
    if (third.getAttribute('data-rail-query') !== '果酱松饼') {
      third.setAttribute('data-rail-query', '果酱松饼');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.m39Observed === '1') return;
    liveRail.dataset.m39Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'm39-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML = '<span class="m39-storybook-plaque"><b>姆明 · 姆明妈妈的条纹手提包</b></span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年果酱松饼食材多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '手提包稳妥 · 从容不迫';
      }

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        const img = document.createElement('img');
        img.src = homeArt(tile.dataset.service);
        img.alt = '';
        img.draggable = false;
        const first = tile.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(img);
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG when it opens the real manual panel.
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width','64');
      image.setAttribute('height','64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      svg.replaceChildren(image);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    for (const [entry, art] of Object.entries(profile)) {
      const mark = dom.querySelector('#' + entry + ' > .profile-icon');
      if (mark) { mark.classList.add('m39-prop'); mark.replaceChildren(ink(art)); }
    }

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card m39-catalog';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="m39-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(ink('mother'));
    return card;
  }

  function postedNotice(text) {
    const receipt = document.createDocumentFragment();
    const stamp = ink('receipt');
    stamp.className = 'm39-saved';
    receipt.append(stamp, document.createTextNode(text));
    return receipt;
  }

  LedgerThemes.register({...layout, id, root, extended:true, title:'姆明妈妈的条纹手提包', shell, catalogCard, postedNotice,
    styles:[...layout.styles.filter(p => !p.endsWith('/theme-tokens.css')), 'foundation/paper.css','foundation/handbag.css','foundation/home-handbag.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(scene => [scene,root+'previews/'+scene+'.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    }
  });
}
