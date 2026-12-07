'use strict';

{
  const id = 'theme-20';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const piece = name => root + 'assets/objects/' + name + '.webp';
  const board = name => root + 'assets/property-board/' + name + '.svg';
  const portrait = name => root + 'assets/property-board/' + name + '.webp';
  const scenes = {
    home: '孙小美与阿土伯的环游棋盘', ledger: '地图地契与收支明细', picker: '选择账单月份',
    manual: '分类棋子与立体数字键盘', plans: '心愿小岛与缴费日程', settings: '我的账本与装扮',
  };

  // The milestone module is loaded in <head>, before the native refresh event bus.
  document.addEventListener('DOMContentLoaded', () => {
    if (LedgerThemes.current() !== id) return;
    let evaluatedRevision = dataRevision;
    LedgerLifecycle.on('refresh', () => {
      if (evaluatedRevision === dataRevision) return;
      evaluatedRevision = dataRevision;
      ThemeTwoMilestones.evaluateQuietly();
    });
  }, {once: true});

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    tree.querySelector('#home').insertAdjacentHTML('afterbegin', '<div class="property-skyline" aria-hidden="true"></div>');
    tree.querySelector('#hub-search .hub-omni-copy').textContent = '搜账单 · 查功能 · 问「今年旅行机票多少」';
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      const img = document.createElement('img');
      img.src = button.dataset.service === 'reimburse' ? portrait('atubo-tickets') : board(button.dataset.service);
      img.alt = '';
      img.draggable = false;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }

    tree.querySelector('#profile-assets-entry .profile-icon img').src = piece('hotel');
    const destinations = {home: 'bank', ledger: 'ledger', plans: 'plans', settings: 'hat'};
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // The manual-sheet origin is measured on this SVG. Swap its art, not its hit target.
      const svg = button.querySelector('.nav-face > svg');
      const icon = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      icon.setAttribute('width', '64');
      icon.setAttribute('height', '64');
      icon.setAttribute('href', board(button.id === 'manual-add' ? 'die' : destinations[button.dataset.tab]));
      svg.replaceChildren(icon);
      if (button.id === 'manual-add') svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      if (button.dataset.tab === 'ledger') {
        button.querySelector('.nav-face > span').textContent = '明细';
        button.setAttribute('aria-label', '账单明细');
      }
    }
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="world_property_bank" aria-pressed="false"><i class="t2-w-skin-dot world-bank-dot" aria-hidden="true"></i><span>环游地产银行</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card world-bank-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="world-bank-card-title"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><small>查看预览 ›</small></div><img src="' + portrait('xiaomei-estate') + '" alt="" loading="lazy">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '大富翁 · 环游地产银行', extended: true, shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/world-bank.css', 'foundation/property-board.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(name => [name, root + 'previews/' + name + '.webp'])),
    previewScene(name) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[name];
    },
  });
}
