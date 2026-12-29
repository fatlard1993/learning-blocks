package justfatlard.learning_blocks.gametest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import com.mojang.blaze3d.platform.InputConstants;
import justfatlard.learning_blocks.bob.Goals;
import justfatlard.learning_blocks.classroom.Schedules;
import justfatlard.learning_blocks.classroom.Travel;
import justfatlard.learning_blocks.editor.PrizeEditor;
import justfatlard.learning_blocks.narration.Narration;
import justfatlard.learning_blocks.narration.Narrator;
import justfatlard.learning_blocks.numbers.NumberCourse;
import justfatlard.learning_blocks.plush.Plush;
import justfatlard.learning_blocks.puzzle.BobRound;
import justfatlard.learning_blocks.puzzle.Letter;
import justfatlard.learning_blocks.puzzle.Letters;
import justfatlard.learning_blocks.puzzle.Puzzle;
import justfatlard.learning_blocks.puzzle.Room;
import justfatlard.learning_blocks.puzzle.Rooms;
import justfatlard.learning_blocks.puzzle.Stages;
import justfatlard.learning_blocks.puzzle.Word;
import justfatlard.learning_blocks.puzzle.Words;
import justfatlard.learning_blocks.review.ProgressView;
import justfatlard.learning_blocks.review.Review;
import justfatlard.learning_blocks.reward.Progress;
import justfatlard.learning_blocks.subject.Logic;
import justfatlard.learning_blocks.subject.Numbers;
import justfatlard.learning_blocks.subject.Subject;
import justfatlard.learning_blocks.subject.Subjects;
import justfatlard.learning_blocks.toy.Toy;
import justfatlard.pandorical.gametest.Smoke;
import justfatlard.pandorical.notice.Notices;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;

/**
 * The docs site's pictures: a round of each subject as the child in it sees it, captions and all, and the
 * screens a grown-up opens. Only with {@code -Ppictures}; {@code site/shots/take} runs it and keeps them.
 *
 * <p>The learners are made up, and named after things rather than people so nobody could take one for a
 * real child. Their progress is written here too.
 */
public final class SitePictures implements FabricClientGameTest {
	private static final String LEARNER = "Acorn";
	private static final List<String> OTHERS = List.of("Pebble", "Thimble");
	/** A Tuesday: a week with a weekend in it, and the same picture whatever day it is taken. */
	private static final LocalDate TODAY = LocalDate.of(2026, 3, 10);

	private final List<String> failed = new ArrayList<>();

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!justfatlard.pandorical.gametest.Pictures.wanted()) return;
		LocalDate[] day = {TODAY};
		Progress.useClock(() -> day[0]);
		Narration.clipScaleForTests(1.0F);
		try {
			Smoke.run(context, "learning-blocks-justfatlard", session -> {
				session.command("/learn");
				Waits.settledIn(session, 200);
				holdBadge(context, true);
				games(session);
				screens(session, day);
				together(session);
			});
		} finally {
			holdBadge(context, false);
			Progress.useClock(null);
			Narration.clipScaleForTests(TestDefaults.NARRATION);
		}
		if (!failed.isEmpty()) throw new AssertionError("not taken: " + failed);
	}

	private void games(Smoke.Session session) {
		attempt(session, "cat", () -> {
			begin(session, player -> check(Rooms.startRound(player, word("cat"), Puzzle.Kind.FIRST), "no round"));
			burst(session, "cat-ask", 14, 10);
			session.onServer(server -> {
				ServerPlayer player = session.player();
				Hands.solve(player, Rooms.of(player));
			});
			burst(session, "cat-placed", 1, 6);
			press(session);
			burst(session, "cat-made", 16, 10);
		});
		attempt(session, "letters", () -> {
			begin(session, player -> check(Rooms.startLetterRound(player, Letter.of("m")), "no round"));
			burst(session, "letter-ask", 8, 10);
		});
		attempt(session, "scene", () -> {
			session.onServer(server -> Progress.of(session.player()).read(session.player(), word("hat").id().toString()));
			begin(session, player -> check(Rooms.startScene(player, word("hat")), "no scene"));
			burst(session, "rain-ask", 14, 10);
		});
		attempt(session, "bob", () -> {
			begin(session, player -> check(Rooms.startBob(player, BobRound.Mode.GOAL, Goals.byId("cat-in-box"), null), "no Bob"));
			Waits.until(session, 600, "Bob never asked", () -> !Narrator.isPlaying(session.player()));
			session.onServer(server -> {
				for (String card : List.of("put", "box", "in", "cat")) check(Rooms.of(session.player()).bob().clickCard(session.player(), card, false), card);
			});
			burst(session, "bob-row", 1, 15);
			press(session);
			burst(session, "bob-does", 18, 12);
		});
		subject(session, "count", Numbers.INSTANCE, "count", "5", 14);
		subject(session, "add", Numbers.INSTANCE, "add", "small", 22);
		subject(session, "pens", Numbers.INSTANCE, "pens", "more", 10);
		subject(session, "sort", Logic.INSTANCE, "sort", "kind", 10);
		subject(session, "pattern", Logic.INSTANCE, "next", "ab", 12);
		subject(session, "story", Logic.INSTANCE, "story", "seed", 10);
		attempt(session, "portal", () -> {
			session.onServer(server -> {
				ServerPlayer player = session.player();
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "learn send " + player.getGameProfile().name() + " 3");
				Travel.setLessons(player, 3);
				Room room = Rooms.of(player);
				Vec3 from = room.spawn().add(0.5, 0, -1.0);
				player.teleportTo(player.level(), from.x, from.y, from.z, Set.of(), 0.0F, -4.0F, true);
			});
			burst(session, "portal", 2, 20);
			session.onServer(server -> Travel.setLessons(session.player(), 0));
			burst(session, "portal-open", 1, 30);
		});
	}

	private void subject(Smoke.Session session, String name, Subject subject, String kind, String target, int frames) {
		attempt(session, name, () -> {
			begin(session, player -> Rooms.of(player).newSubjectRound(player, subject, kind, target));
			session.onServer(server -> check(Rooms.of(session.player()).subjectRound() != null, "no round"));
			burst(session, name + "-ask", frames, 14);
			// Again from over the child's head, where the button's pedestal hides nothing on the floor.
			begin(session, player -> Rooms.of(player).newSubjectRound(player, subject, kind, target));
			session.onServer(server -> above(session.player(), Rooms.of(session.player()).spawn().add(0, 1.2, 0.8), 22));
			burst(session, name + "-above", frames, 14);
		});
	}

	private void screens(Smoke.Session session, LocalDate[] day) {
		FakePlayer[] child = new FakePlayer[1];
		attempt(session, "learner", () -> session.onServer(server -> {
			ServerPlayer player = session.player();
			Ops.op(server, player);
			Subjects.onlyForTests(Set.of("reading", "numbers", "logic"));
			child[0] = StandIns.inClassroom((ServerLevel) player.level(), LEARNER, Rooms.of(player).teacherSpot().add(0, -3, 0));
			learned(child[0], day);
			Schedules.set(child[0].getUUID(), LEARNER, 5);
			Schedules.setWeekendsOff(child[0].getUUID(), LEARNER, true);
		}));
		if (child[0] == null) return;
		screen(session, "progress", player -> check(ProgressView.open(player, child[0]), "closed"));
		attempt(session, "learners", () -> {
			session.onServer(server -> PrizeEditor.show(session.player(), "GENERAL"));
			session.waitTicks(15);
			shoot(session, "general");
			// The learners are the last thing on the page.
			session.context().getInput().setCursorPos(960, 540);
			for (int i = 0; i < 80; i++) session.context().getInput().scroll(-1);
			session.waitTicks(15);
			shoot(session, "learners");
			session.context().runOnClient(client -> client.gui.setScreen(null));
			session.waitTicks(5);
		});
		screen(session, "prizes", player -> PrizeEditor.show(player, "EVENTS"));
		screen(session, "words", player -> check(Review.open(player, Review.Tab.WORDS, child[0], false), "closed"));
		screen(session, "sounds", player -> check(Review.open(player, Review.Tab.LETTERS, child[0], false), "closed"));
		// The Toybox is always the viewer's own, so the learner's shelf is lent to the one looking.
		// Drawn smaller: at the scale the rest are, its top and bottom are off the screen.
		int scale = session.context().computeOnClient(client -> client.options.guiScale().get());
		scaled(session, 3);
		screen(session, "toybox", player -> {
			Progress mine = Progress.of(player);
			for (Plush plush : List.of(Plush.OWL, Plush.DUCK, Plush.TEDDY)) mine.ownPlushie(player, plush);
			mine.ownToy(player, Toy.of("drum"));
			check(Review.open(player, Review.Tab.TOYBOX, null, false), "closed");
		});
		scaled(session, scale);
		attempt(session, "menu", () -> {
			session.context().getInput().pressKey(InputConstants.KEY_J);
			session.waitTicks(10);
			point(session, "Learning Blocks");
			shoot(session, "menu");
			session.context().getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			session.waitTicks(10);
			point(session, "Classroom");
			shoot(session, "menu-lessons");
			session.context().runOnClient(client -> client.gui.setScreen(null));
		});
		attempt(session, "commands", () -> session.onServer(server -> {
			LoggerFactory.getLogger("learning-blocks-gametest").info("SAVED {}", Progress.savedForTests(child[0]));
			// "learn lessons" answers with how many are left, and none left counts here as refused.
			Travel.setLessons(child[0], 3);
			List<String> refused = new ArrayList<>();
			for (String command : COMMANDS) {
				int[] result = new int[1];
				server.getCommands().performPrefixedCommand(session.player().createCommandSourceStack()
					.withCallback((success, value) -> result[0] = success ? value : 0), command);
				if (result[0] == 0) refused.add(command);
			}
			check(refused.isEmpty(), "refused: " + refused);
		}));
		// Some of them opened a screen, which would be in front of every picture after.
		session.waitTicks(10);
		session.context().runOnClient(client -> client.gui.setScreen(null));
		session.onServer(server -> StandIns.online(server, child[0], false));
	}

	/** Every command the site's own pages and the docs write out in full, as they are written. */
	private static final List<String> COMMANDS = List.of("learn lessons Acorn", "learn progress Acorn", "learn progress Acorn export", "learn words Acorn",
		"learn daily Acorn", "learn daily Acorn 5", "learn daily Acorn saturday 0", "learn daily Acorn 10 reading 6 numbers 2 logic 2",
		"learn daily Acorn off", "learn subjects Acorn logic off", "learn subjects Acorn logic default", "learn stage Acorn", "learn stage Acorn 1",
		"learn stage Acorn 0", "learn release Acorn", "learn prizes", "learn try", "learn sounds", "learn words",
		"learn toybox", "learn reload");

	/** A few weeks of a learner who has the letters and the first short-a words, some Numbers and a little Logic. */
	private static void learned(ServerPlayer child, LocalDate[] day) {
		Progress progress = Progress.of(child);
		progress.setBand(child, Stages.parse("1b"));
		for (Letter letter : Letters.all()) {
			progress.setLetterHits(child, letter.grapheme(), Progress.masteredAt());
			progress.setCaseHitsForTests(child, letter, letter.ordinal() % 3 == 0 ? 1 : Progress.masteredAt());
		}
		for (Word word : Stages.parse("1a").words()) progress.masterForTests(child, word);
		List<Word> now = Stages.parse("1b").words();
		int[] rounds = {6, 5, 7, 5, 0, 0, 5};
		for (int back = 6; back >= 0; back--) {
			day[0] = TODAY.minusDays(back);
			int solved = back == 0 ? 3 : rounds[6 - back];
			for (int i = 0; i < solved; i++) {
				progress.roundBegan(child);
				progress.timeSpent(child, 55);
				progress.solvedToday(child, List.of("reading", "numbers", "logic").get(i % 3));
			}
			if (solved == 0) continue;
			for (int i = 0; i < now.size(); i++) if ((i + back) % 3 == 0) {
				progress.read(child, now.get(i).id().toString());
				progress.wordRight(child, now.get(i), true, List.of(0));
			}
			if (back == 5 || back == 1) progress.letterAnswered(child, "b", "d", false);
			if (back == 6) progress.letterAnswered(child, "p", "b", false);
			if (back % 2 == 1) progress.lessonNote(child, "lessons all done");
		}
		day[0] = TODAY;
		progress.wordMissed(child, now.getFirst(), wrongLast(now.getFirst()));
		for (String item : List.of("1", "2", "3", "4", "5")) {
			progress.setItemCleanForTests(child, NumberCourse.Kind.FIND.item(item), Progress.masteredAt());
		}
	}

	private static List<String> wrongLast(Word word) {
		List<String> built = new ArrayList<>(word.tiles());
		built.set(built.size() - 1, built.getLast().equals("t") ? "p" : "t");
		return built;
	}

	/** Three learners in one room, the others drawn as Minecraft's plain figure where each stands. */
	private void together(Smoke.Session session) {
		attempt(session, "together", () -> {
			session.onServer(server -> {
				ServerPlayer player = session.player();
				Subjects.onlyForTests(Set.of("reading"));
				Room room = Rooms.of(player);
				ServerLevel level = (ServerLevel) player.level();
				int place = 1;
				for (String name : OTHERS) {
					FakePlayer other = StandIns.inClassroom(level, name, room.teacherSpot().add(0, -3, 0));
					check(Rooms.join(other, room), name + " could not join");
					Vec3 spot = room.standingSpot(place++);
					Mannequin figure = EntityTypes.MANNEQUIN.create(level, EntitySpawnReason.COMMAND);
					figure.snapTo(spot.x, spot.y, spot.z, 180, 0);
					figure.setYHeadRot(180);
					figure.setYBodyRot(180);
					level.addFreshEntity(figure);
				}
				check(Rooms.startTeamRound(player, word("cat")), "no team-up");
			});
			session.onServer(server -> {
				ServerPlayer player = session.player();
				Vec3 from = Rooms.of(player).teacherSpot().add(0.6, 0, 0.5);
				player.teleportTo(player.level(), from.x, from.y, from.z, Set.of(), 180.0F, 8.0F, true);
			});
			burst(session, "together", 12, 12);
			session.onServer(server -> above(session.player(), Rooms.of(session.player()).teacherSpot().add(0, 1.5, 0.5), 18));
			burst(session, "together-above", 3, 12);
			session.onServer(server -> {
				ServerPlayer player = session.player();
				player.setGameMode(GameType.SURVIVAL);
				Rooms.of(player).markCubbiesForTests();
				Vec3 from = Vec3.atBottomCenterOf(Rooms.of(player).origin()).add(-2.5, 0, -0.5);
				player.teleportTo(player.level(), from.x, from.y, from.z, Set.of(), 90.0F, 12.0F, true);
			});
			burst(session, "cubbies", 1, 20);
		});
	}

	/** A round asked from where the child stands, everything else quiet first. */
	private static void begin(Smoke.Session session, Consumer<ServerPlayer> round) {
		Waits.upTo(session, 1200, () -> !Rooms.of(session.player()).busy());
		session.onServer(server -> {
			ServerPlayer player = session.player();
			player.setGameMode(GameType.SURVIVAL);
			Narrator.stop(player);
			round.accept(player);
			Vec3 from = Rooms.of(player).spawn();
			player.teleportTo(player.level(), from.x, from.y, from.z, Set.of(), Room.FACING_YAW, 10, true);
		});
	}

	/** Held in the air, with nothing of the player's own drawn. */
	private static void above(ServerPlayer player, Vec3 from, float pitch) {
		player.setGameMode(GameType.SPECTATOR);
		player.teleportTo(player.level(), from.x, from.y, from.z, Set.of(), Room.FACING_YAW, pitch, true);
	}

	/** The mouse over the button of this name, which shows the name. */
	private static void point(Smoke.Session session, String button) {
		double[] at = session.context().computeOnClient(client -> client.gui.screen().children().stream()
			.filter(child -> child instanceof AbstractWidget widget && widget.getMessage().getString().equals(button))
			.map(child -> (AbstractWidget) child)
			.map(widget -> new double[] {(widget.getX() + widget.getWidth() / 2.0) * client.getWindow().getGuiScale(),
				(widget.getY() + widget.getHeight() / 2.0) * client.getWindow().getGuiScale()})
			.findFirst().orElseThrow(() -> new AssertionError("no button " + button)));
		session.context().getInput().setCursorPos(at[0], at[1]);
		session.waitTicks(20);
	}

	/** The box saying notices are waiting, kept out of the pictures. By name, as Pandorical's client code is not on a test's compile path. */
	private static void holdBadge(ClientGameTestContext context, boolean held) {
		context.runOnClient(client -> {
			try {
				Class.forName("justfatlard.pandorical.client.hud.HudRenderer").getMethod("withhold", String.class, boolean.class).invoke(null, Notices.BADGE, held);
			} catch (ReflectiveOperationException e) {
				throw new AssertionError("could not hold the notice badge back", e);
			}
		});
	}

	private static void scaled(Smoke.Session session, int scale) {
		session.context().runOnClient(client -> {
			client.options.guiScale().set(scale);
			client.resizeGui();
		});
		session.waitTicks(10);
	}

	private static void press(Smoke.Session session) {
		session.onServer(server -> {
			ServerPlayer player = session.player();
			BlockPos button = Rooms.of(player).button();
			Rooms.useBlock(player, player.level(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(button), Direction.SOUTH, button, false));
		});
	}

	private void screen(Smoke.Session session, String name, Consumer<ServerPlayer> open) {
		attempt(session, name, () -> {
			session.onServer(server -> open.accept(session.player()));
			session.waitTicks(15);
			shoot(session, name);
			session.context().runOnClient(client -> client.gui.setScreen(null));
			session.waitTicks(5);
		});
	}

	private static void burst(Smoke.Session session, String name, int frames, int apart) {
		for (int i = 0; i < frames; i++) {
			session.waitTicks(apart);
			shoot(session, "%s-%02d".formatted(name, i));
		}
	}

	private static void shoot(Smoke.Session session, String name) {
		session.context().runOnClient(client -> client.gui.hud.getChat().clearMessages(false));
		session.context().takeScreenshot(TestScreenshotOptions.of(name)
			.withSize(justfatlard.pandorical.gametest.Pictures.WIDTH, justfatlard.pandorical.gametest.Pictures.HEIGHT).disableCounterPrefix());
	}

	/** One picture that will not come does not cost the rest, which took as long to reach. */
	private void attempt(Smoke.Session session, String name, Runnable what) {
		try {
			what.run();
		} catch (Throwable problem) {
			LoggerFactory.getLogger("learning-blocks-gametest").error("no picture of {}", name, problem);
			failed.add(name + ": " + problem);
		}
	}

	private static Word word(String text) {
		return Words.all().stream().filter(word -> word.text().equals(text)).findFirst().orElseThrow();
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}
}
