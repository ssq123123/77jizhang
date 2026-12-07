'use strict';

{
  const id = 'theme-daruma-coin-cart';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-hd/' + name;
  const navArt = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const scenes = {
    home: '樱庭器物与达摩钱袋', ledger: '朱印和纸明细', manual: '描金键盘与分类挂签',
    plans: '心愿锦囊与缴费绘马', settings: '庭院手帐与本机装扮', picker: '靛蓝月份签',
  };
  const profile = {
    '#profile-assets-entry': 'budget', '#profile-recognition-entry': 'scan', '#profile-invite-entry': 'gift',
    '#profile-memory-lane': 'camera', '#backup': 'gear', '#profile-theme': 'installment',
    '.profile-haptics-row': 'widget-voice', '#profile-app-lock': 'privacy-lock', '#profile-privacy': 'privacy-lock',
    '#profile-feedback': 'feedback', '#profile-about': 'daruma-pot',
  };

  function ornament(name) {
    const image = document.createElement('img');
    image.src = art(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homeOrnament(name) {
    const image = document.createElement('img');
    image.src = homeArt(name + '.webp');
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const label = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('span span');
    if (label && label.textContent !== '急急如律令·破财退散！') {
      label.textContent = '急急如律令·破财退散！';
    }
    if (third.dataset.service !== 'cooling') {
      delete third.dataset.railQuery;
      third.dataset.service = 'cooling';
    }
  }

  function syncThemePaperUrls() {
    if (typeof document === 'undefined' || !document.documentElement) return;
    const html = document.documentElement;
    if (html.dataset.ledgerTheme === id) {
      const washiHref = new URL(root + 'assets/washi.svg', document.baseURI).href;
      html.style.setProperty('--dcc-paper', `#fff8ed url("${washiHref}") repeat`);
      html.style.setProperty('--dcc-card', `linear-gradient(116deg,#fffdf8dd,#fff5e5ad),url("${washiHref}") repeat`);
    } else if (html.style.getPropertyValue('--dcc-paper')) {
      html.style.removeProperty('--dcc-paper');
      html.style.removeProperty('--dcc-card');
    }
  }

  if (typeof MutationObserver !== 'undefined' && typeof document !== 'undefined') {
    let attachedRail = null;
    const railObserver = new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncQuickRail(document.getElementById('hub-quick-rail'));
    });
    const attachIfNeeded = () => {
      syncThemePaperUrls();
      if (window.LedgerThemes?.current?.() !== id) return;
      const rail = document.getElementById('hub-quick-rail');
      if (rail && rail !== attachedRail) {
        attachedRail = rail;
        syncQuickRail(rail);
        railObserver.observe(rail, { childList: true, subtree: true });
      }
    };
    const rootObserver = new MutationObserver(attachIfNeeded);
    if (document.documentElement) {
      syncThemePaperUrls();
      rootObserver.observe(document.documentElement, { childList: true, subtree: true, attributes: true, attributeFilter: ['data-ledger-theme'] });
    }
  }

  function shell(pages, assets) {
    syncThemePaperUrls();
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;
    const home = dom.getElementById('home');
    const sky = document.createElement('div');
    sky.className = 'dcc-scenery';
    sky.setAttribute('aria-hidden', 'true');
    const plate = document.createElement('img');
    plate.src = homeArt('header-scene.webp');
    plate.width = 1380;
    plate.height = 618;
    plate.fetchPriority = 'high';
    plate.alt = '';
    plate.draggable = false;
    sky.append(plate);
    home.prepend(sky);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「本月攒了多少勾玉金币」';

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '欧气满满 · 金库丰盈';

    syncQuickRail(home.querySelector('#hub-quick-rail'));

    // Replace the illustration only. Its following badge belongs to the live reimbursement controller.
    for (const tile of dom.querySelectorAll('#home .hub-service')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeOrnament(tile.dataset.service));
    }
    for (const [selector, piece] of Object.entries(profile)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      well.classList.add('dcc-profile-mark');
      well.replaceChildren(ornament(piece));
    }
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures the existing SVG. Preserve #manual-add[aria-label] .nav-face > svg.
      const face = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const iconImg = document.createElementNS(face.namespaceURI, 'image');
      iconImg.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navArt[button.dataset.tab]));
      iconImg.setAttribute('width', '64');
      iconImg.setAttribute('height', '64');
      face.setAttribute('viewBox', '0 0 64 64');
      face.replaceChildren(iconImg);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        face.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (face.nextElementSibling) face.nextElementSibling.textContent = '明细';
      }
    }
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card dcc-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="dcc-card-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(ornament('daruma-pot'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, extended: true, title: '招福红达摩与铁鼠金币车', shell, catalogCard,
    styles: [...base.styles, 'layout.css', 'washi.css', 'surfaces.css', 'courtyard.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment(), seal = ornament('check');
      seal.className = 'dcc-posted';
      fragment.append(seal, document.createTextNode(text));
      return fragment;
    },
  });
}
