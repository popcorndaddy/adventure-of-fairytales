"""Journals that belong to one castle city each. They are baked into that city's own chests (loot tables
chests/castle/<city>_journal), so a player only finds them by exploring that city. Pages are filled by book_pages.py."""

CITY_BOOKS = {
'kingsreach': [
('bellringer', 'The Bell-Ringer of Kingsreach', 'Old Tobin Ware', """
Fifty-one years I've rung the bells on the cathedral hill. Weddings, funerals, the King's birthday, the turning of the year. I know every one of them by its voice. Big Agnes, Little Agnes, the Widow, the Lark.

On Midwinter night I was asleep in the tower like always, and the Widow rang.

Nobody was on the rope. I was lying right underneath it. One stroke, low and long, the way we ring it for a death in the royal house, and then the whole town went dark.

In the morning the riders came from Highcairn. The Crown broken. The King fallen on the stair. I sat down on the bell-room floor and couldn't get up for an hour.

Folk ask me how the bell knew. I tell them I don't know. That's a lie. I think the bells in this town have been listening to us so long they've started to grieve the way we do.

I haven't rung the Widow since. I won't, until somebody tells me there's someone to ring it for. I'm hoping they never do.

If you're a stranger reading this, up here among my ropes: ring the Lark for me, once, before you go. It's the happy one. Nobody's rung it in a year.
"""),
('baker_widow', "Pear Street Bakery Accounts", 'Mistress Agathe Lunn', """
Flour, 6 sacks. Salt. Honey from the Brennick hives. Wood for the ovens. Paid.

Owed by the Coyle family: 3 loaves. Owed by the Darrows: 5 loaves. Owed by the widow Pask: forgiven.

(Further down the page:)

My Davey came home from the river quarter with the grey fever in him. He'd gone down to help the healers carry water. Nineteen. He said, Mam, somebody has to.

Owed by Davey Lunn: nothing. Never anything. Not ever.

---

Since Midwinter the hill folk keep coming in through the gate with nothing but what they can carry. The iron thing under the mountains is walking, they say, and the snows are moving on their own.

I'm baking twice what I sell. The rest goes out the back door to anyone who knocks.

The guild master says I'll ruin myself. Let him. Davey went down to the river because somebody had to. Somebody has to now, too.

Owed by everyone who comes to the back door: nothing.
"""),
],
'highspire': [
('astronomer', 'Log of the Summit Observatory', 'Astronomer Imre Saska', """
Clear night. Recorded the positions of the Lantern, the Two Herons, and the Long Road. All as expected. The air up here is so thin and still that the stars do not twinkle. They simply burn.

Midwinter. Clear night.

At eleven bells, the stars low in the east began to go out. Not clouded. Out. One after another, from the horizon up, as if someone were walking toward me pinching candles.

Due east, past the edge of every map I own, there is a faint warm light I have recorded every night for twenty years and never explained. The old texts call it the Far Shore. Tonight, at the stroke of midnight, it flickered, and dimmed, and has not come back to its full brightness since.

I wrote to the College. They asked whether I had been drinking.

Thaw month. The warm light in the east is weaker every week. I have started to think of it as something alive and ill, a long way off, getting colder.

If anyone is going there: take her something warm.
"""),
('mason_letters', 'Letters from the Ledge', 'Joss Penhallow, apprentice mason', """
Dear Mum,

They've put me on the summit stair, cutting new steps into the cliff for the palace. It's four hundred steps and I've done nine. The master says that's very good for a first month. I think he was being nice.

You can see three kingdoms from the top. I've never seen one before.

---

Dear Mum,

Something is wrong in the east. The astronomer comes down from her tower in the mornings looking like she's been crying. The palace folk say the Crown is broken. I don't know what that means for us up here. The master says keep cutting.

---

Dear Mum,

I finished the stair today. All four hundred. I carved a little rabbit on the last step, because there's a rabbit comes up the cliff some nights with a satchel on his back, bold as anything, and stares at me, and goes away again. I like to think he's checking our work.

If the world's ending I'd like it to end with a good stair in it.

Love from your Joss.
"""),
],
'ironhold': [
('garrison_orders', 'Orders of the Day, Ironhold', 'Commander Brannoch Hale', """
1. The moat is to be kept clear of ice. Two men with poles at every hour.

2. No one is to go down into the old workings beneath the keep for any reason. That includes Sergeant Pike, who knows why.

3. Rations are cut by a quarter. I have cut my own by half. Do not argue with the cook about it.

4. The tremors you feel at night are not an earthquake. They are footsteps. The iron giant that the old smiths built under these hills is awake, and it is walking. It has not come for us. It is looking for something. Do not go and help it look.

5. To the man who scratched DESERT OR DIE on the wall of the north stair: I understand. I have thought it too. Come and see me and we will talk, and nobody will know.

6. Morning drill will continue. A garrison that stops drilling stops being a garrison. When the person who can put this right comes past our walls, and I believe somebody will, I want them to find soldiers here. Not a ruin.

7. Prayers at dusk, for the King, who is asleep and cannot pray for himself.
"""),
('recruit_diary', "A Recruit's Diary", 'Tam Orrey, aged sixteen', """
First week at Ironhold. Everything is grey. The stone, the sky, the porridge.

Sergeant Pike says I hold my shield like a tea tray.

There's a man in the stories they tell here, the Shield-Captain from Highcairn. They say he once held the Greywatch pass for three days with forty men. They say he could teach anyone to hold a shield, even a boy who holds it like a tea tray.

I asked Pike if it was true. He went very quiet and said: it was true. Then he said I wasn't to ask about him again.

---

They say the Shield-Captain is the one who broke the Crown. The whole barracks is talking about it.

I don't believe it. Or I do, and I don't want to. I'd made him up in my head as the best man in the kingdom, and now I don't know what to do with him.

Pike found me crying on the wall. He didn't say anything for a long time. Then he said: people who break things can still mend them, Tam. It's the people who never try that are lost.

Then he fixed my grip on the shield.
"""),
],
'grimfang': [
('ferryman', "The Ferryman's Tally", 'Ferryman of the Black Lake', """
Crossings this month: forty-one. Living: twenty-six. Dead: fifteen. Fare for the living, a copper. Fare for the dead, a word of who they were.

The rule of the lake is old. You may cross it in my boat. You may not touch the water. Something in the water listens, and it is always very interested in what you have lost.

A widow crossed today. Halfway over, she leaned out over the side and smiled, as if somebody she loved had called her name from underneath. I pulled her back by the hair. She hit me. Then she wept for the rest of the crossing.

The voice in the water has got louder since Midwinter. It used to whisper only to the grieving. Now it talks to everyone. It promised me my brother back last night.

I didn't answer. I rowed on.

If you are reading this in my boat, stranger, and I am not here: keep your hands inside. Whatever it offers you, it cannot give. It only knows how to take.
"""),
('grimfang_confession', "A Confession Sealed in Black Wax", 'Lord Varric Grimm', """
To whoever breaks this seal: my family built Grimfang. I am the last of them. This is the truth we never told.

Three hundred years ago my ancestor heard a voice under the lake. It promised him a city no army could take, carved from the black rock itself, if he would only open a door for it. He thought he could keep the bargain and cheat the voice. Our family has always thought we were cleverer than we are.

He opened a little door. Not the Crown, never that. Just a crack under the lake. The city rose. And something came up through the crack and has lived in the water ever since, listening.

My ancestors spent three centuries keeping that crack small. We were Maren's secret shame, the one city she could not mend, so she set our family to guard it instead.

Since Midwinter the crack is not small any more.

I have done the only thing a Grimm has ever done well. I have stayed. If you are the one putting the Crown back together, know that the thing you are fighting has been here before, and has lied before, and was beaten before, by a woman with a lantern who would not listen to it.

You can beat it too. Just don't let it talk.
"""),
],
'hollowmere': [
('fisherwife', 'Nets and Weather', 'Maud Gull, fisherwife', """
Wind from the north. Good catch. Tobiah's boots by the door, drying.

Wind from the north. Tobiah signed on with Captain Cornelia's ship, the Merrow's Grace, going up past the charted water. He says she pays better than the herring boats, which is true, and that she keeps her word, which is truer.

Wind from the north. Snow on the lake. Mended the big net.

Wind from the north. Every day the wind from the north. I put a lamp in the window each night so he can see the shore.

---

Tobiah came home today, without the ship. Thinner. Quiet. He said the Captain stayed with the Grace in the ice, singing, and ordered them into the boats.

He sat on the jetty until dark looking north. I sat with him. Neither of us said anything for a very long time.

Then he said: she kept her word, Maud. Four hundred years of Cornelias, keeping one word. And I said, then you'll keep yours to me, and stay home a while.

He has. I'm keeping the lamp lit anyway. For her.
"""),
('skald', 'Verses for the Mead Hall', 'Hrafn the Skald', """
(Scribbled in the margins of a tally book, as if written during a long night of drinking. Some lines are crossed out and written again.)

Raise the horn for the lantern-woman,
who walked out with no blade,
who sat with the giants until they were tired,
and asked for nothing, and stayed.

Raise the horn for the Quiet King,
who carried the twelve while we slept,
who judged our goats and our boundary stones
while the dark at the door was kept.

(The next verse is written three times, each one crossed out:)

Raise the horn for the Captain who
Raise the horn for the man who broke
Raise the horn for the

---

I can't write that one. Not yet. Perhaps when it is finished, and somebody has mended what he broke, I will know what the verse should say.

Until then, drink to the empty bench by the fire. We leave it for whoever is out there carrying the pieces home.
"""),
],
'thornwatch': [
('last_watch', 'The Last Watch of Thornwatch', 'Captain Elsbeth Marrow', """
Day one after Midwinter. Lamps out across the whole town at midnight. Nobody hurt. The people are frightened. I have doubled the watch.

Day six. The graves on the north slope are open. Not dug up. Opened, from underneath.

Day nine. Half the garrison deserted in the night. I don't blame them. I blame whatever is whispering in the cellars, promising every man who's lost someone that they can have them back if they will only go down and listen.

Day twelve. The dead came up the hill tonight. Not angry. They walked in the streets as if they were looking for their houses. Some of them were. My mother walked past the gate. She didn't know me.

Day fifteen. We are leaving. The ones who can walk are going south to Kingsreach. I am staying until the last cart is through the gate.

Last entry. The deserters have come back. They are not themselves any more. Whatever they listened to down in the cellars is wearing them like coats.

To anyone who finds Thornwatch after us: we did not fall because we were weak. We fell because it knew exactly what each of us wanted to hear.

Do not go into the cellars. Do not let it talk.
"""),
('child_note', 'A Note Hidden in a Wall', 'Pip, aged nine', """
(A scrap of paper folded very small and pushed into a crack between two stones.)

To whoever finds this,

My name is Pip. I am nine. We are going to Kingsreach tomorrow in the carts because of the dead people. Mum says it is only for a little while.

I am leaving my best marble here in the wall so I have to come back for it. It is the blue one with the white swirl.

If you find it you can borrow it but you have to put it back.

Also there is a cat called Biscuit who lives in the bakery. She would not get in the cart. Please give her something to eat if you see her. She likes fish but she will eat anything if you say her name nicely.

From Pip.

(Under it, in a different, grown-up hand:)

Pip, it's Mum. I found your note when I came back for the bakery keys. I left it where it was. We'll come back for your marble together, I promise.
"""),
],
}
