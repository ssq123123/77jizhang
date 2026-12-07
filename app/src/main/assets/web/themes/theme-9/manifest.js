'use strict';

{
  const id = 'theme-9';
  const root = 'themes/theme-9/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = name => root + 'assets/home-beika/' + name;
  const scenes = {
    home: '百叶窗钥匙孔与月度案卷', ledger: '卷宗与收支明细', picker: '账单月份选择',
    manual: '分类票签与记账键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const page = template.content;
    const home = page.querySelector('#home');

    const keyholeHeader = document.createElement('div');
    keyholeHeader.className = 'beika-keyhole-header';
    keyholeHeader.setAttribute('aria-hidden', 'true');
    home.prepend(keyholeHeader);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「消费真相只有一个！」';

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '账目毫无破绽';

    for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
      const img = document.createElement('img');
      img.alt = '';
      img.draggable = false;
      img.src = homeArt(tile.dataset.service + '.webp');
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }

    // Keep the SVG as the origin measured by the native-feeling record sheet animation.
    for (const btn of page.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = btn.querySelector('.nav-face > svg');
      const img = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = btn.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      img.setAttribute('width', '64');
      img.setAttribute('height', '64');
      img.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[btn.dataset.tab]));
      svg.replaceChildren(img);
      if (isManual) {
        btn.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (btn.dataset.tab === 'ledger') {
        btn.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    page.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="beika_office" aria-pressed="false"><i class="t2-w-skin-dot beika-skin-dot" aria-hidden="true"></i><span>米花事务所</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card beika-catalog';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="beika-copy"><strong data-theme-title></strong><span class="beika-tags"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><span class="beika-link">查看预览 ›</span></div><img class="beika-cover" alt="" loading="lazy" src="'+art('consultant')+'">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title:'米花侦探事务所', extended:true, shell, catalogCard,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/beika.css', 'foundation/home-beika.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
  });
}
