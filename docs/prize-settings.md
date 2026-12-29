# Prize settings

What pays is set in `config/learning-blocks/prizes.json`, written with comments explaining the settings the first time the server starts, or in game with `/learn prizes`. Each event can give points, prizes, or both, and can be switched off. Events count in every subject:

| Event | When | Default |
|-------|------|---------|
| `new_word` | The first time a child gets a thing right (a word, a letter, a numeral, a pattern); once per thing, ever | On: a cookie |
| `solved` | Any right answer; `first_try_only` (on) limits it to ones with nothing wrong tried first | Off |
| `streak` | Every `length` right in a row; a wrong answer starts over | On: every 3, 10 experience |
| `stage_complete` | A Reading band, the letters level, or a Numbers or Logic stage finished; once each | On: an emerald |
| `milestone` | Totals of words read and Numbers and Logic things got right, together | On: 3 emeralds at 10, a diamond at 25, 5 diamonds at 100 |
| `toy_mastered` | Every word that brings a plushie or toy mastered: the toy itself, once | On, no extra prizes |
| `daily_visit` | The first visit of each real day | Off: an apple |

`daily_cap` (20) limits payouts per child per real day; anything over is owed and paid on a later day. Points are off by default; each threshold pays once.

A prize is items (`item`, `count`, optional `components`), experience (`xp`), one roll of a loot table (`loot_table`), or a plushie or toy (`{ "plush": "random_new" }`, `{ "plush": "owl" }`, `{ "toy": "random_new" }`, `{ "toy": "drum" }`, `{ "toybox": "random_new" }`). There are no command prizes. An entry naming an item or loot table the server doesn't have is skipped and named in the log and in the reply to `/learn reload`, and stays in the file.

In the prize editor, each prize list's **Edit** button puts your own things aside and lays the list out in your inventory: hold whatever should be given (names and enchantments are kept) and type `/learn prizes done` (or `cancel`). Either way your own things come back, and so does whatever you picked up meanwhile, from a chest or the creative menu. Every change is written to the file at once, and a hand edit followed by `/learn reload` shows up in the menu. The simple settings also appear on Learning Blocks' page of Pandorical's settings.
