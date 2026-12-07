'use strict';

{
  const id = 'theme-10';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/mahjong-home/' + name + '.webp';
  const scenes = {
    home: '青背牌墙与月度钱袋', ledger: '账本与收支明细', picker: '账单月份选择',
    manual: '分类牌与记账键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };
  const navSpecs = {
    home: [216, 269],
    ledger: [216, 270],
    manual: [214, 270],
    plans: [216, 270],
    settings: [182, 292],
  };

  function mountMahjongDicePin() {
    const host = document.getElementById('hub-month-budget');
    if (!host || host.dataset.mjDiceMounted === '1') return;
    host.dataset.mjDiceMounted = '1';
    function decorate() {
      const tag = host.querySelector('.hub-pin-tag');
      if (!tag || tag.querySelector('.mj-pin-die')) return;
      const raw = tag.textContent.trim();
      const parts = raw.split(/\s+/);
      if (parts.length >= 2) {
        tag.innerHTML = '<span>' + parts[0] + '</span><i class="mj-pin-die" aria-hidden="true"></i><span>' + parts.slice(1).join(' ') + '</span>';
      }
    }
    decorate();
    new MutationObserver(decorate).observe(host, { childList: true });
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const nodes = tpl.content;

    const search = nodes.querySelector('#hub-search');
    if (search) {
      const copy = search.querySelector('.hub-omni-copy');
      if (copy) copy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年茶水棋牌多少」';
    }

    for (const button of nodes.querySelectorAll('#home .hub-service')) {
      // Preserve #hub-reimburse-count.hub-badge by replacing only firstElementChild.
      const isPrimary = Boolean(button.closest('.hub-primary'));
      const img = document.createElement('img');
      img.alt = '';
      img.draggable = false;
      img.src = homeArt((isPrimary ? 'tile-' : 'svc-') + button.dataset.service);
      button.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }

    const budgetHost = nodes.querySelector('#hub-month-budget');
    if (budgetHost) {
      budgetHost.dataset.steadyLabel = '手气与节奏极稳';
    }

    // The record-sheet motion measures this SVG, not the enclosing button.
    for (const button of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const [w, h] = navSpecs[key] || [64, 80];
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      image.setAttribute('href', homeArt('nav-' + key));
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

    nodes.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="mahjong" aria-pressed="false"><i class="t2-w-skin-dot mj-dot" aria-hidden="true"></i><span>欢乐麻将</span><em class="t2-w-skin-vip">VIP</em></button>');

    queueMicrotask(mountMahjongDicePin);
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card mj-catalog';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="mj-catalog-copy"><strong data-theme-title></strong><span class="mj-tags"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><span>查看预览 ›</span></div><img alt="" loading="lazy" src="' + art('rack') + '">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '欢乐麻将', shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/mahjong.css', 'foundation/mahjong-home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
  });
}
