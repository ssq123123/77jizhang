'use strict';

{
  const id = 'theme-19';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const hotbar = name => root + 'assets/hotbar/' + name + '.webp';
  const scenes = {
    home: '村庄交易台与月度钱袋', ledger: '交易账簿与收支明细', picker: '翻阅账簿的月份',
    manual: '物品栏与红石压力板', plans: '缴费日历与钻石储蓄', settings: '村民档案与主题装扮',
  };

  function connectPressurePlates() {
    const dock = document.getElementById('manual-keypad-dock');
    let down, pointer;
    const release = () => {
      down?.removeAttribute('data-em-pressed');
      down = null;
      pointer = null;
    };
    dock.addEventListener('pointerdown', event => {
      const plate = event.target.closest('.manual-kp-grid button');
      if (!plate || !event.isPrimary) return;
      release(); down = plate; pointer = event.pointerId;
      down.setAttribute('data-em-pressed', '');
    }, true);
    for (const type of ['pointerup', 'pointercancel']) {
      window.addEventListener(type, event => { if (event.pointerId === pointer) release(); }, true);
    }
    window.addEventListener('blur', release);
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const landscape = document.createElement('div');
    landscape.className = 'em19-landscape';
    landscape.setAttribute('aria-hidden', 'true');
    tree.querySelector('#home').prepend(landscape);
    tree.querySelector('#home .hub-omni-copy').textContent = '搜账单 · 查功能 · 问「今年绿宝石花多少」';
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      const image = document.createElement('img');
      image.src = hotbar(button.dataset.service);
      image.alt = '';
      image.draggable = false;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(image);
    }
    for (const [index, button] of tree.querySelectorAll('#primary-navigation .nav-item').entries()) {
      const manual = button.id === 'manual-add';
      const face = button.querySelector('.nav-face');
      const number = document.createElement('i');
      number.className = 'em19-slot-number';
      number.setAttribute('aria-hidden', 'true');
      number.textContent = String(index + 1);
      button.prepend(number);
      if (manual) {
        face.appendChild(document.createElement('span')).textContent = '记一笔';
      } else if (button.dataset.tab === 'ledger') {
        face.querySelector('span').textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
      // The sheet transition measures this SVG as its starting surface.
      const svg = face.querySelector('svg');
      const icon = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      icon.setAttribute('width', '64'); icon.setAttribute('height', '64');
      icon.setAttribute('href', hotbar(manual ? 'add' : 'nav-' + button.dataset.tab));
      svg.replaceChildren(icon);
    }
    tree.querySelector('#manual .manual-hero-swap-chip').textContent = '换图标 ›';
    tree.querySelector('#manual .manual-hero-sub').firstChild.textContent = '本笔图标：';
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="emerald_exchange" aria-pressed="false"><i class="t2-w-skin-dot em19-dot" aria-hidden="true"></i><span>绿宝石交易所</span><em class="t2-w-skin-vip">VIP</em></button>');
    document.addEventListener('DOMContentLoaded', connectPressurePlates, { once: true });
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card em19-exchange';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="em19-plaque"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><small>查看预览 ›</small></div><img src="' + object('reimburse') + '" alt="" loading="lazy">';
    return card;
  }

  function previewScene(scene) {
    const desc = document.getElementById('t2-scene-desc');
    if (desc) desc.textContent = scenes[scene];
    if (scene !== 'home') return;
    const listen = document.getElementById('em19-listen') || document.createElement('button');
    listen.id = 'em19-listen';
    listen.type = 'button'; listen.className = 'em19-listen';
    listen.textContent = '试听村民'; listen.setAttribute('aria-label', '试听村民的嗯声');
    listen.onclick = () => {
      listen.textContent = window.LedgerNative.playEmeraldVillager() || '试听村民';
    };
    if (desc) desc.append(' ', listen);
    else document.getElementById('theme-preview-image').after(listen);
  }

  LedgerThemes.register({
    ...layout, id, root, title: '我的世界 · 村民绿宝石交易所', extended: true, shell, catalogCard, previewScene,
    styles: [...layout.styles.filter(s => !s.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/exchange.css', 'foundation/hotbar.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
  });
}
