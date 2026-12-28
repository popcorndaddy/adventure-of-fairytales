// Sparkles and messages for the big moments:
//   global.fairytaleWelcome(player)          - first time in the world
// Sounds and particles are played at the player (not at the world origin).

function ftAt(player, cmd) {
  player.server.runCommandSilent(`execute as ${player.username} at @s run ${cmd}`)
}
function ftLater(player, ticks, fn) {
  let server = player.server
  let name = player.username
  server.scheduleInTicks(ticks, () => {
    let p = server.getPlayer(name)
    if (p) fn(p)
  })
}
function ftTitle(player, fadeIn, stay, fadeOut, title, subtitle) {
  let n = player.username
  let s = player.server
  s.runCommandSilent(`title ${n} times ${fadeIn} ${stay} ${fadeOut}`)
  s.runCommandSilent(`title ${n} subtitle ${JSON.stringify(subtitle)}`)
  s.runCommandSilent(`title ${n} title ${JSON.stringify(title)}`)
}
function ftActionbar(player, text) {
  player.server.runCommandSilent(`title ${player.username} actionbar ${JSON.stringify(text)}`)
}

// ---- welcome: the title card and the fanfare are drawn and played by the player's own game (AOF Buddies,
// /aof_welcomecard): a full-screen card over a darkened world, about seven seconds, with the music at the listener
// so it moves with them. The fanfare lands at 2.2 s; the sparkles around the player follow that timing.
global.fairytaleWelcome = player => {
  player.server.runCommandSilent(`aof_welcomecard ${player.username}`)
  // during the build-up: a few soft white motes rising around you
  ftAt(player, 'particle minecraft:end_rod ~ ~0.6 ~ 1.4 0.4 1.4 0.01 12 force @s')
  ftLater(player, 22, p => ftAt(p, 'particle minecraft:end_rod ~ ~0.6 ~ 1.4 0.4 1.4 0.01 16 force @s'))
  ftLater(player, 44, p => {
    // on the big hit: a purple and gold burst
    ftAt(p, 'particle minecraft:dragon_breath ~ ~1.2 ~ 1.2 0.7 1.2 0.03 70 force @s')
    ftAt(p, 'particle minecraft:wax_on ~ ~1.4 ~ 1.4 0.9 1.4 1 45 force @s')
    ftAt(p, 'particle minecraft:firework ~ ~1.8 ~ 1.0 0.6 1.0 0.12 70 force @s')
    ftAt(p, 'particle minecraft:end_rod ~ ~1.2 ~ 0.9 0.9 0.9 0.04 30 force @s')
  })
  ftLater(player, 150, p => ftActionbar(p, [{ text: 'Your ', color: 'gray' }, { text: 'Adventure Book', color: '#C062F0' },
    { text: ' is in your inventory: how everything in the pack works.', color: 'gray' }]))
}
