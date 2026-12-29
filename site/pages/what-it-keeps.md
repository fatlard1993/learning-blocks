# What it keeps about a child

Learning Blocks keeps a record of what a child has learned, so that it can choose what to ask next. The record stays on the computer that runs the Minecraft world. The mod does not send it anywhere.

This page was written from the mod's code, which [anyone can read](https://github.com/fatlard1993/learning-blocks).

## What it writes down

For each child who has played:

- **What they have learned.** The words they have read, and for each word, letter sound, number and puzzle: how many times they tried it, how many times they were right first time, how many times they missed, and the last five wrong things they built instead.
- **What they mix up.** Which sounds they take for each other, and how often.
- **How long they play.** For each of the last 35 days they played: time in the classroom, rounds played and rounds solved.
- **Notes on their last 20 lessons**, such as a sentence they made for Bob the villager, or that their lessons were finished.
- **Where they are up to**: their stage, prizes, points, plushies and toys, which subjects are on, and any lessons still to do.

While a child is in the classroom, it also holds the things they were carrying and where they were standing, so it can give them back.

It does not ask for a real name, an age, a birthday, a school, an email address or a photograph, and it has nowhere to put them. It does not use a microphone or a camera. It knows a child by their Minecraft account: its name, and the ID number Minecraft gives it. If the account's name is the child's real name, that is the name that shows.

## Where it is

| What | Where |
|------|-------|
| The record of what a child has learned | In the world's own folder, in the child's player file: `players/data`, in a file named with their account's ID. Minecraft keeps their inventory in the same file |
| Which classroom plot is theirs, and the day they last came | In the world's own folder |
| Daily lessons, if you set any: the child's account name and ID, how many lessons, which days, and who they are paired with | `config/learning-blocks/schedules.json` |
| The names of grown-ups you allow in as teachers | `config/learning-blocks/prizes.json` |
| A copy of one child's record, only if you ask for one with `/learn progress <player> export` | `config/learning-blocks/reports` |
| Lines in the game's log, with the account name, such as a prize earned or a word mastered | The `logs` folder |

If the child plays in a world on your own computer, all of that is on your computer. If they play on a server, it is on that server, and in any backups its owner makes.

## Who can see it

- **Whoever runs the world or the server** can see all of it: in the game, and by opening the files.
- **Operators**, the people a server's owner gives commands to, can open any child's progress, words and schedule.
- **A child** can see their own words, sounds and toys. Their screens show what they have learned, and never a count of what they got wrong.
- **Teachers you name** can come into a child's classroom and watch the rounds. They can't open the child's progress unless they are operators too.
- **Other children in the same classroom** see the rounds as they happen, and each other's account names over the prize cubbies. They can't open each other's progress.

## Does anything leave the computer?

The mod has no code for connecting to the internet: no accounts, no analytics, no adverts, no update check. The voice was recorded beforehand and comes with the mod, so nothing a child does is sent to a speech service.

Some things around it do use a network:

- **A server.** If the child plays on a server, what they do in the classroom goes between their computer and that server, as everything in Minecraft does.
- **Minecraft itself** signs in with a Microsoft account and has a telemetry setting of its own, under Options. Learning Blocks has no part in either.
- **Pandorical**, the mod that draws the screens, tells the server the child plays on which mods are in their game. That is a list of mods, not of anything the child did. [Exactly what it sends](https://fatlard1993.github.io/pandorical/mod-menu/#the-mods-screen).
- **Other mods** you add are their own makers' business.

## Deleting it

There is no button that wipes one child's record. `/learn stage <player> 0` starts their reading again from the letters, but keeps the rest.

To remove all of it for one child, close the world or stop the server, and delete the files named with that child's ID from `players/data` in the world's folder. That also deletes everything their character was carrying. Then delete any report in `config/learning-blocks/reports`, and turn off a schedule with `/learn daily <player> off`. Deleting the world deletes every child's record in it. Backups and old logs are separate copies.
