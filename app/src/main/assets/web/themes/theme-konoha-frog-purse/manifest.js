'use strict';

{
  const id = 'theme-konoha-frog-purse';
  const root = 'themes/' + id + '/';
  const art = name => root + 'assets/' + name + '.webp';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '木叶晴空、月度蛤蟆钱袋与待办', ledger: '任务卷轴上的收支明细',
    manual: '记账卷轴与朱印金额键盘', plans: '一乐拉面心愿券与缴费日程',
    settings: '忍者名册与主题装扮', picker: '任务簿月份索引'
  };
  const chapters = {
    books: 'ledger ledger-books import backup-center bill-search',
    reimburse: 'reimbursements active-hub pending-hub screenshot-review',
    aa: 'shared-aa', iou: 'social-ledger', installment: 'installments',
    budget: 'budget-center assets account-add asset-checkup asset-review-editor',
    wishes: 'plans goal-editor goal-detail wish-archive wish-savings milestones',
    subscriptions: 'payment-plans payment-editor', calendar: 'cashflow-calendar',
    gear: 'gear-studio', credit: 'credit-cycles', cooling: 'cooling-pool',
    stats: 'stats trend expense-category annual-bill monthly-review',
    scroll: 'manual smart-entry global-search',
    village: 'settings account-profile themes theme-preview about-app about-updates about-licenses-page memory-gallery invite-hub',
    seal: 'help-feedback support-ticket-detail recognition-settings data-privacy privacy-lock vip-benefits vip-plans'
  };
  const profile = {
    'profile-recognition-entry': 'objects/lens', 'profile-assets-entry': 'objects/purse-full',
    'profile-invite-entry': 'entries/gift', 'profile-memory-lane': 'objects/camera',
    backup: 'entries/books', 'profile-theme': 'entries/aa', 'profile-app-lock': 'objects/privacy-lock',
    'profile-privacy': 'objects/privacy-lock', 'profile-feedback': 'objects/messenger', 'profile-about': 'objects/stand'
  };

  function picture(name) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = art(name);
    return img;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.getElementById('home');
    const skyline = picture('home/village-window-480');
    skyline.className = 'kfp-skyline';
    skyline.srcset = `${art('home/village-window-480')} 480w, ${art('home/village-window-1080')} 1080w`;
    skyline.sizes = '100vw';
    skyline.fetchPriority = 'high';
    home.before(skyline);
    home.querySelector('.hub-omni-copy').textContent = '搜账单 · 查功能 · 问「今年拉面花多少」';
    for (const [chapter, ids] of Object.entries(chapters)) {
      for (const page of ids.split(' ')) dom.getElementById(page).dataset.kfpChapter = chapter;
    }
    for (const entry of home.querySelectorAll('.hub-service')) {
      // Replace only the drawing. The real reimbursement count remains its sibling.
      const service = entry.dataset.service;
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(picture('home/' + (service === 'wishes' ? 'wish-voucher' : service)));
    }
    for (const item of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The sheet measures the original SVG when transitioning to and from the amount keyboard.
      const svg = item.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isAdd = item.id === 'manual-add';
      svg.setAttribute('viewBox', isAdd ? '0 0 263 301' : '0 0 287 235');
      image.setAttribute('href', art('home/nav-' + (isAdd ? 'add' : item.dataset.tab)));
      image.setAttribute('width', '100%');
      image.setAttribute('height', '100%');
      image.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      svg.replaceChildren(image);
      if (isAdd) {
        svg.insertAdjacentHTML('beforeend', '<circle class="kfp-add-seal" cx="132" cy="232" r="28"/><path class="kfp-add-plus" d="M118 232h28m-14-14v28"/>');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
        item.setAttribute('aria-label', '记一笔');
      } else if (item.dataset.tab === 'ledger') {
        item.setAttribute('aria-label', '明细');
        item.querySelector('.nav-face > span').textContent = '明细';
      }
    }
    for (const [key, name] of Object.entries(profile)) {
      const slot = dom.querySelector('#' + key + ' > .profile-icon');
      if (slot) slot.replaceChildren(picture(name));
    }
    const presetStamps = {rent: 'rent', utilities: 'water-bill', phone: 'phone', internet: 'internet', subscription: 'subscription'};
    for (const [preset, glyph] of Object.entries(presetStamps)) {
      const face = dom.querySelector('#plans .plan-presets [onclick*="\'' + preset + '\'"] [aria-hidden="true"]');
      const stamp = document.createElement('img');
      stamp.alt = '';
      stamp.className = 'kfp-preset-stamp';
      stamp.src = root + 'assets/category-icons/' + glyph + '.png';
      face.replaceChildren(stamp);
    }
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'theme-card kfp-theme-card';
    card.innerHTML = '<span class="kfp-card-copy"><strong data-theme-title></strong><span class="kfp-card-state"><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></span>';
    const frog = picture('objects/purse-full');
    frog.loading = 'lazy';
    card.append(frog);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '鸣人的胖蛤蟆零钱包与一乐拉面', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'structure.css', 'shinobi.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      const seal = picture('objects/leaf-seal');
      seal.className = 'kfp-posted-stamp';
      notice.append(seal, document.createTextNode(text));
      return notice;
    }
  });
}
