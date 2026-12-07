'use strict';

{
  const id = 'theme-grizzco-golden-egg';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const homeArt = name => root + 'assets/home-hd/' + name;
  const scenes = {
    home: '商会工位 · 金鲑鱼卵网筐', ledger: '收支明细 · 白墨账页',
    manual: '记一笔 · 防滑数字键与分类贴纸', plans: '计划 · 储蓄罐和缴费日程',
    settings: '我的 · 工牌与个人装扮', picker: '账单选择器 · 月份印记'
  };
  const fittings = {
    '#profile-assets-entry': 'entries/budget', '#profile-recognition-entry': 'objects/scanner',
    '#profile-invite-entry': 'entries/gift', '#profile-memory-lane': 'objects/camera',
    '#backup': 'objects/archive', '#profile-theme': 'entries/gear', '.profile-haptics-row': 'objects/widget-voice',
    '#profile-app-lock': 'objects/privacy-lock', '#profile-privacy': 'privacy-shield',
    '#profile-feedback': 'objects/radio', '#profile-about': 'objects/widget-mark'
  };
  const navIcons = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp'
  };

  function sticker(part) {
    const image = document.createElement('img');
    image.src = root + 'assets/' + part + '.webp';
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homeSprite(file) {
    const image = document.createElement('img');
    image.src = homeArt(file);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function bindQuickRailObserver() {
    if (LedgerThemes.current() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.gzBound === '1') return;
    rail.dataset.gzBound = '1';
    const syncThirdChip = () => {
      const chips = rail.querySelectorAll('.hub-rail-chip');
      const target = chips[2]?.querySelector('.hub-rail-face > span');
      if (target && target.textContent !== 'WAVE配额达标!') {
        target.textContent = 'WAVE配额达标!';
      }
    };
    syncThirdChip();
    new MutationObserver(syncThirdChip).observe(rail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    const banner = document.createElement('div');
    banner.className = 'gz-pier-banner';
    banner.setAttribute('aria-hidden', 'true');
    home.prepend(banner);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) {
      omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「本月打工攒了多少金卵」';
    }

    const railChips = home.querySelectorAll('#hub-quick-rail .hub-rail-chip');
    if (railChips[2]) {
      const chipSpan = railChips[2].querySelector('.hub-rail-face > span');
      if (chipSpan) chipSpan.textContent = 'WAVE配额达标!';
    }

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '配额超额达成!';
    }

    for (const button of home.querySelectorAll('.hub-service')) {
      const key = button.dataset.service;
      const isPrimary = Boolean(button.closest('.hub-primary'));
      // Preserve following sibling #hub-reimburse-count.hub-badge
      button.querySelector('.hub-icon > :first-child').replaceWith(
        homeSprite((isPrimary ? 'pri-' : 'sec-') + key + '.webp')
      );
    }

    for (const [row, part] of Object.entries(fittings)) {
      const icon = dom.querySelector(row + ' > .profile-icon');
      icon.classList.add('grizzco-badge');
      icon.replaceChildren(sticker(part));
    }

    // Keep the original SVG box on all 5 nav buttons (#manual-add is measured by FluidMotion).
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      sprite.setAttribute('width', '64');
      sprite.setAttribute('height', '64');
      sprite.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navIcons[button.dataset.tab]));
      svg.replaceChildren(sprite);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    } else {
      queueMicrotask(bindQuickRailObserver);
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card grizzco-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="grizzco-swingtag"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('objects/widget-mark'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '熊先生商会打工与金鲑鱼卵', shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'ink.css', 'dock.css', 'paperwork.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
      const material = document.getElementById('t2-dock-sub');
      if (material) material.textContent = '金鲑鱼卵网筐 · 防滑贴纸 · 果冻墨';
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const mark = sticker('objects/check');
      mark.className = 'grizzco-posted';
      fragment.append(mark, document.createTextNode(text));
      return fragment;
    }
  });
}
