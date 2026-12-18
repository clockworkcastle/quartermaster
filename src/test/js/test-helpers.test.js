const test = require('node:test');
const assert = require('node:assert');
const { load, until, quiet } = require('./load-scripts');

// Tests wait on what a page shows, not on a fixed number of ticks, so a busy machine can't fail them.
test('until waits for a change that comes later; quiet waits until a page stops changing', async () => {
  let ready = false;
  setTimeout(() => { ready = true; }, 30);
  assert.equal(await until(() => ready), true);
  assert.equal(await until(() => false, 20), false, 'gives up after ms');
  const w = load([], { kit: false, html: '<div id="x"></div>' });
  let n = 0;
  const step = () => { w.document.getElementById('x').textContent = String(++n); if (n < 5) setTimeout(step, 10); };
  step();
  await quiet(w);
  assert.equal(w.document.getElementById('x').textContent, '5');
});
