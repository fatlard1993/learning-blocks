package justfatlard.learning_blocks.gametest;

import java.util.function.BooleanSupplier;
import justfatlard.pandorical.gametest.Smoke;

/** Waiting a tick at a time for something on the server to become true. */
final class Waits {
	private Waits() {}

	/**
	 * Gone home after /learn leave, which waits for the prize line, however long the voice takes to
	 * say it; or, kept for lessons still owed, told so and staying.
	 */
	static void home(Smoke.Session session) {
		until(session, 300, "never got home", () -> !justfatlard.learning_blocks.classroom.Places.isClassroom(session.player().level())
			|| justfatlard.learning_blocks.classroom.Travel.lessons(session.player()) > 0);
	}

	/** In the classroom, in a room: after a way in, which waits for the room to be put up first. */
	static void inside(Smoke.Session session) {
		until(session, 300, "never got into a room", () -> justfatlard.learning_blocks.classroom.Visit.of(session.player()) != null
			&& justfatlard.learning_blocks.classroom.Places.isClassroom(session.player().level())
			&& justfatlard.learning_blocks.puzzle.Rooms.of(session.player()) != null);
	}

	/**
	 * Settled into a room after a way in: in it, and its first prompt said, which waits for the
	 * child's client to have loaded the room. Or, if that has not come by {@code atMost} ticks, on
	 * anyway, as the fixed wait this stands in for did: what follows checks just what it did.
	 */
	static void settledIn(Smoke.Session session, int atMost) {
		upTo(session, atMost, () -> {
			var room = justfatlard.learning_blocks.puzzle.Rooms.of(session.player());
			return justfatlard.learning_blocks.classroom.Visit.of(session.player()) != null
				&& justfatlard.learning_blocks.classroom.Places.isClassroom(session.player().level())
				&& room != null && !room.promptHeld();
		});
	}

	/** Until {@code condition} holds, or {@code maxTicks} have gone by; no failure either way. */
	static void upTo(Smoke.Session session, int maxTicks, BooleanSupplier condition) {
		boolean[] done = new boolean[1];
		for (int tick = 0; tick < maxTicks; tick++) {
			session.onServer(server -> done[0] = condition.getAsBoolean());
			if (done[0]) return;
			session.waitTicks(1);
		}
	}

	/** One more tick, for a watch that looks after every one: by its name the quick test runs know it for a wait, and hurry it. Not for what waits on the child's client, which takes its time by the clock. */
	static void untilNext(Smoke.Session session) {
		session.waitTicks(1);
	}

	static void until(Smoke.Session session, int maxTicks, String failure, BooleanSupplier condition) {
		boolean[] done = new boolean[1];
		for (int tick = 0; tick <= maxTicks; tick++) {
			session.onServer(server -> done[0] = condition.getAsBoolean());
			if (done[0]) return;
			session.waitTicks(1);
		}
		throw new AssertionError(failure + " (after " + maxTicks + " ticks)");
	}
}
