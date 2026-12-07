'use strict';

{
  const id = 'theme-marmalade-suitcase', root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const art = piece => root + 'assets/' + piece + '.webp';
  const homeArt = piece => root + 'assets/home-paddington/' + piece + '.webp';
  const scenes = {
    home: '帕丁顿车站与应急果酱皮箱',
    ledger: '皮面装订的收支明细',
    manual: '黄铜扣记账台',
    plans: '旅行存折与缴费日历',
    settings: '我的旅行箱',
    picker: '账簿月份索引'
  };
  const profile = {
    '#profile-assets-entry': 'entries/budget',
    '#profile-recognition-entry': 'objects/post',
    '#profile-invite-entry': 'entries/gift',
    '#profile-memory-lane': 'entries/gear',
    '#backup': 'objects/widget-mark',
    '#profile-theme': 'objects/hat',
    '.profile-haptics-row': 'objects/widget-voice',
    '#profile-app-lock': 'objects/privacy-lock',
    '#profile-privacy': 'objects/privacy-lock',
    '#profile-feedback': 'entries/reimburse',
    '#profile-about': 'objects/bear'
  };
  const navIcons = {
    home: ['nav-home', 151, 108],
    ledger: ['nav-ledger', 117, 112],
    manual: ['nav-add', 161, 125],
    plans: ['nav-plans', 72, 117],
    settings: ['nav-settings', 156, 106]
  };

  function illustration(piece) {
    const img = document.createElement('img');
    img.src = art(piece);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeIllustration(piece, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = homeArt(piece);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  // The shared renderer replaces the chips when a review or reimbursement is due.
  class SuitcaseQuickRail extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.labelTripQuery());
      this.observer.observe(this, { childList: true });
      this.labelTripQuery();
    }
    disconnectedCallback() {
      this.observer.disconnect();
    }
    labelTripQuery() {
      const chip = this.querySelector('.hub-rail-chip:last-child');
      if (!chip) return;
      chip.dataset.railQuery = '应急果酱';
      chip.querySelector('.hub-rail-face > span').textContent = '红帽子底下藏着应急钱';
    }
  }

  if (!customElements.get('suitcase-quick-rail')) {
    customElements.define('suitcase-quick-rail', SuitcaseQuickRail);
  }

  class SuitcaseBudgetFrame extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.dressBudget());
      this.observer.observe(this, { childList: true });
      this.dressBudget();
    }
    disconnectedCallback() {
      this.observer.disconnect();
    }
    dressBudget() {
      const hero = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (hero) hero.src = homeArt('cockpit-hero');
      for (const figure of this.querySelectorAll('.hub-hero-figure, .hub-safe-val')) {
        figure.style.setProperty('--ms-glyphs', figure.textContent.trim().length);
      }
      const spend = this.querySelector('.hub-story-row > span:first-child b');
      if (spend && /^¥[\d,]+$/.test(spend.textContent)) spend.append('.00');
      const tally = this.querySelector('.hub-story-row > span:last-child');
      if (tally && !tally.childElementCount) {
        tally.textContent = tally.textContent.replace(/(共|剩)\s+(\d+)\s+(笔|天)/g, '$1$2$3');
      }
    }
  }
  if (!customElements.get('suitcase-budget-frame')) {
    customElements.define('suitcase-budget-frame', SuitcaseBudgetFrame);
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;
    const home = dom.getElementById('home');

    if (home) {
      const banner = homeIllustration('scene-header', 'ms-station-art');
      banner.fetchPriority = 'high';
      banner.alt = '小熊抱着果酱坐在站台的皮箱上，行李牌写着：请照看好这本账册。';
      home.prepend(banner);

      const omniCopy = home.querySelector('.hub-omni-copy');
      omniCopy.textContent = '搜账单 · 查功能 · 问「应急果酱与差旅花多少」';
      const rail = home.querySelector('#hub-quick-rail');
      const tripRail = document.createElement('suitcase-quick-rail');
      for (const {name, value} of rail.attributes) tripRail.setAttribute(name, value);
      tripRail.append(...rail.childNodes);
      rail.replaceWith(tripRail);

      const budget = home.querySelector('#hub-month-budget');
      const frame = document.createElement('suitcase-budget-frame');
      frame.id = budget.id;
      frame.className = budget.className;
      frame.dataset.steadyLabel = '礼貌节制·应急无忧';
      budget.replaceWith(frame);
      const motto = document.createElement('p');
      motto.className = 'ms-motto';
      motto.textContent = '给婶婶买礼物的伦敦古董店储蓄 · 帽子底下永远留一份应急果酱钱';
      home.querySelector('.hub-sticky-head').after(motto);
      const actions = home.querySelector('#hub-crown-actions');
      actions.prepend(home.querySelector('#hub-live-pill'));
      home.querySelector('#hub-feed').after(actions);
    }

    for (const button of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // Keep the sibling .hub-badge intact on reimbursement and other services.
      const first = button.querySelector('.hub-icon')?.firstElementChild;
      if (first) first.replaceWith(homeIllustration(button.dataset.service));
    }

    for (const [selector, part] of Object.entries(profile)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      if (well) {
        well.classList.add('ms-fitting');
        well.replaceChildren(illustration(part));
      }
    }

    // Keep the live SVG as FluidMotion's measurement target; its only child is a bitmap.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const [iconName, w, h] = navIcons[isManual ? 'manual' : button.dataset.tab];
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      sprite.setAttribute('width', w);
      sprite.setAttribute('height', h);
      sprite.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      sprite.setAttribute('href', homeArt(iconName));
      svg.replaceChildren(sprite);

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

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'theme-card ms-catalog';
    card.innerHTML = '<span class="ms-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></span>';
    const mark = illustration('objects/widget-mark');
    mark.loading = 'lazy';
    card.append(mark);
    return card;
  }

  LedgerThemes.register({
    ...base,
    id,
    root,
    extended: true,
    title: '应急橘子果酱与古董皮箱',
    shell,
    catalogCard,
    styles: [...base.styles, 'layout.css', 'materials.css', 'home.css', 'travel-ledger.css', 'home-paddington.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const stamp = illustration('objects/stamp'), notice = document.createDocumentFragment();
      stamp.className = 'ms-posted';
      notice.append(stamp, document.createTextNode(text));
      return notice;
    }
  });
}
