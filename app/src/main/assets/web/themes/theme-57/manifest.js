'use strict';

{
  const id = 'theme-57', root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const art = piece => root + 'assets/objects/' + piece + '.webp';
  const homeArt = piece => root + 'assets/home-hd/' + piece + '.webp';
  const navLabels = {home:'首页', ledger:'明细', manual:'记一笔', plans:'计划', settings:'我的'};
  const profile = {
    'profile-assets-entry':'budget', 'profile-recognition-entry':'reimburse', 'profile-invite-entry':'gift',
    'profile-memory-lane':'camera', backup:'books', 'profile-theme':'bistro', 'profile-app-lock':'shield',
    'profile-privacy':'shield', 'profile-feedback':'bell', 'profile-about':'remy'
  };
  const scenes = {home:'塞纳河星厨与月度钱袋', ledger:'账单', manual:'记一笔与键盘', plans:'计划', settings:'我的', picker:'账单月份选择'};

  function piece(name) {
    const img = document.createElement('img');
    img.src = art(name); img.alt = ''; img.draggable = false;
    return img;
  }

  function homePiece(name) {
    const img = document.createElement('img');
    img.src = homeArt(name); img.alt = ''; img.draggable = false;
    return img;
  }

  function syncQuickRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '三星主厨精选账') {
      span.textContent = '三星主厨精选账';
    }
    if (third.hasAttribute('data-rail-query') && third.dataset.railQuery !== '今年法餐烘焙花了多少') {
      third.dataset.railQuery = '今年法餐烘焙花了多少';
    }
  }

  function mountSeineQuickRailObserver() {
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.snRailMounted === '1') return;
    rail.dataset.snRailMounted = '1';
    const sync = () => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current && LedgerThemes.current() !== id) return;
      syncQuickRailChip(rail);
    };
    sync();
    new MutationObserver(sync).observe(rail, {childList: true});
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;

    const home = dom.querySelector('#home');
    if (home && !home.querySelector('.sn-eiffel-banner')) {
      home.insertAdjacentHTML('afterbegin', '<div class="sn-eiffel-banner" aria-hidden="true"></div>');
    }

    const omniCopy = dom.querySelector('#hub-search .hub-omni-copy');
    if (omniCopy) {
      omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年法餐烘焙花多少」';
    }

    syncQuickRailChip(dom.querySelector('#hub-quick-rail'));

    const budgetHost = dom.querySelector('#hub-month-budget');
    if (budgetHost) {
      budgetHost.dataset.steadyLabel = '火候精准 · 三星极稳';
    }

    for (const button of dom.querySelectorAll('#home .hub-service')) {
      // Preserve #hub-reimburse-count.hub-badge by replacing only firstElementChild.
      const isPrimary = Boolean(button.closest('.hub-primary'));
      const prefix = isPrimary ? 'pri-' : 'sec-';
      button.querySelector('.hub-icon').firstElementChild.replaceWith(homePiece(prefix + button.dataset.service));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion uses this same SVG as the origin of the manual-entry transition.
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt('nav-' + key));
      image.setAttribute('width', '256');
      image.setAttribute('height', '256');
      svg.setAttribute('viewBox', '0 0 256 256');
      svg.replaceChildren(image);

      let label = button.querySelector('.nav-face > span');
      if (!label) {
        label = document.createElement('span');
        svg.after(label);
      }
      label.textContent = navLabels[key];
      if (key === 'ledger') {
        button.setAttribute('aria-label', '明细');
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('seine-piece'); icon.replaceChildren(piece(name)); }
    }

    queueMicrotask(mountSeineQuickRailObserver);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card seine-menu-card'; card.tabIndex = 0; card.setAttribute('role','button');
    card.innerHTML = '<div class="seine-catalog-title"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(piece('chef'));
    return card;
  }

  function postedNotice(text) {
    const mark = piece('reimburse'), fragment = document.createDocumentFragment();
    mark.className = 'seine-receipt'; fragment.append(mark, document.createTextNode(text)); return fragment;
  }

  LedgerThemes.register({...base, id, root, title:'巴黎塞纳河三星菜单', extended:true, shell, catalogCard, postedNotice,
    styles:[...base.styles, 'foundation/layout.css', 'foundation/seine-menu.css', 'foundation/seine-home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) { const label = document.getElementById('t2-scene-desc'); if (label) label.textContent = scenes[scene]; }
  });
}
