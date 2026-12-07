'use strict';

{
  const id = 'theme-changan-crystal-vault';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = file => root + 'assets/' + file;
  const homeArt = file => root + 'assets/home-hd/' + file;
  const chapters = {
    home: '长安坊市 · 太乙炼金炉与梦奇钱袋',
    ledger: '坊市账簿 · 收支明细',
    manual: '太乙工坊 · 分类徽记与金额键盘',
    plans: '水晶宝库 · 心愿与缴费',
    settings: '长安府邸 · 我的账本与装扮',
    picker: '花朝月历 · 选择账单月份'
  };
  const tools = {
    '#profile-assets-entry': 'objects/vault-pet.webp', '#profile-recognition-entry': 'objects/furnace.webp',
    '#profile-invite-entry': 'services/gift.webp', '#profile-memory-lane': 'objects/camera.webp',
    '#backup': 'objects/case.webp', '#profile-theme': 'objects/crystal.svg',
    '.profile-haptics-row': 'category-icons/music.png', '#profile-app-lock': 'privacy-shield.webp',
    '#profile-privacy': 'category-icons/insurance.png', '#profile-feedback': 'objects/crystal-receipt.webp',
    '#profile-about': 'objects/alchemist.webp'
  };
  const navIcons = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp'
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的'
  };
  function figure(file) {
    const img = document.createElement('img');
    img.src = art(file);
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function homeFigure(file) {
    const img = document.createElement('img');
    img.src = homeArt(file);
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function syncChanganRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    if (chips[0]) {
      const s0 = chips[0].querySelector('.hub-rail-face > span:last-child') || chips[0].querySelector('span');
      if (s0 && s0.textContent !== '灵动胶囊自动记') s0.textContent = '灵动胶囊自动记';
    }
    if (chips[1]) {
      const s1 = chips[1].querySelector('.hub-rail-face > span:last-child') || chips[1].querySelector('span');
      if (s1 && s1.textContent !== '微信账单导入') s1.textContent = '微信账单导入';
    }
    if (chips[2]) {
      if (chips[2].dataset.railQuery !== '金币') chips[2].dataset.railQuery = '金币';
      const s2 = chips[2].querySelector('.hub-rail-face > span:last-child') || chips[2].querySelector('span');
      if (s2 && s2.textContent !== '被动额外加金币！') s2.textContent = '被动额外加金币！';
    }
  }
  function suppressDevSseDisconnectToast() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const bar = document.getElementById('ledger-dev-error');
    if (bar && bar.textContent && bar.textContent.includes('页面连接中断')) {
      bar.hidden = true;
    }
  }
  function observeLiveChanganRail() {
    const bind = () => {
      if (LedgerThemes.current() === id) suppressDevSseDisconnectToast();
      if (document.body && document.body.dataset.ccvDevGuard !== '1') {
        document.body.dataset.ccvDevGuard = '1';
        new MutationObserver(() => {
          if (LedgerThemes.current() === id) suppressDevSseDisconnectToast();
        }).observe(document.body, { childList: true });
      }
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._ccvRailObserver) return;
      if (LedgerThemes.current() === id) syncChanganRail(rail);
      const obs = new MutationObserver(() => {
        if (LedgerThemes.current() === id) syncChanganRail(rail);
      });
      obs.observe(rail, { childList: true, subtree: true });
      rail._ccvRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }
  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');
    const skyline = document.createElement('div');
    skyline.className = 'ccv-market-sky';
    skyline.setAttribute('aria-hidden', 'true');
    home.prepend(skyline);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「本月经济发育领先多少」';

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '经济碾压 · 发育极稳';

    syncChanganRail(home.querySelector('#hub-quick-rail'));

    for (const tile of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // Do not replace the live count (.hub-badge) beside the reimbursement artwork.
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeFigure(tile.dataset.service + '.webp'));
    }
    for (const [selector, file] of Object.entries(tools)) {
      const well = dom.querySelector('#settings ' + selector + ' > .profile-icon');
      well.classList.add('ccv-profile-tool');
      well.replaceChildren(figure(file));
    }
    const navigation = dom.querySelector('#primary-navigation');
    navigation.classList.add('ccv-palace-rail');
    for (const button of navigation.querySelectorAll('.nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      // FluidMotion takes its origin from this same SVG, including after theme switches.
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navIcons[button.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        let label = button.querySelector('.nav-face > span');
        if (!label) {
          label = document.createElement('span');
          svg.after(label);
        }
        label.textContent = '记一笔';
      } else {
        const text = navLabels[button.dataset.tab];
        if (text) {
          button.setAttribute('aria-label', text);
          if (svg.nextElementSibling) svg.nextElementSibling.textContent = text;
        }
      }
    }
    dom.querySelector('#t2-sticker-title').textContent = '分类徽记';
    dom.querySelector('#t2-sticker-shelf').setAttribute('aria-label', '精选分类徽记');
    dom.querySelector('#t2-rp-change').textContent = '换徽记 ›';
    dom.querySelector('.manual-hero-swap-chip').textContent = '换徽记 ›';
    dom.querySelector('.manual-hero-sub').firstChild.nodeValue = '本笔徽记：';
    observeLiveChanganRail();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card ccv-catalog-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="ccv-card-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('objects/furnace.webp'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '盛世长安坊市与太乙炼金炉', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'palace.css', 'chambers.css', 'market.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(chapters).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = chapters[scene];
      const customize = document.getElementById('t2-preview-customize');
      if (customize && LedgerThemes.current() === id) customize.textContent = '去换徽记 ›';
    },
    postedNotice(message) {
      const notice = document.createDocumentFragment();
      const receipt = figure('objects/crystal-receipt.webp');
      receipt.className = 'ccv-posted-seal';
      notice.append(receipt, document.createTextNode(message));
      return notice;
    }
  });
}
