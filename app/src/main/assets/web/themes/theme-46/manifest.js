'use strict';

{
  const id = 'theme-46';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-onsen/' + name + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const scenes = {
    home: '温泉街入口与钱袋中枢', ledger: '旅馆收支明细', manual: '薪酬凭条与记账键盘',
    plans: '心愿和缴费计划', settings: '我的账本与装扮', picker: '账单月份选择',
  };
  const desk = {
    'profile-recognition-entry': 'reimburse', 'profile-invite-entry': 'gift', 'profile-assets-entry': 'budget',
    'profile-memory-lane': 'camera', backup: 'journal', 'profile-theme': 'gate', 'profile-app-lock': 'iou',
    'profile-privacy': 'credit', 'profile-feedback': 'subscriptions', 'profile-about': 'kairo',
  };

  function illustration(name) {
    const img = document.createElement('img');
    img.src = art(name);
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
    if (span && span.textContent !== '人气契合度大爆发！') {
      span.textContent = '人气契合度大爆发！';
    }
    if (third.getAttribute('data-rail-query') !== '温泉') {
      third.setAttribute('data-rail-query', '温泉');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.k46Observed === '1') return;
    liveRail.dataset.k46Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const dom = document.createElement('template');
    dom.innerHTML = layout.shell(pages, assets);
    const home = dom.content.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'k46-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML =
        '<span class="k46-sakura-plaque"><b>温泉物语 · 温泉商店街社长决算书</b></span>' +
        '<span class="k46-roten-sign">露天风吕</span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「本季温泉街营业额多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '全国第一 · 黑字达成';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const img = document.createElement('img');
        img.src = homeArt(button.dataset.service);
        img.alt = '';
        img.draggable = false;
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(img);
      }
    }

    // FluidMotion measures this SVG when the original manual-entry button opens.
    for (const button of dom.content.querySelectorAll('#primary-navigation .nav-item')) {
      const frame = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!frame) continue;
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(frame.namespaceURI, 'image');
      frame.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      frame.replaceChildren(image);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          frame.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(desk)) {
      const icon = dom.content.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('onsen-prop'); icon.replaceChildren(illustration(name)); }
    }
    for (const [key, name] of Object.entries({'manual-import':'camera', 'pf-manual-voice-btn':'microphone', 'manual-smart-trigger':'journal'})) {
      dom.content.querySelector('#' + key + ' .manual-ai-orb').replaceChildren(illustration(name));
    }

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return dom.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card kairo-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="kairo-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(illustration('kairo'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, shell, catalogCard, title: '温泉商店街社长决算书',
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/onsen.css', 'foundation/home-onsen.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const note = document.getElementById('t2-scene-desc');
      if (note) note.textContent = scenes[scene];
    },
  });
}
