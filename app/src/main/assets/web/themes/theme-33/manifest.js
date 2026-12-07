'use strict';

{
  const id = 'theme-33';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = name => root + 'assets/objects/' + name + '.webp';
  const market = name => root + 'assets/home-market/' + name + '.webp';
  const scenes = {
    home: '山坡集市与收银台', ledger: '收支小票', picker: '选择账单月份',
    manual: '纸票分类与收银键盘', plans: '储蓄罐与火车日历', settings: '工牌与装扮'
  };
  function picture(name, source = prop) {
    const img = document.createElement('img');
    img.src = source(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const street = document.createElement('div');
    street.className = 'v33-horizon';
    street.setAttribute('aria-hidden', 'true');
    tree.querySelector('#home').prepend(street);
    const omniCopy = tree.querySelector('#home .hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年兼职与咖啡多少」';
    for (const button of tree.querySelectorAll('#home .hub-service[data-service]')) {
      // Leave the live reimbursement badge and the actual service button in place.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(picture(button.dataset.service, market));
    }
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the existing SVG node: FluidMotion uses it as the origin of the editor.
      const svg = button.querySelector('.nav-face > svg');
      const img = document.createElementNS(svg.namespaceURI, 'image');
      const manual = button.id === 'manual-add';
      svg.setAttribute('viewBox', manual ? '0 0 224 144' : '0 0 72 68');
      img.setAttribute('width', '100%');
      img.setAttribute('height', '100%');
      img.setAttribute('href', market('nav-' + (manual ? 'manual' : button.dataset.tab)));
      svg.replaceChildren(img);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
        button.setAttribute('aria-label', '记一笔');
      } else if (button.dataset.tab === 'ledger') {
        svg.nextElementSibling.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }
    for (const [key, name] of Object.entries({
      'profile-assets-entry':'budget', 'profile-recognition-entry':'scanner', 'profile-invite-entry':'gift',
      'profile-memory-lane':'journal', backup:'books', 'profile-theme':'shop', 'profile-app-lock':'pass',
      'profile-privacy':'pass', 'profile-feedback':'microphone', 'profile-about':'shop'
    })) {
      const slot = tree.querySelector('#' + key + ' > .profile-icon');
      slot.classList.add('v33-illustrated');
      slot.replaceChildren(picture(name));
    }
    return template.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card v33-catalog-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="v33-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(picture('key'));
    return card;
  }
  LedgerThemes.register({
    ...layout, id, root, extended:true, title:'打工皇帝兔小姐的收银台', shell, catalogCard,
    styles: [...layout.styles.filter(p => !p.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/village.css', 'foundation/home-market.css'],
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      const receipt = picture('scanner');
      receipt.className = 'v33-posted-mark';
      notice.append(receipt, document.createTextNode(text));
      return notice;
    },
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) { const caption = document.getElementById('t2-scene-desc'); if (caption) caption.textContent = scenes[key]; }
  });
}
