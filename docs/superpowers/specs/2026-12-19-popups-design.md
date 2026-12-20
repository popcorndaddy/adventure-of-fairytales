> **Status (19 Dec 2026):** APPROVED 19 Dec 21:37 by Colten ("yes"). Owner, 19 Dec 21:31: "when an item or something is done, make
> a little pop up tab on the right side of the screen ... like the achievements and quests do, and then slide off the
> screen", and "this should be used in more areas as well ... like for the letters as well instead of the bottom text".

# Pop-ups for all our mods

## What it is
A small tab that slides in at the top right of the screen, the way Minecraft's advancement and recipe pop-ups do,
stays a few seconds, then slides off. Each one has an icon, one bold line and one small line, for example:

- [letter icon] **New letter from Apollo** / Added to your Adventure Book
- [steel gear] **Steel Gear x16 crafted** / Assembler, west workshop
- [Leafy's face] **Leafy learned where Oak Logs go** / Wood chest by the door

It is built on Minecraft's own pop-up system (`ToastComponent`), so it stacks and queues like advancements do and
never covers them up. The server sends one small packet; the client draws it.

## The look
- The same size and timing as Minecraft's advancement pop-up (160 x 32, slides in, about 5 seconds, slides out).
- Each mod has its own frame, drawn in the pack's book style (art previewed for approval first):
  - **Buddies (letters, Bramble, Leafy, knights):** parchment with a small red wax seal.
  - **Storage & Industry:** dark iron with brass corners.
  - **Mystical Bees:** honeycomb edge on slate.
- Text is plain English (`docs/writing-standard.md`). A soft sound plays with it (a page turn for letters, a brass click
  for crafting); both have client settings.

## Where pop-ups replace the text at the bottom or in chat
A rule keeps it from getting noisy: **pop-ups are for news** (something happened, often somewhere else, and you'd want
to know). **Direct feedback to what you just did stays at the bottom** (the Wrench's face, a cooldown, "you need a
Tome of Rebirth"). **Conversations with buttons stay in chat** (a knight's offer with its Accept button).

| Mod | Event | Today | Becomes |
|---|---|---|---|
| Buddies | Bramble delivers a letter | Chat line | Pop-up: "New letter from …" / "Added to your Adventure Book" |
| Buddies | Bramble turns in a quest (done, not done, couldn't find the NPC) | Chat line | Pop-up, with Bramble's words as the small line |
| Buddies | A village thank-you letter arrives | Chat line | Pop-up, with the village's name |
| Buddies | A new Book of Creatures page | Bottom text | Pop-up with the creature's icon |
| Buddies | Leafy learns where something goes | Bottom text | Pop-up with the item's icon |
| Buddies | You choose a path | Chat line | Pop-up in the path's colour, with its badge |
| Buddies | Bounty complete; bounty paid | Chat line | Pop-up |
| Buddies | Your knight falls | Chat line | Pop-up |
| Industry | An Assembler's craft finishes, or stops for missing items | (new) | Pop-up (redesign v2 §9a) |
| Industry | A machine reaches a seasoning step | (new) | Pop-up: "Your press is now Seasoned 2" |
| Industry | A chapter is finished | (new) | Pop-up with the chapter's plaque |
| Mystical Bees | A new bee species bred for the first time; a first cross succeeds | Nothing | Pop-up |

Stays as it is: the Wrench's face text, ability cooldowns and "ready" chimes, the bounty kill counter, the sealed-portal
message, the horn's "can't reach you" line, and every knight conversation with buttons.

## Who sees them
Only the player it's about (owner, 19 Dec 21:33): whoever started the craft, whoever the letter is for, whoever
corrected Leafy, whoever bred the bee. Teammates still share the things themselves (`2026-12-19-teams-design.md`);
the pop-up is personal.

## Settings (client)
- Pop-ups on or off, per mod, with a fallback to the old text when off.
- Sound on or off.
- Duration (3–10 seconds).

## How it's shared
One small shared library (`toasts-lib`, copied into each mod by a sync script, the same way the book engine is), so all
three mods' pop-ups look and behave the same and each mod still works on its own.

## Testing
Unit tests for the queue and the text; a preview strip of every pop-up drawn at true size before anything goes in;
then the owner's PC.
