'use strict';

{
  const id = 'theme-31', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-bancho/' + name;
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const scenes = {
    home: '蓝洞与寿司吧台', ledger: '收支结算单', manual: '分类与点单键盘',
    plans: '心愿与缴费计划', settings: '我的账本与装扮', picker: '账单月份选择',
  };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'reimburse',
    'profile-invite-entry': 'gift', 'profile-memory-lane': 'journal', backup: 'books',
    'profile-theme': 'saucer', 'profile-app-lock': 'gear', 'profile-privacy': 'shell',
    'profile-feedback': 'microphone', 'profile-about': 'home',
  };

  function sticker(name) {
    const img = document.createElement('img');
    img.src = art(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeSticker(file) {
    const img = document.createElement('img');
    img.src = homeArt(file);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncBanchoRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const label = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (label && label.textContent !== '今晚营业大丰收') {
      label.textContent = '今晚营业大丰收';
    }
    if (third.dataset.railQuery !== '海鲜日料') {
      third.dataset.railQuery = '海鲜日料';
    }
  }

  function mountBanchoQuickRail() {
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.banchoRailObserved === '1') return;
    rail.dataset.banchoRailObserved = '1';
    const apply = () => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncBanchoRailChip(rail);
    };
    apply();
    new MutationObserver(apply).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const view = template.content;
    const home = view.querySelector('#home');

    if (home) {
      const noren = document.createElement('div');
      noren.className = 'bancho-ocean-noren';
      noren.setAttribute('aria-hidden', 'true');
      home.prepend(noren);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年海鲜日料多少」';

      syncBanchoRailChip(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '营业与节奏极稳';

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        // Preserve #hub-reimburse-count badge by replacing only firstElementChild.
        button.querySelector('.hub-icon').firstElementChild.replaceWith(homeSticker(button.dataset.service + '.webp'));
      }
    }

    for (const button of view.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG as FluidMotion's measured launch origin.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[button.dataset.tab]));
      svg.replaceChildren(image);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const label = button.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
      }
    }

    for (const [button, name] of Object.entries(profile)) {
      const holder = view.querySelector('#' + button + ' > .profile-icon');
      if (holder) {
        holder.classList.add('bancho-trinket');
        holder.replaceChildren(sticker(name));
      }
    }

    queueMicrotask(mountBanchoQuickRail);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', mountBanchoQuickRail, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card bancho-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="bancho-catalog-ticket"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('duo'));
    return card;
  }

  function postedNotice(text) {
    const slip = document.createDocumentFragment(), image = sticker('receipt');
    image.className = 'bancho-posted-stamp';
    slip.append(image, document.createTextNode(text));
    return slip;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '班乔寿司店营业日报', extended: true,
    shell, catalogCard, postedNotice,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/controls.css', 'foundation/counter.css', 'foundation/home-bancho.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
  });
}
