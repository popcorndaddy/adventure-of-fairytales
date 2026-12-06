import export as ex
ex.BOOKS.update({
 'orders': ex.lore_book('Camp Orders', [
   "Hold the road until the relief column comes. Two on watch at all hours. No fires after dark if there are lights in the east.",
   "Any traveller who passes is to be fed and asked what they have seen. Write it down. The Captain reads every word."]),
 'last_entry': ex.lore_book('The Last Entry', [
   "Day forty. No relief. The horses went first, then the dogs went quiet. We hear them at night, out past the firelight, walking in circles.",
   "Bren says the Crown is gone and no one is coming. I told him to keep the fire high. I am writing this so someone knows we held."]),
 'ledger': ex.lore_book("A Deserter's Ledger", [
   "Took the supply cart at the ford. Six barrels, one warhorse, the Captain's good boots. Nobody followed.",
   "If the King is dead then his oaths died with him. We owe nobody anything now. Anyone who comes asking can find out the hard way."]),
})
