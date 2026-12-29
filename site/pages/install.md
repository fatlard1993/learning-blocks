# Setting it up

This is for someone who has never put a mod in Minecraft. A mod is a file you add to the game. You need three of them, and a free program that lets the game load them.

## Before you start

- **Minecraft: Java Edition**, on a Windows, Mac or Linux computer. The version on phones, tablets and consoles is a different game (Bedrock), and this does not work there.
- **A Minecraft account for each child.** Progress belongs to the account, so two children sharing one would share one record.
- **A child who can move about in Minecraft**, or a grown-up beside them. They need to walk, look, hold the left mouse button to break a block and right-click to place one.

## What to download

Get each one for the same Minecraft version. Learning Blocks decides which: its page says the version each release is for.

1. [Learning Blocks](https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/learning-blocks).
2. [Pandorical](https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/pandorical), which draws its screens.
3. [Fabric API](https://modrinth.com/mod/fabric-api), which most mods of this kind need.
4. The [Fabric installer](https://fabricmc.net/use/installer/), the program that lets Minecraft load mods.

The three mods are files ending in `.jar`. Don't open them.

## Putting it in

1. Open Minecraft once in the version you need, then close it.
2. Run the Fabric installer. Choose that version, and press **Install**. It adds a Fabric entry to the Minecraft launcher and leaves your ordinary game as it was.
3. Put the three `.jar` files in the `mods` folder inside Minecraft's own folder. Make the `mods` folder if there isn't one.
   - Windows: press the Windows key and R, type `%appdata%\.minecraft` and press Enter.
   - Mac: in Finder, choose **Go**, then **Go to Folder**, and type `~/Library/Application Support/minecraft`.
   - Linux: `~/.minecraft`.
4. In the Minecraft launcher, choose the Fabric entry and press **Play**. There is now a **Mods** button on the title screen. That is how you know it worked.

## A world to play in

Choose **Singleplayer**, then **Create New World**. Two settings are worth choosing:

- **Difficulty: Peaceful**, so there are no monsters outside the classroom either.
- **Allow Commands: On**, if you want to see progress and set daily lessons. In a world of their own the child then has the same commands you do.

## The first lesson

![The menu, five square buttons under the word Menus. The mouse is on the first, a letter block, and its name shows: Learning Blocks.](../pictures/menu.jpg)

1. In the world, press **J**. A menu opens.
2. Choose **Learning Blocks**, then **Classroom**. Or press **T**, type `/learn` and press Enter.
3. The room speaks, so turn the sound on.
4. To go home, walk into the portal behind you.

A new child starts with letter sounds. If yours already reads, you can start them further on: `/learn stage <player> 1` starts at short words, with the child's account name in place of `<player>`. [Every stage](../../docs/subjects.md).

## If the child plays on a server

The person who runs the server puts Learning Blocks on it. The child's own computer needs only Fabric, Fabric API and Pandorical. [Pandorical's own page](https://fatlard1993.github.io/pandorical/install/) goes through it.

## If it does not work

- **There is no Mods button.** The game was started without Fabric, or the files are in another folder. Check the launcher says Fabric.
- **The game stops and names a mod.** A file is missing, or is for another Minecraft version. The message says which.
- **Nothing is said out loud.** Check the computer's sound, and the volumes in Minecraft's options under **Music & Sounds**.

## Taking it out

Delete the files from the `mods` folder. The world stays. If a child has been playing on it, read [what is kept](what-it-keeps.md#deleting-it) first.
