// Show API Costs (cost-badges.js): a button marked data-action (and data-units) gets a small badge with Steward's cost
// for it (GET /api/allowances/actions/{action}/confirmation), number first; with the setting off, nothing is asked or added.
const test = require('node:test');
const assert = require('node:assert/strict');
const { load, settle } = require('./load-scripts');

const offer = (text, kind) => ({ data: { ask: false, why: null, usage: { unit: 'calls' },
  choices: [{ kind: kind || 'ALL', units: 1, cost: 1, fits: true, text, parts: [] }] } });
const page = on => load(['app.js', 'ui.js', 'cost-badges.js'], {
  html: '<button id="one" data-action="highlights">Look</button><button id="many" data-action="squads" data-units="75">Squads</button>' +
        '<button id="learnt" data-action="live">Follow</button><button id="plain">Plain</button>' +
        '<button id="priced" data-cost-text="~72 calls">Follow</button>',
  before: w => { w.SHOW_API_COSTS = on; },
  routes: {
    '/api/allowances/actions/highlights/confirmation?units=1': offer('1 call · 838 remaining'),
    '/api/allowances/actions/squads/confirmation?units=75': offer('up to 75 calls · 838 remaining'),
    '/api/allowances/actions/live/confirmation?units=1': offer('about 72 calls · 838 remaining')
  } });
const badge = (w, id) => { const b = w.document.getElementById(id).querySelector('[data-api-cost]'); return b ? b.textContent : null; };

test('Show API Costs on: each data-action button has Steward\'s cost, number first; a learnt one is "~"', async () => {
  const w = page(true);
  w.CostBadges.mark(w.document);
  await settle(); await settle();
  assert.equal(badge(w, 'one'), '1 call');
  assert.equal(badge(w, 'many'), '75 calls (max)', 'number first: the most it can be, (max) after');
  assert.equal(badge(w, 'learnt'), '~72 calls');
  assert.equal(badge(w, 'plain'), null, 'not a spending button');
  assert.equal(badge(w, 'priced'), '~72 calls', 'priced by Steward already (a plan, a learnt match): its line as given');
});

test('Show API Costs off: no badge, and nothing asked', async () => {
  const w = page(false);
  w.CostBadges.mark(w.document);
  await settle(); await settle();
  assert.equal(badge(w, 'one'), null);
  assert.ok(!w.calls.some(c => /allowances\/offer/.test(c.url || c)), 'no offers asked for');
});
