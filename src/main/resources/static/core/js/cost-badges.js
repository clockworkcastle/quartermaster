// Show API Costs (Settings › General, off unless switched on; steward-offers): a small badge on each button that
// spends an API's calls, with Steward's cost for it, number first ("1 call", "75 calls (max)" for an "up to",
// "~72 calls" for a learnt one). A button says what it runs: data-action (a Steward Action the app declares) and data-units (default
// 1), or, for work Steward has already priced as a whole (a plan, a learnt match), its line in data-cost-text. The
// cost is Steward's offer (GET /api/allowances/actions/{action}/confirmation: no API calls), asked once per action and units on the
// page; CostBadges.refresh() asks again (after work has run). With the setting off nothing is asked or added.
(function () {
  var asked = {};

  /** The offer's cost line, short: All's "12 calls · 838 remaining" -> "12 calls"; when it doesn't fit, the why's amount. */
  function badgeText(o) {
    var all = (o.choices || []).filter(function (c) { return c.kind === 'ALL'; })[0];
    var t = all ? all.text : (o.why || '').split(' needed')[0];
    t = String(t || '').split(' · ')[0].replace(/^about /, '~');
    return (/^up to /.test(t) ? t.slice(6) + ' (max)' : t) || null;   // number first: "75 calls (max)" 
  }

  function costOf(action, units) {
    var key = action + '|' + units;
    if (!asked[key]) {
      asked[key] = App.getJson('/api/allowances/actions/' + encodeURIComponent(action) + '/confirmation?units=' + units)
        .then(badgeText).catch(function () { return null; });   // not declared, or the server's away: no badge
    }
    return asked[key];
  }

  /** Badges every button under root marked data-action, or brings its badge up to date. */
  function mark(root) {
    if (window.SHOW_API_COSTS !== true) return;
    var list = (root || document).querySelectorAll('[data-action], [data-cost-text]');
    for (var i = 0; i < list.length; i++) {
      (function (btn) {
        var units = parseInt(btn.getAttribute('data-units'), 10), given = btn.getAttribute('data-cost-text');
        var cost = given !== null ? Promise.resolve(given || null) : costOf(btn.getAttribute('data-action'), isNaN(units) ? 1 : units);
        cost.then(function (t) {
          var old = btn.querySelector('[data-api-cost]');
          if (old && old.textContent === t) return;
          if (old) old.remove();
          if (!t) return;
          var b = document.createElement('span');
          b.className = 'badge rounded-pill text-bg-light border ms-1 fw-normal';
          b.setAttribute('data-api-cost', '');
          b.textContent = t;
          btn.appendChild(b);
        });
      })(list[i]);
    }
  }

  /** Asks Steward again for every badge (what's left has changed). */
  function refresh() {
    asked = {};
    mark(document);
  }

  // pages draw their buttons as they go: badge them once the page has settled after each change
  var observer = null, pending = false;
  function watch() {
    observer.observe(document.body, { childList: true, subtree: true, attributes: true, attributeFilter: ['data-action', 'data-units', 'data-cost-text'] });
  }
  function later() {
    if (pending) return;
    pending = true;
    setTimeout(function () { pending = false; observer.disconnect(); mark(document); watch(); }, 0);
  }
  if (window.SHOW_API_COSTS === true && typeof MutationObserver === 'function' && document.body) {
    observer = new MutationObserver(later);
    watch();
    later();
  }

  window.CostBadges = { mark: mark, refresh: refresh };
})();
