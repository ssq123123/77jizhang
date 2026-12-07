'use strict';

{
  const id = 'theme-wumen-treasure-basin';
  const root = 'themes/' + id + '/';
  const shared = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeHd = name => root + 'assets/home-hd/' + name + '.webp';
  const scenes = {
    home:'吴门桥市与青瓷聚宝盆', ledger:'严大人核账', manual:'执笔入簿与朱印键盘',
    plans:'分账舟与心愿存簿', settings:'沈家账房', picker:'岁时历笺'
  };
  const profile = {
    'profile-recognition-entry':'yan', 'profile-invite-entry':'gift', 'profile-assets-entry':'budget',
    'profile-memory-lane':'almanac', backup:'books', 'profile-theme':'gear', 'profile-app-lock':'privacy-lock',
    'profile-privacy':'privacy-lock', 'profile-feedback':'widget-voice', 'profile-about':'pavilion'
  };

  function illustration(name, hd = false) {
    const image = document.createElement('img');
    image.src = hd ? homeHd(name) : object(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function applyThirdRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const label = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (label && label.textContent !== '聚宝盆日进斗金') {
      label.textContent = '聚宝盆日进斗金';
    }
    if (third.hasAttribute('data-rail-query') && third.dataset.railQuery !== '聚宝盆') {
      third.dataset.railQuery = '聚宝盆';
    }
  }

  function mountWumenQuickRail() {
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.wmtRailMounted === '1') return;
    rail.dataset.wmtRailMounted = '1';
    const sync = () => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current && LedgerThemes.current() !== id) return;
      applyThirdRailChip(rail);
    };
    sync();
    new MutationObserver(sync).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = shared.shell(pages, assets);
    const dom = frame.content;

    const home = dom.querySelector('#home');
    if (home) {
      const banner = document.createElement('div');
      banner.className = 'wmt-canal-banner';
      banner.setAttribute('aria-hidden', 'true');
      home.prepend(banner);
    }

    const search = dom.querySelector('#hub-search');
    if (search) {
      const copy = search.querySelector('.hub-omni-copy');
      if (copy) copy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今秋茶酒绸缎几多银」';
    }

    applyThirdRailChip(dom.querySelector('#hub-quick-rail'));

    const budgetHost = dom.querySelector('#hub-month-budget');
    if (budgetHost) {
      budgetHost.dataset.steadyLabel = '仓廪充实 · 水韵安澜';
    }

    for (const tile of dom.querySelectorAll('#home .hub-service')) {
      // Preserve #hub-reimburse-count.hub-badge by replacing only firstElementChild.
      const isPrimary = Boolean(tile.closest('.hub-primary'));
      const prefix = isPrimary ? 'pri-' : 'sec-';
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(illustration(prefix + tile.dataset.service, true));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG to open the manual-entry sheet.
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeHd('nav-' + key));
      image.setAttribute('width', '256');
      image.setAttribute('height', '256');
      svg.setAttribute('viewBox', '0 0 256 256');
      svg.replaceChildren(image);

      if (key === 'manual') {
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else if (key === 'ledger') {
        const label = button.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const slot = dom.getElementById(key).querySelector('.profile-icon');
      slot.classList.add('wmt-object');
      slot.replaceChildren(illustration(name));
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    haptics.classList.add('wmt-object');
    haptics.replaceChildren(illustration('installment'));
    dom.getElementById('t2-sticker-title').textContent = '分类画签';
    dom.getElementById('t2-rp-change').textContent = '换画签 ›';

    queueMicrotask(mountWumenQuickRail);
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card wmt-catalog';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="wmt-card-copy"><strong data-theme-title></strong><div><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(illustration('shen-basin'));
    return card;
  }

  LedgerThemes.register({...shared, id, root, title:'沈万三聚宝盆与吴门画卷', extended:true, shell, catalogCard,
    styles:[...shared.styles, 'geometry.css', 'ink.css', 'chapters.css', 'home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const note = document.createDocumentFragment();
      const stamp = illustration('reimburse');
      stamp.className = 'wmt-posted';
      note.append(stamp, document.createTextNode(text));
      return note;
    }
  });
}
