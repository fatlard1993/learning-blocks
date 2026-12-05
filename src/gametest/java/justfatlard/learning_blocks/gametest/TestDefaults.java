package justfatlard.learning_blocks.gametest;

import justfatlard.learning_blocks.reward.Progress;
import net.fabricmc.api.ModInitializer;

/**
 * The tests were written for readers who start on words: every test world's player is new, and new
 * readers start on the letters level by default. So the tests start them on words, and the one
 * about the letters level turns letters on for itself. Read-it rounds and review are off in the
 * same way; the test about them turns them on.
 */
public final class TestDefaults implements ModInitializer {
	/** The share of each clip's length the tests' narration waits out. */
	static final float NARRATION = 0.25F;

	@Override
	public void onInitialize() {
		Progress.lettersFirstForTests(false);
		// Read-it rounds and review picks would change the round a test asked for: off unless a test turns them on.
		justfatlard.learning_blocks.reward.PrizeConfig.extrasOffForTests(true);
		// Mastery one clean completion a day, and no word twice in a day: most tests ask for more
		// than that in a few minutes. ExitAndDays turns both on.
		justfatlard.learning_blocks.reward.Memory.spreadOffForTests(true);
		Progress.repeatsForTests(true);
		// Reading only: the tests of Reading ask for its rounds; Subjects turns the others on for itself.
		justfatlard.learning_blocks.subject.Subjects.onlyForTests(java.util.Set.of("reading"));
		// Narration waits a quarter of each clip: the tests check what was said and in what order, not
		// how long it took. The four that time a line against something turn it back up (RealNarration).
		justfatlard.learning_blocks.narration.Narration.clipScaleForTests(NARRATION);
	}
}
