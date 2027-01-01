/* 唐辰L启动器 · 官网交互（Premium） */
(function () {
  'use strict';
  var root = document.documentElement;
  var reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  /* ---------- 主题 ---------- */
  var themeBtn = document.getElementById('themeBtn');
  function applyTheme(mode) {
    root.setAttribute('data-theme', mode);
    try { localStorage.setItem('tcl-theme', mode); } catch (e) {}
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', mode === 'dark' ? '#070A0E' : '#FAFCFE');
  }
  if (themeBtn) {
    themeBtn.addEventListener('click', function () {
      applyTheme(root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark');
    });
  }
  var mq = window.matchMedia('(prefers-color-scheme: light)');
  if (mq.addEventListener) {
    mq.addEventListener('change', function (e) {
      var saved = null;
      try { saved = localStorage.getItem('tcl-theme'); } catch (err) {}
      if (!saved) applyTheme(e.matches ? 'light' : 'dark');
    });
  }

  /* ---------- 导航状态 + 滚动进度 ---------- */
  var nav = document.getElementById('nav');
  var progress = document.getElementById('progress');
  function onScroll() {
    var y = window.scrollY || window.pageYOffset;
    if (nav) nav.classList.toggle('scrolled', y > 10);
    if (progress) {
      var h = document.documentElement.scrollHeight - window.innerHeight;
      progress.style.width = (h > 0 ? Math.min(100, (y / h) * 100) : 0) + '%';
    }
  }
  window.addEventListener('scroll', onScroll, { passive: true });
  window.addEventListener('resize', onScroll);
  onScroll();

  /* ---------- 滚动渐显（带阶梯延迟） ---------- */
  var reveals = Array.prototype.slice.call(document.querySelectorAll('.reveal'));
  // 同一容器内的元素依次延迟
  var groups = new Map();
  reveals.forEach(function (el) {
    var parent = el.parentElement;
    var n = groups.get(parent) || 0;
    el.style.setProperty('--d', Math.min(n, 6) * 70 + 'ms');
    groups.set(parent, n + 1);
  });

  if ('IntersectionObserver' in window && !reduce) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add('in');
          io.unobserve(entry.target);
        }
      });
    }, { threshold: 0.1, rootMargin: '0px 0px -60px 0px' });
    reveals.forEach(function (el) { io.observe(el); });
  } else {
    reveals.forEach(function (el) { el.classList.add('in'); });
  }

  /* ---------- 导航高亮当前区块 ---------- */
  var navLinks = Array.prototype.slice.call(document.querySelectorAll('.nav-links a'));
  var targets = navLinks
    .map(function (a) {
      var id = a.getAttribute('href');
      return { a: a, el: id && id.length > 1 ? document.querySelector(id) : null };
    })
    .filter(function (t) { return t.el; });

  if ('IntersectionObserver' in window && targets.length) {
    var spy = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (!entry.isIntersecting) return;
        var hit = targets.filter(function (t) { return t.el === entry.target; })[0];
        if (!hit) return;
        navLinks.forEach(function (a) { a.classList.remove('active'); });
        hit.a.classList.add('active');
      });
    }, { threshold: 0, rootMargin: '-45% 0px -50% 0px' });
    targets.forEach(function (t) { spy.observe(t.el); });
  }

  /* ---------- 卡片光斑跟随鼠标 ---------- */
  if (!reduce) {
    Array.prototype.slice.call(document.querySelectorAll('.card')).forEach(function (card) {
      card.addEventListener('pointermove', function (e) {
        var r = card.getBoundingClientRect();
        card.style.setProperty('--mx', ((e.clientX - r.left) / r.width) * 100 + '%');
        card.style.setProperty('--my', ((e.clientY - r.top) / r.height) * 100 + '%');
      });
    });
  }

  /* ---------- 截图放大 ---------- */
  Array.prototype.slice.call(document.querySelectorAll('.gallery figure')).forEach(function (fig) {
    fig.addEventListener('click', function () {
      var img = fig.querySelector('img');
      if (!img) return;
      var overlay = document.createElement('div');
      overlay.style.cssText =
        'position:fixed;inset:0;z-index:999;background:rgba(4,7,11,.86);' +
        'backdrop-filter:blur(14px);display:flex;align-items:center;justify-content:center;' +
        'padding:26px;cursor:zoom-out;opacity:0;transition:opacity .28s ease';
      var big = document.createElement('img');
      big.src = img.src;
      big.style.cssText =
        'max-width:min(92vw,540px);max-height:88vh;border-radius:24px;' +
        'box-shadow:0 40px 90px rgba(0,0,0,.7);transform:scale(.95);' +
        'transition:transform .36s cubic-bezier(.22,1,.36,1)';
      overlay.appendChild(big);
      document.body.appendChild(overlay);
      requestAnimationFrame(function () {
        overlay.style.opacity = '1';
        big.style.transform = 'scale(1)';
      });
      function close() {
        overlay.style.opacity = '0';
        big.style.transform = 'scale(.97)';
        setTimeout(function () { overlay.remove(); }, 260);
        document.removeEventListener('keydown', onKey);
      }
      function onKey(e) { if (e.key === 'Escape') close(); }
      overlay.addEventListener('click', close);
      document.addEventListener('keydown', onKey);
    });
  });

  /* ---------- SHA-256 复制 ---------- */
  Array.prototype.slice.call(document.querySelectorAll('.sha .copy')).forEach(function (btn) {
    btn.addEventListener('click', function () {
      var box = btn.closest('.sha');
      var hash = box ? box.getAttribute('data-hash') : '';
      if (!hash) return;
      function done() {
        btn.textContent = '已复制';
        btn.classList.add('ok');
        setTimeout(function () { btn.textContent = '复制'; btn.classList.remove('ok'); }, 1600);
      }
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(hash).then(done).catch(fallback);
      } else { fallback(); }
      function fallback() {
        var t = document.createElement('textarea');
        t.value = hash;
        t.style.position = 'fixed';
        t.style.opacity = '0';
        document.body.appendChild(t);
        t.select();
        try { document.execCommand('copy'); done(); } catch (e) {}
        t.remove();
      }
    });
  });

  /* ---------- 平滑锚点 ---------- */
  document.querySelectorAll('a[href^="#"]').forEach(function (a) {
    a.addEventListener('click', function (e) {
      var href = a.getAttribute('href');
      if (!href || href.length < 2) return;
      var target = document.querySelector(href);
      if (!target) return;
      e.preventDefault();
      var top = target.getBoundingClientRect().top + window.scrollY - 80;
      window.scrollTo({ top: top, behavior: reduce ? 'auto' : 'smooth' });
    });
  });
})();
