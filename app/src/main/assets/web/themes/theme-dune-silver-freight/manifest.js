'use strict';

{
  const id = 'theme-dune-silver-freight';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = part => root + 'assets/' + part + '.webp';
  const scenes = {
    home: '暖沙货港与钱袋刻度', ledger: '银钢货运清单', manual: '分类铭牌与机械键盘',
    plans: '储蓄舱与缴费计划', settings: '货港档案与装扮', picker: '账单月份索引'
  };
  const fittings = {
    '#profile-assets-entry': 'objects/ingots', '#profile-recognition-entry': 'objects/scanner',
    '#profile-invite-entry': 'entries/gift', '#profile-memory-lane': 'objects/camera',
    '#backup': 'objects/safe', '#profile-theme': 'objects/bearing',
    '.profile-haptics-row': 'objects/radio', '#profile-app-lock': 'objects/privacy-lock',
    '#profile-privacy': 'objects/privacy-lock', '#profile-feedback': 'objects/manifest',
    '#profile-about': 'objects/pod'
  };
  const stations = {
    dispatch: 'ledger ledger-books bill-search expense-category monthly-review annual-bill import screenshot-review',
    optics: 'stats trend assets asset-checkup asset-review-editor account-add global-search smart-entry recognition-settings',
    strongroom: 'plans goal-editor goal-detail wish-archive wish-savings budget-center social-ledger reimbursements shared-aa',
    schedule: 'payment-editor payment-plans cashflow-calendar cooling-pool credit-cycles installments active-hub pending-hub',
    workshop: 'manual gear-studio milestones memory-gallery invite-hub',
    registry: 'settings account-profile themes theme-preview vip-benefits vip-plans privacy-lock data-privacy backup-center about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };

  function piece(part) {
    const img = document.createElement('img');
    img.src = art(part);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    for (const tile of dom.querySelectorAll('#home .hub-service')) {
      // The reimbursement badge is a live sibling of the object.
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(piece('entries/' + tile.dataset.service));
    }
    for (const [section, ids] of Object.entries(stations)) {
      for (const screen of dom.querySelectorAll(ids.split(' ').map(key => '#' + key).join(','))) {
        screen.dataset.freightStation = section;
      }
    }
    for (const [selector, part] of Object.entries(fittings)) {
      const icon = dom.querySelector(selector + ' > .profile-icon');
      icon.classList.add('freight-fitting');
      icon.replaceChildren(piece(part));
    }
    // Keep the measured SVG and original beginManual button for FluidMotion and keyboard focus.
    const svg = dom.querySelector('#manual-add .nav-face > svg');
    const face = document.createElementNS(svg.namespaceURI, 'image');
    svg.setAttribute('viewBox', '0 0 118 119');
    face.setAttribute('href', art('objects/widget-add'));
    face.setAttribute('width', '118');
    face.setAttribute('height', '119');
    svg.replaceChildren(face);
    dom.querySelector('#t2-sticker-title').textContent = '分类铭牌';
    dom.querySelector('#t2-rp-change').textContent = '换铭牌 ›';
    return template.innerHTML;
  }

  function catalogCard() {
    const el = document.createElement('article');
    el.className = 'theme-card dune-silver-catalog';
    el.setAttribute('role', 'button');
    el.tabIndex = 0;
    el.innerHTML = '<div class="dune-silver-label"><strong data-theme-title></strong><div><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></div></div>';
    return el;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '暖沙银钢货舱', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'materials.css', 'dock.css', 'stations.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const stamp = piece('objects/receipt');
      stamp.className = 'freight-posted';
      const notice = document.createDocumentFragment();
      notice.append(stamp, document.createTextNode(text));
      return notice;
    }
  });
}

