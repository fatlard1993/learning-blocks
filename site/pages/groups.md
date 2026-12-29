# A class or a club

For several children you need a server: one computer that runs the world, which the others join. Someone has to set it up and look after it, and that person can read [every child's record](what-it-keeps.md#who-can-see-it). Each child needs a computer with Minecraft: Java Edition and an account of their own.

## One room each, or one together

![Two players stand before one board, which shows a cat and a word with its first and last letters missing. Three banners, one for each child in the room, hang beside a chest.](../pictures/together.jpg)

Every child has a classroom of their own, and any number of them can be in use at once. Up to six children can also share one: they take turns, and sometimes two of them build a word between them. Each works at their own stage. [Reading together](../../docs/reading-together.md).

`/learn pair <a> <b>` puts two children in one room.

## Coming in as a teacher

`/learn teach <child>` takes a grown-up into a child's room. They stand at the back, and what they click only points, so they can't answer for the child. An operator can do this, and so can anyone you name in `teachers` in `config/learning-blocks/prizes.json`. A named teacher gets no other commands, and can't open a child's progress.

```json
"teachers": ["TeacherAccountName"]
```

It goes inside `puzzles`, where the file already has an empty list. `/learn reload` reads the file again.

## Setting up the server

<!-- README: Pandorical -->

Set `white-list=true` in `server.properties` and add each account with `/whitelist add <name>`, so only the children you expect can join.

### If the server does not check accounts

<!-- README: Offline-mode servers -->
