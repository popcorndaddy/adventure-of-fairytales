# Writing standard: explain it like a Minecraft mod

Owner's rule (Colten, 12 Dec 2026). It applies to every piece of player-facing or informational text in the pack: books
(Adventure Book, Book of Creatures, Mystical Bees book, the future Storage and Industry book), tooltips, JEI info pages,
quest descriptions, chat messages, the README and changelogs, and design docs.

**The pack is medieval. The text is not.** Adventures of Fairytale is a Minecraft modpack, and its mods are Minecraft
mods. Information is written the way a good mod explains itself: plain, clear, modern English that tells the player what
a thing is, how to get it, and how to use it. The fantasy setting is never a reason to write in fake old English,
riddles, flowery prose or broken, clipped sentences.

## Rules
1. **Say what it does, then how to use it.** Recipes, inputs and outputs, numbers, buttons and keys stated outright.
2. **Normal sentences.** Full, grammatical, short. No "Ye shall...", "'Tis...", "thy", "hath", "ere", no dropped articles
   ("Place crate. Feed fuel."), no word salad to sound mysterious.
3. **Use the game's names.** Call items and blocks exactly what they're called in game. "Right-click", "shift-click",
   "crafting grid", "slot", "ticks/seconds", "blocks away".
4. **Concise, not dumbed down.** Don't repeat yourself; leave some discoveries to the player, but never hide how a
   mechanic works behind flavour.
5. **Flavour goes in its own place.** Story is welcome in *story* text: Apollo Thorne's letters, the Chronicle of
   Elderwyn, journals found in the world, the lore books. Even there it must read like a real person wrote it (natural,
   emotional, handwritten feel), not AI-sounding and not pseudo-archaic. A guide page may open with one short line of
   flavour, then it explains plainly.
6. **Natural, not AI-sounding.** No stacked adjectives, no "embark on a journey", no "a testament to", no em-dash chains.

## Examples
| Don't | Do |
|---|---|
| "Ye who seeketh order, bestow upon the Crate thy plunder, and the Leafy shall see it done." | "Drop your loot into a Sorting Crate. Your Leafy Traveler empties it and puts each item in the right chest." |
| "Fire. Ore. Patience. The Smelter rewards." | "The Hearth Smelter smelts several stacks side by side. Put fuel in its fire-box to run it." |
| "Mark the vessel, and the small one heeds it not." | "Stamp a chest and Leafy will never take from it or put anything in it." |

## Checking
Before shipping text, read it aloud as if explaining the mod to a friend who has never played it. If it sounds like a
costume, rewrite it. `grep -Ei "\b(thee|thou|thy|ye|'tis|hath|doth|ere|naught|whence|thine)\b"` over the text should
find nothing outside story text.
