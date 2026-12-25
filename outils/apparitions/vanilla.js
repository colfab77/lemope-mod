// Voir vanilla.sh.
const { spawn } = require('child_process')
const mineflayer = require('mineflayer')
const serveur = spawn('java', ['-Xmx2G', '-jar', 'server.jar', 'nogui'])
const dire = c => serveur.stdin.write(c + '\n')
const attendre = s => new Promise(r => setTimeout(r, s * 1000))
const HOSTILES = ['zombie', 'zombie_villager', 'skeleton', 'creeper', 'spider', 'enderman', 'witch', 'slime', 'pillager', 'drowned']
let journal = ''
serveur.stdout.on('data', d => { journal += d })
async function quand (re, max) {
  for (let i = 0; i < max * 4; i++) { const m = journal.match(re); if (m) return m; await attendre(0.25) }
  console.log(journal.slice(-3000)); throw new Error('pas vu : ' + re)
}
const vider = () => HOSTILES.forEach(h => dire('kill @e[type=' + h + ']'))
async function main () {
  await quand(/Done \(/, 300)
  const bot = mineflayer.createBot({ host: 'localhost', port: 25570, username: 'Temoin', version: '1.16.5' })
  bot.on('error', e => console.log(e))
  await new Promise(resolve => bot.once('spawn', resolve))
  for (const c of ['gamerule doDaylightCycle false', 'gamerule doWeatherCycle false', 'gamerule doPatrolSpawning false', 'difficulty normal', 'time set 18000',
    'gamemode creative Temoin', 'execute positioned 0 0 0 run locatebiome minecraft:dark_forest']) dire(c)
  const m = await quand(/dark_forest is at \[(-?\d+), ~, (-?\d+)\]/, 120)
  console.log('SANS MOD foret', m[1], m[2])
  dire(`tp Temoin ${m[1]} 150 ${m[2]}`)
  await attendre(10)
  dire(`spreadplayers ${m[1]} ${m[2]} 0 4 false Temoin`)
  await attendre(20)
  let mesures = []
  bot.on('entitySpawn', e => { if (HOSTILES.includes(e.name)) mesures.push([e.name, e.position.distanceTo(bot.entity.position)]) })
  for (const [nom, heure] of [['nuit', 18000], ['grotte', 18000]]) {
    dire('time set ' + heure)
    if (nom === 'grotte') {
      const o = bot.entity.position.floored(); let g = null
      for (let r = 0; r < 60 && !g; r++) {
        for (let x = -r; x <= r && !g; x++) for (let z = -r; z <= r && !g; z++) if (Math.max(Math.abs(x), Math.abs(z)) === r) {
          for (let y = 45; y > 11 && !g; y--) {
            const b = k => bot.blockAt(o.offset(x, y - o.y + k, z)); const a = b(0)
            if (a && /air/.test(a.name) && /air/.test(b(1).name) && b(-1).boundingBox === 'block') g = a.position
          }
        }
      }
      dire(`tp Temoin ${g.x}.5 ${g.y} ${g.z}.5`); await attendre(5)
    }
    vider(); await attendre(5); mesures = []
    for (let i = 0; i < 18; i++) { await attendre(10); vider() }
    const d = mesures.map(x => x[1]).sort((a, b) => a - b)
    console.log('SANS MOD', nom, 'joueur', String(bot.entity.position), ':', d.length, 'monstres, au plus pres', d.length ? d[0].toFixed(1) : '-', 'milieu',
      d.length ? d[d.length >> 1].toFixed(1) : '-', 'a moins de 24 blocs :', d.filter(x => x < 23.5).length)
  }
  dire('stop'); await attendre(5); process.exit(0)
}
main().catch(e => { console.log(e); serveur.kill(); process.exit(1) })
