'use strict';

{
  const id = 'theme-16';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = key => root + 'assets/objects/' + key + '.webp';
  const ornament = key => root + 'assets/haitang/' + key + '.webp';
  const scenes = {
    home: '碎玉轩海棠月例银', ledger: '绢本账册与收支明细', picker: '选择账单月份',
    manual: '分类摆件与玉瓷键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const tree = tpl.content;
    const names = {budget: '本月份例银', cooling: '内务府核准'};
    for (const tile of tree.querySelectorAll('#home .hub-service')) {
      const key = tile.dataset.service;
      const img = document.createElement('img');
      img.alt = ''; img.draggable = false; img.src = ornament(key);
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(img);
      if (names[key]) tile.querySelector('.hub-label').textContent = names[key];
    }
    const budget = tree.querySelector('#hub-month-budget');
    budget.dataset.walletTitle = '小主体己私房钱';
    budget.dataset.limitTitle = names.budget;
    tree.querySelector('#budget-center-title').textContent = names.budget;
    const cooling = tree.querySelector('#cooling-pool-title');
    cooling.dataset.listTitle = names.cooling;
    cooling.textContent = names.cooling;

    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion uses this same SVG as the manual-entry opening anchor.
      const svg = tab.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const height = tab.id === 'manual-add' ? 42 : 35;
      svg.setAttribute('viewBox', '0 0 42 ' + height);
      image.setAttribute('width', '42');
      image.setAttribute('height', String(height));
      image.setAttribute('href', ornament('nav-' + (tab.id === 'manual-add' ? 'flower' : tab.dataset.tab)));
      svg.replaceChildren(image);
      if (tab.id === 'manual-add') {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (tab.dataset.tab === 'ledger') {
        tab.setAttribute('aria-label', '明细');
        tab.querySelector('.nav-face > span').textContent = '明细';
      }
    }
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="palace_allowance" aria-pressed="false"><i class="t2-w-skin-dot palace-skin-dot" aria-hidden="true"></i><span>内务府月例银子</span><em class="t2-w-skin-vip">VIP</em></button>');
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'theme-card palace-catalog';
    card.innerHTML = '<span class="palace-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><small>查看预览 ›</small></span><img alt="" loading="lazy" src="' + object('consort') + '">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '甄嬛传 · 内务府月例银子', shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/palace.css', 'foundation/haitang-home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [
      scene, root + 'previews/' + scene + '.webp' + (scene === 'home' ? '?v=haitang-hd' : ''),
    ])),
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[scene];
    },
  });
}
