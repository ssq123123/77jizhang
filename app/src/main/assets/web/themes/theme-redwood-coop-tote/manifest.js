'use strict';

{
  const id = 'theme-redwood-coop-tote';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-coop/' + name;
  const RAIL_ECO_LABEL = '自带帆布袋 · 环保又省钱';
  const navIcons = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const scenes = {
    home: '红杉木檐下的街区采购台', ledger: '采购小票明细', manual: '帆布收银台与数字键盘',
    plans: '心愿储罐与缴费台历', settings: '我的社区合作社', picker: '采购簿月份索引'
  };

  function painting(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function coopHomeArt(file) {
    const img = document.createElement('img');
    img.src = homeArt(file);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const labelSpan = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('span:last-child');
    if (labelSpan && labelSpan.textContent !== RAIL_ECO_LABEL) {
      labelSpan.textContent = RAIL_ECO_LABEL;
    }
  }

  const observedRails = new WeakSet();
  function attachQuickRailObserver() {
    if (window.LedgerThemes?.current?.() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    syncQuickRail(rail);
    if (observedRails.has(rail)) return;
    observedRails.add(rail);
    const observer = new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncQuickRail(rail);
    });
    observer.observe(rail, { childList: true, subtree: true });
  }

  if (typeof document !== 'undefined') {
    const themeObserver = new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() === id) attachQuickRailObserver();
    });
    if (document.documentElement) {
      themeObserver.observe(document.documentElement, { attributes: true, attributeFilter: ['data-ledger-theme'] });
    }
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', attachQuickRailObserver, { once: true });
    } else {
      queueMicrotask(attachQuickRailObserver);
    }
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'coop-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「本周社区买菜拼单多少」';

      syncQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '按需采买 · 零浪费';

      for (const button of home.querySelectorAll('button.hub-service')) {
        // The reimbursement counter is the image's sibling, not part of its artwork.
        button.querySelector('.hub-icon').firstElementChild.replaceWith(coopHomeArt(button.dataset.service + '.webp'));
      }
    }

    // Keep the measured SVG inside each nav button so FluidMotion preserves the manual sheet origin.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      const box = isManual ? '120' : '64';
      svg.setAttribute('viewBox', '0 0 ' + box + ' ' + box);
      image.setAttribute('width', box);
      image.setAttribute('height', box);
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navIcons[button.dataset.tab]));
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    const profile = {'#profile-assets-entry':'budget', '#profile-recognition-entry':'scanner',
      '#profile-invite-entry':'gift', '#profile-memory-lane':'camera', '#backup':'archive',
      '#profile-theme':'tote', '.profile-haptics-row':'sound', '#profile-app-lock':'privacy-lock',
      '#profile-privacy':'privacy-lock', '#profile-feedback':'receipt', '#profile-about':'market'};
    for (const [selector, piece] of Object.entries(profile)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      const art = painting(piece);
      art.className = 'profile-icon coop-profile-icon';
      well.replaceWith(art);
    }
    for (const [preset, icon] of Object.entries({rent:'rent', utilities:'water-bill', phone:'phone', internet:'internet', subscription:'subscription'})) {
      const well = dom.querySelector(`#plans .plan-presets button[onclick*="'${preset}'"] > span`);
      const img = document.createElement('img');
      img.alt = '';
      img.src = assets + 'category-icons/' + icon + '.png';
      well.replaceChildren(img);
    }

    queueMicrotask(attachQuickRailObserver);
    setTimeout(attachQuickRailObserver, 0);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card coop-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const art = painting('tote');
    art.loading = 'lazy';
    card.append(art);
    return card;
  }

  LedgerThemes.register({...layout, id, root, shell, catalogCard, extended: true, title: '红杉街区与帆布拼单袋',
    styles: [...layout.styles, 'structure.css', 'materials.css', 'counter.css', 'receipts.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment(), seal = painting('stamp');
      seal.className = 'coop-postmark';
      notice.append(seal, document.createTextNode(text));
      return notice;
    }
  });
}
