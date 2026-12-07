// The class emblems only exist to be drawn on the Choose Your Path screen.
JEIEvents.hideItems(event => {
  ;['human', 'knight', 'ranger', 'mage', 'farmer', 'miner', 'rogue'].forEach(c => event.hide(`aof_buddies:emblem_${c}`))
})
