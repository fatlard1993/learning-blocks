# Screens and commands

## Screens

The **Letter sounds** and **My words** buttons on the action menu open one screen, from anywhere, with tabs for letters, two-letter sounds, vowels, tricky words, the Toybox, every word read, and numbers and logic. Click anything to hear it. Operators also get every recorded phrase, and can open the screen on another player.

## Commands

Open to everyone:

| Command | Does |
|---------|------|
| `/learn` | Go to your classroom |
| `/learn leave` | Come home (waits while lessons are left) |
| `/learn sounds`, `/learn vowels`, `/learn words` | The letter sounds, the vowels, and the words you've read |
| `/learn toybox` (or `/learn plushies`) | Your plushies and toys |
| `/learn silly` | Silly sentences with Bob, from stage 5; again to go back to reading |
| `/learn join <player>` | Ask to learn with someone |
| `/learn accept <player>`, `/learn decline <player>` | Answer a join request |

### Commands for operators

Operators only (`/learn teach` also for names in `teachers`):

| Command | Does |
|---------|------|
| `/learn teach <child>` | Join a child's classroom as a teacher |
| `/learn send <player> [lessons]` | Send a player to the classroom, optionally locked in for that many lessons. Operators are kept in only by a schedule of their own |
| `/learn lessons <player>`, `/learn release <player>` | How many lessons are left; clear them |
| `/learn home <player>` | Send a child home now, past lessons, schedule and lock. Clears that visit's lessons but not the daily schedule |
| `/learn daily <player> [n\|off]` | Show or set a daily schedule |
| `/learn daily <player> <weekday> <n>` | A different count on one weekday |
| `/learn daily <player> <n> reading <n> numbers <n> logic <n>` | Some of each subject; a subject left out isn't asked for |
| `/learn daily <reader> with <other\|nobody>` | Pair two readers for their daily lessons |
| `/learn pair <a> <b>`, `/learn unpair <player>` | Put two readers in one room, or part them |
| `/learn subjects <player> [reading on\|off\|default] [numbers ...] [logic ...]` | Show or set a child's subjects; `default` follows the server setting |
| `/learn stage <player> [n]` | Show or set a reader's stage: `0` (letters), `1` (start over), a band such as `1b`, or a Numbers band `N0a` to `N4b` or Logic band `L0a` to `L3b`. Everything from there up is learned again; what it paid stays paid |
| `/learn progress <player> [export]` | A reader's progress screen; `export` writes it to `config/learning-blocks/reports/<uuid>-<player>.json` |
| `/learn words all`, `/learn words <player>`, `/learn phrases` | Every word, someone else's words, every recorded phrase |
| `/learn give <player> <thing>` | Give a child another copy of a plushie or toy they have already earned |
| `/learn try [kind] [word]` | Play any kind of Reading round now as practice; nothing counts. Kinds: letters, case, early, first, last, middle, whole, chunk, readit, scene, phrase, tricky, plural, teamup (or together), fixit, bob, whatswrong, prep, sentence. With no kind, a screen of buttons |
| `/learn try numbers [kind [target]]`, `/learn try logic [kind [target]]` | The same for Numbers (find, look, name, count, make, beds, toybox, scene, bob, fix, team, pens, towers, order, next, picture, more, add, take) and Logic (sort, same, next, mistake, copy, notes, odd, missing, story, size, morning, bobsort, bobbig, bobleft, bobfix) |
| `/learn prizes` | The prize editor; `/learn prizes done` and `cancel` finish editing a list's items |
| `/learn reload` | Read `prizes.json` again |
| `/learn plots prune <days>` | Give back the classroom plots of players not seen in that many days |

`/learn lessons`, `send` and `progress` say so when the player named is offline.

A reader's progress screen shows their stage, letters, sounds, words and sentences as not tried, learning, shaky or solid, where they are in Numbers and Logic, the sounds they mix up most, and time and rounds this week. Two readers paired, by `/learn pair` or for their daily lessons, share a room: whoever arrives second goes into the first one's room.
