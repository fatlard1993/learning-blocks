package justfatlard.learning_blocks.gametest;

import justfatlard.learning_blocks.narration.Narration;

/** Narration at the length of its recordings, for a test that times a line against something. */
final class RealNarration {
	private RealNarration() {}

	static void during(Runnable test) {
		Narration.clipScaleForTests(1.0F);
		try {
			test.run();
		} finally {
			Narration.clipScaleForTests(TestDefaults.NARRATION);
		}
	}
}
