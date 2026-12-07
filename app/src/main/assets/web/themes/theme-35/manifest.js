'use strict';

{
  const id = 'theme-35', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-court/' + name;
  const nav = {home: 'nav-home.webp', ledger: 'nav-ledger.webp', plans: 'nav-plans.webp', settings: 'nav-settings.webp'};
  const profile = {'profile-assets-entry':'budget','profile-recognition-entry':'reimburse','profile-invite-entry':'gift',
    'profile-memory-lane':'books',backup:'casefile','profile-theme':'badge','profile-app-lock':'credit',
    'profile-privacy':'budget','profile-feedback':'subscriptions','profile-about':'courthouse'};
  const scenes = {home:'法庭入口与本月钱袋', ledger:'账单卷宗', picker:'选择账单月份',
    manual:'分类证物与记账键盘', plans:'心愿和缴费日程', settings:'我的账本与装扮'};

  function art(name, fromHome) {
    const img = document.createElement('img');
    img.src = fromHome ? homeArt(name + '.webp') : object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const tree = frame.content;
    const home = tree.querySelector('#home');

    const scenic = document.createElement('div');
    scenic.className = 'court-scenic-header';
    scenic.setAttribute('aria-hidden', 'true');
    home.prepend(scenic);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「这笔消费有无矛盾？」';

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '无罪 · 预算清白';

    for (const item of home.querySelectorAll('.hub-service[data-service]')) {
      // Replace the drawing, not the reimbursement count or the business button.
      item.querySelector('.hub-icon').firstElementChild.replaceWith(art(item.dataset.service, true));
    }

    for (const item of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = item.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = item.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[item.dataset.tab]));
      svg.replaceChildren(image); // The SVG stays the origin for the existing motion controller.
      if (isManual) {
        item.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (item.dataset.tab === 'ledger') {
        item.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const slot = tree.querySelector('#' + key + ' > .profile-icon');
      if (slot) { slot.classList.add('court-prop'); slot.replaceChildren(art(name, false)); }
    }
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card court35-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(art('defense', false));
    return card;
  }

  LedgerThemes.register({...layout, id, root, extended:true, title:'成步堂消费审判庭', shell, catalogCard,
    styles:[...layout.styles.filter(name => !name.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/court.css', 'foundation/home-court.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(name => [name, root + 'previews/' + name + '.webp'])),
    previewScene(name) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[name];
    },
    postedNotice(text) {
      const message = document.createDocumentFragment();
      const icon = art('casefile', false);
      icon.className = 'court-filed';
      message.append(icon, document.createTextNode(text));
      return message;
    }
  });
}
