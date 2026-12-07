'use strict';

{
  const id = 'theme-5';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const homeArt = key => root + 'assets/home-ranch/' + key + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const scenes = {
    home: '春日牧场与月度钱袋', ledger: '农事账簿与逐笔明细', manual: '像素分类与记账键盘',
    plans: '心愿存钱罐与缴费日历', settings: '个人账本与装扮', picker: '账簿月份选择',
  };

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '出货箱满载大丰收') {
      span.textContent = '出货箱满载大丰收';
    }
    if (third.getAttribute('data-rail-query') !== '春季种子农具') {
      third.setAttribute('data-rail-query', '春季种子农具');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.sr05Observed === '1') return;
    liveRail.dataset.sr05Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const nodes = template.content;
    const home = nodes.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'sr05-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML = '<span class="sr05-marquee-plaque"><b>星露谷 · 春日零钱牧场</b></span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「春季种子农具花多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '春日丰收 · 金币满箱';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const image = document.createElement('img');
        image.draggable = false;
        image.alt = '';
        image.src = homeArt(button.dataset.service);
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(image);
      }
    }

    for (const button of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      // ManualPaper & FluidMotion measure the live SVG when the record sheet opens.
      const glyph = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!glyph) continue;
      const isManual = button.id === 'manual-add';
      const art = document.createElementNS(glyph.namespaceURI, 'image');
      glyph.setAttribute('viewBox', '0 0 64 64');
      glyph.classList.add('farm-nav-icon');
      art.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      art.setAttribute('width', '64');
      art.setAttribute('height', '64');
      glyph.replaceChildren(art);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          glyph.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    const skins = nodes.querySelector('#t2-widget-skin-bar');
    if (skins) {
      const farm = document.createElement('button');
      farm.type = 'button';
      farm.className = 't2-w-skin-pill';
      farm.dataset.widgetSkin = 'pocket_farm';
      farm.setAttribute('aria-pressed', 'false');
      farm.innerHTML = '<i class="t2-w-skin-dot farm-skin-dot" aria-hidden="true"></i><span>零钱牧场</span><em class="t2-w-skin-vip">VIP</em>';
      skins.append(farm);
    }

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card farm-catalog-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="farm-catalog-copy"><span class="farm-edition">THEME 05</span>'
      + '<strong data-theme-title>零钱牧场</strong><span class="farm-catalog-tags">'
      + '<span data-theme-current hidden>使用中</span><span data-theme-vip hidden>VIP 专属</span>'
      + '<span data-theme-available hidden>可用</span></span><span class="farm-catalog-link">查看预览 ›</span></div>'
      + '<img class="farm-catalog-print" data-cover="home" alt="" loading="lazy">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '零钱牧场', extended: true, root, shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/farm.css', 'foundation/home-ranch.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
  });
}
