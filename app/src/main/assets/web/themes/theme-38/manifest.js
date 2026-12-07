'use strict';

{
  const id = 'theme-38';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/props/' + name + '.webp';
  const homeArt = name => root + 'assets/home-pasture/' + name + '.webp';
  const scenes = {
    home: '羊村账本与钱袋中枢', ledger: '收支账单', manual: '分类与羊毛毡键盘',
    plans: '心愿与缴费计划', settings: '我的账本与装扮', picker: '选择账单月份',
  };

  function prop(name, source = art) {
    const image = document.createElement('img');
    image.src = source(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const home = tree.querySelector('#home');
    if (home) {
      const meadow = document.createElement('div');
      meadow.className = 'pasture-meadow';
      meadow.setAttribute('aria-hidden', 'true');
      home.prepend(meadow);
      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年青草蛋糕多少」';
    }
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      button.querySelector('.hub-icon').firstElementChild.replaceWith(prop(button.dataset.service, homeArt));
    }
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG itself: it is also FluidMotion's origin for the add sheet.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const manual = button.id === 'manual-add';
      svg.setAttribute('viewBox', manual ? '0 0 175 111' : '0 0 84 72');
      image.setAttribute('width', '100%');
      image.setAttribute('height', '100%');
      image.setAttribute('href', homeArt('nav-' + (manual ? 'manual' : button.dataset.tab)));
      svg.replaceChildren(image);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
        button.setAttribute('aria-label', '记一笔');
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }
    const profile = {
      'profile-assets-entry':'budget', 'profile-recognition-entry':'reimburse', 'profile-invite-entry':'gift',
      'profile-memory-lane':'journal', backup:'books', 'profile-theme':'lamb', 'profile-app-lock':'credit',
      'profile-privacy':'cottage', 'profile-feedback':'gear', 'profile-about':'planner',
    };
    for (const [entry, name] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + entry + ' > .profile-icon');
      if (icon) { icon.classList.add('pasture-patch'); icon.replaceChildren(prop(name)); }
    }
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card pasture-catalog';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="pasture-card-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(prop('payday'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '青青草原与平底锅私房钱', shell, catalogCard,
    styles: [...layout.styles, 'foundation/controls.css', 'foundation/pasture.css', 'foundation/home-pasture.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[scene];
    },
    postedNotice(message, bill) {
      // A real posted salary, not a reimbursement, refund, expense or failed save.
      if (bill.direction !== 'INCOME' || bill.category !== '工资' || bill.refund || bill.reimburseOffsetBatchUid) return message;
      const notice = document.createDocumentFragment();
      const label = document.createElement('span');
      label.className = 'pasture-payday-copy';
      const result = document.createElement('strong');
      result.textContent = message;
      const quote = document.createElement('small');
      quote.textContent = '我一定会省回来的！';
      label.append(result, quote);
      notice.append(prop('payday'), label);
      return notice;
    },
  });
}
