# Settings

In `config/learning-blocks/prizes.json`, and on the prize editor's General tab, apart from `max_readers` and `teachers`, which are set in the file. Under `puzzles`:

| Setting | Default | What it does |
|---------|---------|--------------|
| `scenes`, `scene_every` | on, 4 | Situations, one round in this many |
| `letters_first` | on | New readers start on the letters level |
| `mastery_clean` | 3 | Clean answers on different days to master something (1 to 10) |
| `letter_word_every` | 3 | One letters round in this many is a little word; 0 for none |
| `read_it`, `read_it_every` | on, 5 | Read-it rounds, from stage 2 |
| `review_share` | 30 | Out of 100, how often a Reading round is something due for another look (0 to 90) |
| `first_sound`, `last_sound`, `middle_vowel`, `whole_word` | on | The kinds of word round |
| `team_up`, `team_up_every` | on, 3 | Team-ups when children read together |
| `tell_bob`, `tell_bob_every` | on, 5 | Bob's rounds, from stage 5 |
| `whats_wrong`, `whats_wrong_every` | on, 6 | Bob's sentence to fix (every fourth Bob round), and a word to fix one round in this many |
| `silly_counts` | off | Whether a silly sentence counts as a lesson (never towards mastery) |
| `bob_prop_share` | 20 | Out of 100, at most how often Bob's goal has only props in it |
| `max_readers` | 6 | Children per room (1 to 6) |
| `teachers` | none | Names who may use `/learn teach` without being operators |

Under `subjects`: `reading`, `numbers`, `logic` (all on) for a child nobody has set; `mix` is `alternate` (one of each in turn, the default), `blocks` (`block` rounds of one, then the next; 3) or `weights` (each by chance, as often as its weight; 1 each). A daily schedule asking for some of each comes first.

Top level: `enabled` (all prizes on or off), `daily_cap`, `events`, `points`.

In `config/learning-blocks/schedules.json`: `timezone` and `enforce_on_rollover` (off).

Each player's own: captions on or off, size, and position, on Learning Blocks' page of Pandorical's settings.
