"""Apollo's notes: the route, the rewards and the pages. Shared by the book, the advancements and the boss script."""

# (page id, boss display name, entity ids, reward item)
ROUTE = [
    ('p01', 'the Ferrous Wroughtnaut', ['mowziesmobs:ferrous_wroughtnaut'], 'endrem:lost_eye'),
    ('p02', 'the Frostmaw', ['mowziesmobs:frostmaw'], 'endrem:cold_eye'),
    ('p03', 'Umvuthi', ['mowziesmobs:umvuthi'], 'endrem:rogue_eye'),
    ('p04', 'Sir Pumpkinhead', ['born_in_chaos_v1:sir_pumpkinhead', 'born_in_chaos_v1:sir_pumpkinhead_without_horse'], 'endrem:witch_eye'),
    ('p05', 'the Dead King', ['irons_spellbooks:dead_king'], 'endrem:undead_eye'),
    ('p06', 'Captain Cornelia', ['aquamirae:captain_cornelia'], 'endrem:black_eye'),
    ('p07', 'the Twilight Lich', ['twilightforest:lich'], 'endrem:magical_eye'),
    ('p08', 'the Night Lich', ['bosses_of_mass_destruction:lich'], 'endrem:evil_eye'),
    ('p09', 'the Sandworm', ['block_factorys_bosses:sandworm'], 'endrem:exotic_eye'),
    ('p10', 'the Ancient Remnant', ['cataclysm:ancient_remnant'], 'endrem:old_eye'),
    ('p11', 'the Leviathan', ['cataclysm:the_leviathan'], 'endrem:guardian_eye'),
    ('p12', 'the Netherite Monstrosity', ['cataclysm:netherite_monstrosity'], 'endrem:nether_eye'),
    ('p13', 'the Underworld Knight', ['block_factorys_bosses:underworld_knight'], 'kubejs:crown_band'),
    ('p14', 'the Void Blossom', ['bosses_of_mass_destruction:void_blossom'], 'kubejs:crown_jewel'),
    ('p15', 'the Wither', ['minecraft:wither'], 'kubejs:crown_crest'),
    ('p16', 'the Harbinger', ['cataclysm:the_harbinger'], 'kubejs:crown_setting'),
    ('p17', 'the Ender Dragon', ['minecraft:ender_dragon'], 'kubejs:dragons_heart'),
]

# other big fights whose loot is shared the same way (no page, no eye)
OTHER_BOSSES = [
    'cataclysm:ignis', 'cataclysm:ender_guardian', 'cataclysm:maledictus',
    'bosses_of_mass_destruction:gauntlet', 'bosses_of_mass_destruction:obsidilith',
    'block_factorys_bosses:kraken', 'aquamirae:maze_mother',
    'born_in_chaos_v1:lord_pumpkinhead',
    'soulsweapons:moonknight', 'soulsweapons:frost_giant', 'soulsweapons:draugr_boss',
    'soulsweapons:chaos_monarch', 'soulsweapons:accursed_lord_boss',
    'twilightforest:naga', 'twilightforest:minoshroom', 'twilightforest:knight_phantom', 'twilightforest:hydra',
    'twilightforest:ur_ghast', 'twilightforest:alpha_yeti', 'twilightforest:snow_queen',
    'iceandfire:fire_dragon', 'iceandfire:ice_dragon', 'iceandfire:lightning_dragon',
    'iceandfire:sea_serpent', 'iceandfire:myrmex_queen', 'iceandfire:cyclops', 'iceandfire:hydra',
    'aether:slider', 'aether:valkyrie_queen', 'aether:sun_spirit',
    'minecraft:warden', 'minecraft:elder_guardian',
]

# (page id, title, text). 'start' is always readable, 'night' unlocks after the first night,
# pNN unlocks when that boss dies.
#
# The story, for whoever edits this next (none of it is spelled out to the player until the end):
#   Elderwyn was kept at peace for four hundred years by the Hearthcrown, which Queen Maren the Mender made by
#   winning a sleeping-oath from each of the twelve great powers of the wild; each gave her an eye as its pledge.
#   The End's dragon gave the ember of her heart to bind them. On Midwinter night the Crown was broken in the
#   royal vault. The eyes flew home and their keepers woke; the King fell into a sleep no one could break.
#   The one who broke it was Corvin Ashby, Shield-Captain, Apollo Thorne's oldest friend. His wife Elena and his
#   daughter Wren died in the grey fever while he was away at the frontier on the King's errand. In his grief
#   something under the bottom of the world, the Hollow, promised him it could give them back if the Crown were
#   gone. It lied. Breaking the Crown burned the memory out of him.
#   Apollo found him on the road weeks later, not knowing his own name, and couldn't decide whether to hate him
#   or save him. He put a sword in his hand, left him this book, and went ahead. The player is Corvin.
#   The Hollow tore Apollo's route out of the book and gave the pages to its creatures; Bramble, Apollo's rabbit,
#   brings each one back. The last page, after the Dragon, is the King's own hand.
PAGES = [
('start', "To Whoever Wakes", """
You woke on the roadside with this book on your chest and a sword in your hand, and you don't know your own name. I know. I'm the one who left you there.

My name is Apollo Thorne. I drew maps for the King of Elderwyn, back when there was a King awake to draw them for. I'm not a brave man and I'm not much of a fighter, which is why the sword is yours and not mine.

I couldn't stay. Something is hunting this book, and it would have found us both. I left you food in your pack, and enough of a head start that you might live long enough to read this.

The front of the book is what I know about staying alive out here. I wrote it for travellers, back when the roads were safe enough to have travellers. The back is my notes on the Crown, or what's left of them.

Read the front first. Then go carefully.

$(o)Don't trust anything that speaks to you from underground.$()
"""),
('night', "What's Left", """
You lived through the night. Good. I hoped you would.

You'll have noticed that most of my notes are gone. Torn out at the stitching, every page that said where to go next.

I didn't do that. There is something under the bottom of the world, and I have started calling it the Hollow, because that is what it sounds like when it talks. It knew I was following the trail of the Crown. It came for my notes on a night I was too tired to keep watch, and it handed the pages out, one to each of the things out there big enough to keep them safe.

So that's the road now. Find them. Beat them. Take back what's mine.

You won't have to dig the pages out of whatever's left of them. My courier will bring each one to you. His name is Bramble. He's a rabbit with more nerve than sense and a satchel bigger than he is, and he can find anyone, anywhere, which is more than I can say for myself. Listen for his horn. Take the page, thank him, and please don't chase him. He bites.

The first one shouldn't kill you. There is an iron giant asleep in a chamber under the hills. The old smiths built it to guard their deepest seam, and when the world went quiet it went quiet too. Its armor turns every blade except at the back, and only just after it swings.

$(o)Miners say the Ferrous Wroughtnaut has woken in its iron chamber deep under the Overworld, with the Lost Eye burning in its chest.$()
"""),
('p01', 'Under the Hills', """
You got it back. I can tell, because you're reading this.

I should tell you what the eyes are, because you'll be collecting a great many of them.

Four hundred years ago the world belonged to the great beasts, and people lived in the cracks between them. Then a woman named Maren walked out of the last walled town with a lantern and no sword and went to the twelve oldest powers in the land, one after another. Nobody knows what she said to them. Whatever it was, each of them agreed to sleep, and each gave her an eye as its promise. She set the twelve into a crown and wore it home, and the beasts slept, and the walls came down.

The giant under the hills was the first she ever asked. The smiths made it to keep thieves out. Maren asked it to keep everyone out, forever, and it said yes.

The next was harder. Up where the snow never melts there's a beast as big as a house. When it gave Maren its eye, it did so with its fist closed around it, and it has never opened that fist since.

$(o)Trappers say the Frostmaw sleeps out in the open snow with the Cold Eye clenched in one fist. Taking it wakes him.$()
"""),
('p02', 'The Snowfields', """
Sorry about the writing. My hands were shaking, and only partly from the cold.

The captain of the King's guard had a daughter who loved the snow. Wren. She was six the year I taught her to draw a map of her own garden, and she drew the pear tree three times bigger than the house, because that's how big it was to her. Every winter she'd beg to be taken up to the high fields to see the drifts, and her father would say next year, next year, because the captain of the King's guard never has a winter free.

I don't know why I'm telling you this. Maybe because no one else is left to tell.

Somewhere warmer, where the grass goes yellow and the trees grow flat on top, there's a people who wear the faces of birds. Maren's third oath was made with their god. They still sing about it. The song says the Sunbird gave her his eye because she was the first who ever came to his grove and didn't ask him for anything at all.

$(o)Anyone who has crossed the savanna has heard of Umvuthi, the Sunbird, who sits his throne in a ring of masked dancers and keeps the Rogue Eye.$()
"""),
('p03', 'The Grove', """
Three.

I keep thinking about the King. Aurelian. People called him the Quiet King, and they didn't mean it kindly at first. He never went to war. He never built anything taller than his father had. He spent his days listening to petitions from farmers about fences and goats.

What nobody saw was what the Crown cost him. It isn't just a crown. Twelve sleeping powers lean on whoever wears it, all of them dreaming, all the time. He told me once that on bad nights he could feel the giant under the hills turn over in its sleep, and the Frostmaw's fist tighten, and the Sunbird's grove breathing in and out. He wore that for thirty years so that farmers could argue about goats.

When the Crown broke, he fell down where he stood, and he hasn't woken since.

The next one is the strangest thing in this book. Somebody leaves rings of candles around a rotten pumpkin, out in the middle of nowhere. Nobody admits to lighting them. Break the pumpkin and a rider comes out of it, laughing. They say he was a harvest knight once, sworn to guard the autumn roads, and the Hollow found him first.

$(o)Sir Pumpkinhead rides with the Witch Eye. His candle shrines turn up all over the Overworld, and they're easiest to spot at night. Kill the horse first if you can.$()
"""),
('p04', 'The Pumpkin Rider', """
I hope he stopped laughing at the end.

I have to write the next part down while I still can.

Two winters before the Crown broke, a fever came up the river. People called it the grey fever, for the colour it turned you. It went through Highcairn in a month. The King sent his healers into the poor quarter first, before the palace, before his own household, and I loved him for it. So did everyone, then.

The captain was away. The King had sent him to hold the Greywatch pass against raiders, and he'd held it, too. The letters from home stopped coming in the third week. He didn't know why until I rode up the pass myself to tell him.

Elena first. Then Wren, two days after.

I have never seen a man go so still. He didn't weep. He thanked me for coming, and asked whether she'd been frightened, and I lied and said no.

Under the ground there are catacombs, older than the kingdom. The dead down there don't stay down. There's a king on a throne at the heart of them, and he was crowned before Maren was born. I went down once to map them. I came back up a lot faster than I went in.

$(o)Gravediggers mutter that the Dead King guards the Undead Eye, deep in the Catacombs. A Wayward Compass knows the way.$()
"""),
('p05', 'The Catacombs', """
You came back up. I'm glad. Most don't.

After the fever, the captain stopped coming to supper. Then he stopped answering my letters. I told myself it was grief and grief needs room, and I gave him room, and that was the worst mistake I've ever made.

He'd stand his watch at the vault door every night, though it wasn't his watch any more. The guards thought it was devotion. I think now he was listening. I think something was already talking to him through the stones.

Go out past the last of the land, to where the deep sea freezes into a maze. There are ships stuck in the ice there, with their sails still up. Maren's sixth oath was the only one ever given by a person and not a beast: a pirate queen named Cornelia, who swore that no ship of hers would ever raid the coast while a Crown sat in Highcairn. She kept that oath for the rest of her life, and the story goes that she's keeping it still.

Take a Shell Horn from one of her captains and blow it near open water inside the maze. Something answers.

$(o)Sailors won't say Captain Cornelia's name aloud, but they'll tell you she went down with the Black Eye still around her neck. Her ghost haunts the Ice Maze, out over the frozen deep.$()
"""),
('p06', 'The Frozen Sea', """
She kept her word for four hundred years, and when the Crown broke she was the only one of the twelve who didn't wake up angry. Just tired. I hope you were gentle with her.

That's six. Halfway.

I'd like to tell you I'm doing this for the kingdom. Some days I am. Most days I'm doing it because Bramble would never forgive me if I quit, and because there is a little girl's drawing of a pear tree folded in the back of my coat, and I made a promise to her father once that I am still trying to keep.

The next one I only know secondhand, so bear with me. There's a forest where it is always dusk, and you get there through a small pool ringed with flowers if you throw a diamond in. The dusk there isn't natural. Maren's seventh oath was with a sorcerer who had lived so long he'd forgotten how to die, and she asked him to forget the waking world as well. He built a tower and sealed himself inside it, and the forest grew up around his sleep.

The tower won't open until you've beaten the great snake that coils at its foot.

$(o)The Twilight Lich hoards the Magical Eye at the top of his tower in the Twilight Forest. Beat the Naga first, or the door stays shut.$()
"""),
('p07', 'The Dusk Forest', """
I heard it in that forest. The Hollow.

Not with my ears. It's more like remembering something you never heard. It said my name, and then it said: you could have them all back, you know. Everyone you ever lost. It only wants one small thing.

I didn't answer. I walked out of the trees and I was sick in the flowers, and then I sat there until the light came back.

That's how it does it. It doesn't threaten. It offers. It finds the softest place in you and it presses, gently, and it waits. I have lost my parents and a sister and a great many friends, and it still almost worked on me. Think what it could do to a man who had lost everything at once.

There's another lich, and he has nothing to do with that forest. He serves the Hollow and he isn't ashamed of it. He lives up in the cold in a tower of black stone. The restless dead out here sometimes drop a little star of soul-light. Throw it and it drifts toward his tower. Put four on the altars inside, and he'll come down to meet you.

$(o)Whispers say the Night Lich keeps the Evil Eye, in his tower out in the cold biomes.$()
"""),
('p08', 'The Cold Tower', """
That one won't be missed.

He kept a journal, the lich. I found pieces of it, before. He wrote that the Hollow had tried for four hundred years to get past the Crown and never could, because it couldn't touch the Crown itself. It needed hands. Living hands, belonging to someone who could walk into the vault without being stopped.

It needed someone the guards trusted. Someone grieving.

I'm going to stop writing about that for now.

The desert has a worm in it. Maren's ninth oath. It moves under the sand like a ship under water and comes up only when it has found you, and it has never once failed to find anyone. Bramble refuses to go within a mile of the dunes, and frankly I've learned to listen to Bramble.

Stand still, wait for it to surface, then hit it as hard as you can.

$(o)Caravan drivers say the Sandworm swallowed the Exotic Eye. It hunts beneath the desert, and it can feel your footsteps.$()
"""),
('p09', 'The Worm', """
Nine.

I'm writing this by a fire made of dried cactus, which burns badly and smells worse. Bramble is asleep on my boot. He snores. I've never told anyone that and you mustn't either.

There's a pyramid in the desert that isn't like the others. The locals won't go near it. It wasn't built by Maren's people. It belongs to the kings who ruled the sand before her, and who tried to make their own bargain with the old powers by force instead of by asking. The thing they woke is still in there. It sleeps on the tenth eye like a dragon on gold, and it will only wake for one thing: the Necklace of the Desert, the old kings' own seal, laid on its altar.

I'd rather it stayed asleep. But you need what it's lying on.

$(o)The Ancient Remnant sleeps on the Old Eye, inside the Cursed Pyramid out in the desert.$()
"""),
('p10', 'Cursed Pyramid', """
You're getting good at this. I don't know whether to be proud or afraid.

I have to write down Midwinter. I've put it off ten pages.

It was the longest night of the year, and the palace was full of candles. I was up late in the map room, finishing the King's new survey of the coast, and around midnight the candles all went out at once. Not blown out. Just out, like a held breath.

I went down to the vault. The door was open and the guards were asleep on their feet, the way people sleep in the Hollow's presence. The Crown was on the floor in four pieces, and the twelve eyes were gone, already flying home to whatever had given them. The King was lying on the stair. And there was a cloak, red and grey, caught on the latch of the vault door.

I knew that cloak. I'd sewn the patch on its shoulder myself, years ago, after a bad fall from a horse.

I can't write the name yet.

There's a city under the sea. Whole streets of it, sunk when the old beasts were young. Maren's eleventh oath was made at its bottom, with the Leviathan. Bring something to breathe with, and don't fight it in open water if you can help it.

$(o)The few divers who came back talk of the Leviathan and the Guardian Eye it carries, down in the Sunken City under the ocean.$()
"""),
('p11', 'The Sunken City', """
The last eye is in the Nether.

Maren's twelfth oath was the hardest, and the songs say she nearly didn't come back from it. Deep in the Nether there's a forge built to burn souls instead of coal, and something made of netherite still works it, alone, hammering at nothing. It gave her its eye because she told it the truth: that nothing it made would ever be enough, and that it could stop.

It woke up when the Crown broke. It went straight back to the forge.

You'll want to stop for a moment after this one. Count the eyes in your pack. Hold them. Each of those was a promise, and you've carried every one of them back on foot.

$(o)The Netherite Monstrosity still works the Soul Forge, with the Nether Eye close at hand, somewhere deep in the Nether.$()
"""),
('p12', 'Twelve', """
Twelve. Enough to open the way, if you can find the old stronghold and the portal at its heart.

But don't go through yet. You need to know what's on the other side, and what isn't.

The eyes were the Crown's power. They were never the Crown. When it broke, it broke into four pieces, and the Hollow gave each piece to something it trusted to keep it. Go through that portal now and there's nothing waiting for you but a dragon, and you'll have no reason to fight her.

The first piece is the band. Plain gold, the base the rest was built on. Maren had it hammered from her mother's wedding ring.

There's a black fortress hidden in the Nether, and a knight lives in it. He was a man once. He swore an oath to serve the strongest thing that would have him, and the Hollow was the strongest thing that would have him, and he has served it so long there's nothing left of him but the armor and the oath.

I've thought a great deal about that knight. About what it means to keep a promise to the wrong master.

$(o)Every scout who went after the Band of the Crown came back saying the same thing: the Underworld Knight has it, in his black fortress in the Nether.$()
"""),
('p13', 'The Black Fortress', """
That's the band. The rest was built on it.

The Hollow told him it could give them back. Elena and Wren. That's what it promised, I'm sure of it now. All he had to do was open a door, and take off a crown that was never his, and set it down on the floor.

I don't think he even meant to break it. I think he meant to bargain. You can't bargain with something that has no bottom.

The jewel is somewhere much worse. At the very bottom of the world there are caves hardly anyone finds, lit by pale lilies that grow out of nothing. Something blooms down there. I think it is the closest the Hollow has ever come to having a body: a flower the size of a house, with the Crown's own jewel tangled in its roots.

Don't listen to it while you fight. Whatever it says to you, it will sound like something you want to hear.

$(o)The Jewel of the Crown is tangled in the Void Blossom, in rare caves at the very bottom of the Overworld. Void lilies point the way.$()
"""),
('p14', 'Bottom of the World', """
The jewel. I'd forgotten how it catches the light. Maren's lantern-glass, the songs say, from the lantern she carried to every one of the twelve.

I have a confession, and I'm going to make it to you because I can't make it to anyone else.

A month before Midwinter, the captain came to my map room for the first time since the fever. He looked better. He smiled. He said he'd been thinking about the King's safety and wanted to know every way in and out of the vault, every passage, every door, so he could guard them properly. And I was so glad to have my friend back that I drew him the map myself, that same night, by candlelight, and I signed it.

I've drawn a thousand maps. That is the only one I would unmake.

The next piece is inside the Wither. Three skulls and four blocks of soul sand. The Hollow put the crest in the one thing nobody in their right mind would ever build. I never had the nerve. If you do, do it far from home, and far from anyone you love.

$(o)Nobody whispers about this one. Nobody's fool enough to build it. The Crest of the Crown is inside the Wither, wherever you dare to raise it.$()
"""),
('p15', 'The Wither', """
That's the crest. The King's mark, a lantern over a closed door. Maren chose it. The door is closed, she said, so that everyone outside can sleep.

The star it dropped isn't just a trophy. Under the ground there's a factory older than any kingdom, full of machines that stopped before anyone alive was born. One of them still dreams. A Nether Star is the only thing that will wake it, and the Hollow knew that when it hid the last piece in its belly. Be quick when it wakes. It has been waiting a very long time to be useful again.

$(o)The Setting of the Crown is with the Harbinger, switched off in a factory buried in the Overworld's caves.$()
"""),
('p16', 'The Machine', """
That's all four.

Cor.

It's you. You know that by now, don't you. You must have known for a while.

I found you on the north road in the spring, sitting in the ditch, looking at your own hands like they belonged to a stranger. Breaking the Crown had burned the memory clean out of you. You didn't know me. You didn't know Elena or Wren. You asked me, very politely, whether I knew what your name was.

I stood over you for a long time, with your own sword in my hand. I want you to know that. I thought about it.

And then I thought about Wren, drawing that pear tree three times bigger than the house. I thought about who taught me to hold a sword without dropping it, and who carried me down off Greywatch with a broken leg, and who sat up with me every night the winter my sister died. I couldn't find the man who broke the Crown anywhere in that ditch. I only found my friend.

So I put the sword in your hand and the book on your chest, and I walked on ahead so I couldn't change my mind.

The pieces won't hold together on their own. They need something to bind them: a heart that has never gone cold. There was only ever one of those. Maren borrowed the ember of it from the dragon who keeps the far shore of the world, and when the Crown broke, the dragon took it back, and the Hollow has been whispering to her ever since. She isn't your enemy. She's just been alone with it for too long.

Put the eyes in the frame and go through. Bring every piece together and make it whole.

And then come home, Cor. I'll be waiting where you'd expect.

$(o)The last thing you need is still beating inside the Ender Dragon, in the End.$()
"""),
('p17', 'Bring It Home', """
The last page was blank when you found this book. It isn't now.

In different ink, in a hand you don't recognise, and then you do:

$(o)Corvin.

I woke this morning for the first time in a year, with the Crown on the pillow beside me, warm. Apollo tells me who carried it there. He tells me the rest, too.

I sent you to Greywatch. I chose the pass over your family, the way a king must, and I would choose the same again, and I will be sorry for it every day I live. Some debts cannot be paid. They can only be carried together.

Elena and Wren are buried under the pear tree by the east gate. Apollo has kept the grass cut. He says you'll know the way.

The roads are safe again. Come home.

— A.$()
"""),
]

# The Chronicle of Elderwyn: history chapters in the Adventure Book, readable from the start.
# Written as the court's own record, copied out by Apollo. They never name the thief.
CHRONICLE = [
('long_dark', 'Before the Crown', 'minecraft:dead_bush', """
Before the kingdom there was no kingdom. There were twelve great powers, and the land belonged to them, and people lived in whatever corners they were not using.

The iron giant held the hills, and no one mined. The Frostmaw held the north, and no one wintered there. Something moved under the desert, something under the sea, something in a tower at the edge of the dusk. They were not cruel, most of them. They were simply large, and people were simply small, and when two such things share a world the small one learns to keep very quiet.

The old books call it the Long Dark. Not because the sun had gone, but because no one dared to light a fire where it could be seen.

Most of the towns were walled. The walls did not help. They were built, the chroniclers say, so that people would have something to do with their hands while they waited.
"""),
('maren', 'Maren the Mender', 'minecraft:lantern', """
She was a mender of nets, of pots, of anything broken, in a walled town called Highcairn. That is all anyone knows of her life before.

In the spring of the first year she took a lantern and walked out of the gate, and she did not take a sword. She went to the giant under the hills first. She was gone a month. When she came back she had an eye of iron in her apron pocket, and she would not say what she had promised for it.

Over eleven years she walked to all twelve. She came back each time a little greyer and a little quieter, with a new eye, and the great powers one by one lay down and slept.

When she had twelve, she set them in a circlet hammered from her mother's ring, with her lantern-glass at the front, and put it on, and the town's walls came down the following summer because no one could see the use of them any more.

She never called herself queen. Her grandchildren did.
"""),
('far_shore', 'The Far Shore', 'minecraft:dragon_egg', """
The Crown would not hold. Twelve sleeping powers pulled at it from twelve directions, and for a season it cracked and was mended and cracked again, and Maren grew ill under the weight.

The chronicles say she made one last journey, through a door at the bottom of the oldest ruin in the land, to the far shore of the world, where a dragon keeps watch over the dark beyond everything.

What passed between them is not written. Only that the dragon gave Maren the ember of her own heart, so that the Crown should have something warm at its centre to hold it together, and that in return the door to the far shore was closed behind her, and sealed with twelve locks, one for each eye.

The dragon has been alone on the far shore ever since. The songs say she does not mind. The songs were written by people who have never been alone.
"""),
('quiet_king', 'The Quiet King', 'minecraft:golden_helmet', """
Aurelian, nineteenth to wear the Hearthcrown, was crowned at twenty-two and was called the Quiet King within a year.

He fought no wars. He built no towers. He held court every morning in a plain room with a long table, and heard petitions about boundary stones and lost goats and whose bees had swarmed into whose orchard, and gave judgements so fair that people began to bring their quarrels to Highcairn from three provinces away just to hear him rule.

He wore the Crown every day, though it was heavy, because his grandmother had taught him that a crown in a vault is a crown no one is carrying. Those close to him said he slept badly. He never said why.

The kingdom was happier under him than at any time in its history. It is the nature of such times that nobody notices them until they end.
"""),
('grey_winter', 'The Grey Winter', 'minecraft:gray_dye', """
In the twenty-eighth year of Aurelian a fever came up the river from the south. It was called the grey fever, for the colour of the skin of those who had it, and there was no cure for it.

The King sent every healer in Highcairn into the river quarter, where it was worst, and kept none back for the palace. The quarter lost one in five. The palace lost one in three.

Among the dead of that winter were Elena Ashby, wife of the Shield-Captain, and their daughter Wren, aged eight. The Captain was not in the city. He had been sent by the King's order to hold the Greywatch pass against raiders, and he held it.

The pass was never taken. The raiders went home. The chroniclers record this as a victory, and it was.
"""),
('midwinter', 'Midwinter', 'minecraft:candle', """
On Midwinter night in the thirtieth year of Aurelian, every candle in the palace went out at the same moment, a little after midnight.

The vault guards were found standing at their posts, asleep, and could not be woken until dawn. The vault door was open. The Hearthcrown lay on the floor in four pieces, and its twelve eyes were gone. The King was found on the vault stair, breathing, and has not woken since.

Within the week, word came from every corner of the land: the giant under the hills had been heard. The Frostmaw had been seen walking. Ships had gone missing in the north ice.

The Shield-Captain, Corvin Ashby, was not at his post and has not been found. He is presumed lost in the confusion of that night.

The royal cartographer, Apollo Thorne, left Highcairn in the spring, saying only that someone ought to go and look. He has not returned.
"""),
]
