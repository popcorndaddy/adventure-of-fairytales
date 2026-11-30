// AI goals for the Withered Sentinel (the entity itself is registered in startup_scripts/bosses/withered_sentinel.js).
// His fighting is done in that startup script's tick; these goals only pick a target and keep him looking around.

const $WsPlayer = Java.loadClass('net.minecraft.world.entity.player.Player')

EntityJSEvents.addGoalSelectors('kubejs:withered_sentinel', e => {
  e.floatSwim(0)
  e.lookAtEntity(8, $WsPlayer, 24, 1.0, false)
  e.randomLookAround(9)
})

// EntityJS names the target-goal event 'addGoals'
EntityJSEvents.addGoals('kubejs:withered_sentinel', e => {
  // players first, found even without line of sight, checked every tick; anything that hurts him comes second
  e.nearestAttackableTarget(1, $WsPlayer, 1, false, false, p => !p.isCreative() && !p.isSpectator())
  e.hurtByTarget(2, [], false, [])
})
