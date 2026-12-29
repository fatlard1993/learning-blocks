# Learning Blocks

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/learning-blocks"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Learning games for young children (about 4 to 7) on an ordinary survival server, each child in a quiet classroom of their own. There are three subjects: **Reading** (letter sounds, words, sentences, big words), **Numbers** (counting, quick looks, comparing and order) and **Logic** (sorting, patterns, odd one out, what's missing, putting things in order). Everything is spoken, so a child who can't read yet can play; the voice, captions and screens are English only.

Children earn prizes to take home, collect plushies and toys by mastering words, and can be given a number of lessons to finish each day before they play.

![A classroom with a wooden floor and a green wall: letter blocks for a, i and n stand in a row behind a dark stone pedestal, with a blank answer tile on the wall above them](screenshots/classroom.jpg)

## Getting started

Children get in from the action menu: press **J** (Pandorical's "Open action menus" key, which can be changed in Controls), or **up on the d-pad** of a controller with [Couch Controls](https://github.com/fatlard1993/couch-controls), then choose **Learning Blocks**, first on the page, and then **Classroom**; or type `/learn`. The Learning Blocks menu also has **Letter sounds**, **My words**, **Silly sentences**, **Toy box** and **Go home**.

## How a round works

On the board is a word with a gap, like `_ a t`, and a picture of the word it wants. On the floor are a few letter tiles. Break a tile, place it in the gap, and press the button: the room sounds out each letter, says the word, and then the word happens: a cat hops out, a hat flies onto your head, the sky turns to night.

- **Everything is spoken**, with big captions. Wrong answers never hurt and never last.
- **A child's things are put aside on the way in** and handed back on the way out. Nothing from the classroom comes home except prizes.
- **A word is mastered** after three clean answers on three different days.
- **Up to six children can share one classroom**, and an operator can set lessons to finish each day before playing.

## Learn more

- [The classroom](docs/classroom.md): the schoolhouse in the village, the room, what is put aside and handed back, going home, how nobody gets stuck, and how a round works.
- [Subjects](docs/subjects.md): Reading's stages and kinds of round, Bob's sentences, and the stages of Numbers and Logic.
- [Progress, plushies and prizes](docs/progress.md): mastery, stages and bands, review, how long it takes, the plushies and toys and the Toybox, and the prize chest.
- [Reading together](docs/reading-together.md): sharing a classroom, taking turns and team-ups, and coming in as a teacher.
- [Screens and commands](docs/commands.md): the screens, the commands open to everyone, and the commands for operators.
- [Daily schedules and lessons](docs/schedules.md): lessons to finish each day, other mods' worlds, weekdays, and a new day starting mid-play.
- [Prize settings](docs/prize-settings.md): what pays, each event and its default, and the prize editor.
- [Settings](docs/settings.md): every setting for rounds, subjects and schedules, and each player's captions.

## For server owners

### Pandorical

Learning Blocks goes on the server, and **[Pandorical](https://github.com/fatlard1993/pandorical) is required there and on every player's client**, along with [Fabric API](https://modrinth.com/mod/fabric-api): the letter tiles, plushies, toys and props are new blocks and items, and a client without Pandorical has no entry for them. Pandorical also brings the pictures, captions, screens and recorded voice from the server, so players need nothing else. The Minecraft and Fabric Loader versions are the ones in `gradle.properties`, and it needs Java 25 or later.

Some mods add to the words where installed: Let's Cook and Poopsmith each bring a word of their own, and Better Ladders, Cloud Kingdoms, Minecart Mania, Village Mail and Pinata change what a word brings. With Chest Utils each reader's prize cubby is painted their colour.

### Offline-mode servers

With `online-mode=false`, the server does not check names. Anyone can join under an operator's name or a child's, and take over their commands, progress, things and prizes. Install an authentication mod (one that makes each player set a password) before children play on such a server.

### Development

Building, testing and the layout of the code are in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
