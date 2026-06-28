const json = JSON.stringify({ k: 'branch', exp: Math.floor(Date.now() / 1000) + 3600 });
const base = Buffer.from(json).toString('base64');
let h = 0n;
for (let i = 0; i < base.length; i++) {
  h = (h * 31n + BigInt(base.charCodeAt(i))) & 0xffffffffn;
}
const sig = h.toString(16);
console.log(`${base}.${sig}`);
