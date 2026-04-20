const fs = require('fs');
const c = fs.readFileSync('src/components/Music/index.vue', 'utf8');
const m = c.match(/<style[^>]*>([\s\S]*)<\/style>/);
if (!m) { console.log('no style'); process.exit(1); }
const css = m[1];
let d = 0;
const lines = css.split('\n');
for (let i = 0; i < lines.length; i++) {
  const l = lines[i];
  const o = (l.match(/\{/g) || []).length;
  const cl = (l.match(/\}/g) || []).length;
  d += o - cl;
  if ((i + 1 >= 1560 && i + 1 <= 1580) || d < 0 || (i > 1300 && d === 0 && i < lines.length - 20)) {
    console.log(`L${i + 1} depth=${d}: ${l.trim().substring(0, 80)}`);
  }
}
console.log(`FINAL depth=${d}`);
