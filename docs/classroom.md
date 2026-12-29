# The classroom

**A schoolhouse in the village.** With [Village Builder](https://github.com/fatlard1993/village-builder) installed, a growing village may build a schoolhouse, one at most: a one-room school in the village's own style (plains, taiga, snowy, savanna or desert), with seats in rows facing a green board, bookshelves in the back corners, and the teacher's lectern holding the **Class Register**. Click the register and it asks whether to go to the classroom; **Go to the classroom** goes in exactly as `/learn` does, things put aside and handed back on the way out. A lectern built by hand is only a lectern. The schoolhouse's lectern is a librarian's job site, so the village gets a teacher too.

![Inside a plains village's schoolhouse: the teacher behind the lectern with the class register open on it, a green board on the back wall between bookshelves, lanterns overhead, and the village's children at the desks facing the board](../screenshots/schoolhouse.jpg)

Each child gets a small room of their own with a green chalkboard, open to the sky, far from everyone else's. Nothing in it can get hurt and nobody gets hungry. The only blocks that break are letter tiles, and nothing a word puts in the room can be opened, slept in or taken. Step off the edge and you're back on the floor.

Your things (what's on the pointer and in the crafting grid too), health and hunger, the slots other mods add to the inventory ([Map++](https://github.com/fatlard1993/map-plus-plus)'s map and compass), experience, game mode and potion effects are put aside on the way in and handed back on the way out, exactly as they were. Nothing from the classroom comes home except prizes.

To go home, walk into the portal behind you, or press **Go home** on the action menu (`/learn leave`). While a child still has lessons to do, the portal is dark with the number left over it; when the last is done it lights up. `/tp` and other mods' teleports won't take anybody into the classroom. Out of it, a child free to go is asked whether to leave the classroom and go there; one still kept for lessons stays, and the teleport is refused.

Nobody gets stuck. A child free to go who has tried to leave three times in thirty seconds and is still there ten seconds later is sent home anyway, and the server log says `STUCK:` with what the room was doing. A child kept for lessons in a room that has had nothing to ask for ten seconds has the lessons let go, with the same `STUCK:` line.

## How a round works

On the board is a word with a gap, like `_ a t`, and a picture of the word it wants (click it to hear the word again). On the floor are a few letter tiles.

- **Break a tile** (hold left-click) and it goes straight into your hand. A tile you were already holding flies back to its place.
- **Place it in the gap**: right-click the underscore with the tile in your hand. A tile set down anywhere else flies back to its place.
- **Press the button** and the room sounds out each letter, lighting its tile, says the word, and then the word happens: a cat hops out, a hat flies onto your head, the sky turns to night.

Every tile says its sound when touched. The other tiles make real words too, and they happen as well, only sillier: build hat when the room asked for cat and a hat bonks you on the head. Wrong answers never hurt and never last. Everything a word brings stays in the classroom.

Everything the room says is spoken, with big captions that light up each word as it is said. Nothing the room says goes to chat; asking to join someone, and notices about daily lessons, do.
