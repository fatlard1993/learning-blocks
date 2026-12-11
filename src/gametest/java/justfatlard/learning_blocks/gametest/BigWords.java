package justfatlard.learning_blocks.gametest;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import justfatlard.pandorical.gametest.Smoke;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.learning_blocks.narration.Narrator;
import justfatlard.learning_blocks.puzzle.Letter;
import justfatlard.learning_blocks.puzzle.Puzzle;
import justfatlard.learning_blocks.puzzle.Room;
import justfatlard.learning_blocks.puzzle.Rooms;
import justfatlard.learning_blocks.puzzle.Sampler;
import justfatlard.learning_blocks.puzzle.Stages;
import justfatlard.learning_blocks.puzzle.Word;
import justfatlard.learning_blocks.puzzle.Words;
import justfatlard.learning_blocks.reward.Progress;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;

/**
 * Big words. catfish is two chunks, cat|fish, a compound; robin, rob|in, is not. Stage 14
 * is in two bands, the compounds first. A chunk round for catfish: the row in two parts with a
 * column between them, fish to build; built, each chunk is sounded out and said as its own word,
 * then the chunks slide together and catfish is said. The whole word, both chunks to build, keeps
 * the column. hedge|hog has its dge on one tile; cupcake, eight columns with the gap, stays clear of
 * the button with its picture over it. jump|ed's ed, one sound, lights but isn't said as a word;
 * melt|ed's is. spin|ning, seven tiles, stays clear of the button and the wall. A big word read-it
 * round; the sampler's chunk kind. With -Ppictures:
 * {@code learning-big-chunk.png}, {@code learning-big-joined.png}, {@code learning-big-whole.png},
 * {@code learning-big-hedgehog.png}, {@code learning-big-cupcake.png}, {@code learning-big-spinning.png},
 * {@code learning-big-read-it.png}, {@code learning-big-read-it-card.png}.
 */
public final class BigWords implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "learning-blocks-justfatlard", session -> {
			try {
				run(session);
			} catch (Throwable failed) {
				LoggerFactory.getLogger("learning-blocks-gametest").error("BigWords failed", failed);
				throw failed;
			}
		});
	}

	private static void run(Smoke.Session session) {
		// The words, and their bands.
		session.onServer(server -> {
			check(List.of(3, 3).equals(Words.chunks(word("catfish"))) && Words.compound(word("catfish")), "catfish is not cat|fish, a compound");
			check(List.of(3, 2).equals(Words.chunks(word("robin"))) && !Words.compound(word("robin")), "robin is not rob|in, two syllables");
			check(Words.chunks(word("cat")) == null, "cat has chunks");
			check(word("hedgehog").letters().contains(Letter.DGE), "hedgehog has no dge tile");
			List<Stages.Band> bands = Stages.bandsOf(14);
			check(bands.size() == 2, "stage 14 is in " + bands.size() + " bands");
			check(bands.getFirst().words().stream().allMatch(Words::compound), "14a is not all compounds: " + bands.getFirst().words());
			for (String text : List.of("robin", "puffin", "lobster", "chipmunk")) check(bands.get(1).contains(word(text)), text + " is not in 14b");
			check(Sampler.targets(Sampler.Kind.CHUNK).contains("catfish"), "the sampler can't make a chunk round of catfish");
		});

		session.command("/learn");
		Waits.settledIn(session, 40);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			Progress.of(player).setBand(player, Stages.parse("14a"));
			look(player, Rooms.of(player));
		});

		// Catfish, fish to build: two chunks with a column between them.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startChunk(player, word("catfish"), 3), "no chunk round for catfish");
			Room room = Rooms.of(player);
			Puzzle puzzle = room.puzzle();
			check(puzzle.gaps().equals(List.of(3, 4, 5)), "the gaps are not fish's: " + puzzle.gaps());
			List<BlockPos> row = rowOf(room);
			check(row.get(3).getX() - row.get(2).getX() == 2, "no column between cat and fish: " + row);
			check(row.get(1).getX() - row.get(0).getX() == 1 && row.get(5).getX() - row.get(4).getX() == 1, "a chunk's tiles are not together: " + row);
			check(puzzle.shelf().containsAll(List.of(Letter.F, Letter.I, Letter.SH)), "the floor lacks fish's tiles: " + puzzle.shelf());
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-chunk");
		session.onServer(server -> {
			ServerPlayer player = session.player();
			Room room = Rooms.of(player);
			List<BlockPos> gaps = room.gaps();
			List<Letter> fish = List.of(Letter.F, Letter.I, Letter.SH);
			for (int i = 0; i < 3; i++) player.level().setBlock(gaps.get(i), LearningBlocks.LETTER.showing(fish.get(i)), 3);
			mark(player);
			press(player, room);
		});
		Waits.until(session, 600, "catfish was never joined and said", () -> since(session.player()).contains("clip:word/catfish"));
		session.onServer(server -> {
			List<String> log = since(session.player());
			int cat = log.indexOf("chunk:cat");
			int fish = log.indexOf("chunk:fish");
			int joined = log.indexOf("joined");
			int whole = log.indexOf("clip:word/catfish");
			check(cat >= 0 && cat < fish && fish < joined && joined < whole, "not cat, fish, joined, catfish in that order: " + log);
			check(log.indexOf("clip:word/cat") < fish && log.contains("clip:word/fish"), "the chunks were not said as words: " + log);
			List<BlockPos> row = rowOf(Rooms.of(session.player()));
			for (int i = 1; i < row.size(); i++) check(row.get(i).getX() - row.get(i - 1).getX() == 1, "the chunks did not slide together: " + row);
		});
		shoot(session, "learning-big-joined");
		Waits.until(session, 600, "the catfish round never moved on", () -> !Rooms.of(session.player()).busy());

		// The whole word, both chunks to build: the column is still there, as a hint.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startRound(player, word("catfish"), Puzzle.Kind.WHOLE), "no whole-word round for catfish");
			Room room = Rooms.of(player);
			check(room.gaps().size() == 6, "catfish whole has " + room.gaps().size() + " gaps");
			List<BlockPos> row = rowOf(room);
			check(row.get(3).getX() - row.get(2).getX() == 2, "the whole word lost its chunk column");
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-whole");

		// Hedge|hog: hedge to build, its dge one tile.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startChunk(player, word("hedgehog"), 0), "no chunk round for hedge in hedgehog");
			check(Rooms.of(player).puzzle().shelf().contains(Letter.DGE), "no dge tile on the floor");
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-hedgehog");

		// Cupcake: eight columns, clear of the button, the picture still on the board to its left.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startChunk(player, word("cupcake"), 3), "no chunk round for cake in cupcake");
			Room room = Rooms.of(player);
			List<BlockPos> row = rowOf(room);
			check(row.stream().noneMatch(pos -> pos.distManhattan(room.button()) < 3), "cupcake runs into the button: " + row + " vs " + room.button());
			check(row.getFirst().getX() > room.origin().getX() - 6, "cupcake runs into the wall: " + row.getFirst());
			check(room.pictureHit() != null, "cupcake has no picture");
			net.minecraft.world.entity.Entity hit = ((ServerLevel) player.level()).getEntity(room.pictureHit());
			check(hit != null && hit.getX() < row.getFirst().getX() && hit.getX() > room.origin().getX() - 8,
				"cupcake's picture is not on the board left of the word: " + (hit == null ? null : hit.position()) + " vs " + row.getFirst());
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-cupcake");

		// Jump|ed: the ed is one sound, a silent e and a d saying /t/, so it lights but isn't said as "ed".
		// Melt|ed sounds both its letters, /id/, and is said.
		endChunk(session, "jumped", false);
		endChunk(session, "melted", true);

		// Spin|ning, seven tiles: clear of the button and the wall.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startChunk(player, word("spinning"), 4), "no chunk round for ning in spinning");
			Room room = Rooms.of(player);
			List<BlockPos> row = rowOf(room);
			check(row.size() == 7, "spinning's row has " + row.size() + " tiles");
			check(row.stream().noneMatch(pos -> pos.distManhattan(room.button()) < 3), "spinning runs into the button: " + row + " vs " + room.button());
			check(row.getFirst().getX() > room.origin().getX() - 6, "spinning runs into the wall: " + row.getFirst());
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-spinning");

		// A read-it round with a big word.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			Progress progress = Progress.of(player);
			for (Word word : Stages.at(14)) progress.read(player, word.id().toString());
			check(Rooms.startReadIt(player, word("catfish")), "no read-it round for catfish");
			check(Rooms.of(player).choices().size() >= 2, "a big-word read-it has " + Rooms.of(player).choices().size() + " pictures");
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-read-it");

		// Sunset has a picture card: its choice shows the card on a click box of the board card's size.
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startReadIt(player, word("sunset")), "no read-it round for sunset");
			Room room = Rooms.of(player);
			UUID sunset = room.choices().entrySet().stream().filter(e -> e.getValue().text().equals("sunset")).map(Map.Entry::getKey).findFirst().orElse(null);
			check(sunset != null, "sunset is not among its own choices: " + room.choices().values());
			net.minecraft.world.entity.Entity hit = ((ServerLevel) player.level()).getEntity(sunset);
			check(hit instanceof net.minecraft.world.entity.Interaction box && box.getBbWidth() == 1.4F, "sunset's choice is not a picture card's click box: " + hit);
		});
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.waitTicks(30);
		shoot(session, "learning-big-read-it-card");

		// A wrong pick on a card choice wiggles it: its click box, which the card is drawn on, moves.
		UUID[] wrongCard = new UUID[1];
		double[] home = new double[1];
		session.onServer(server -> {
			ServerPlayer player = session.player();
			ServerLevel level = (ServerLevel) player.level();
			for (int i = 0; i < 20 && wrongCard[0] == null; i++) {
				check(Rooms.startReadIt(player, word("sunset")), "no read-it round for sunset");
				for (Map.Entry<UUID, Word> choice : Rooms.of(player).choices().entrySet()) {
					if (choice.getValue().text().equals("sunset")) continue;
					if (level.getEntity(choice.getKey()) instanceof net.minecraft.world.entity.Interaction box && box.getBbWidth() == 1.4F) wrongCard[0] = choice.getKey();
				}
			}
			check(wrongCard[0] != null, "sunset's read-it never offered a wrong card choice in 20 tries");
			net.minecraft.world.entity.Entity box = level.getEntity(wrongCard[0]);
			home[0] = box.getX();
			mark(player);
			Rooms.clickEntity(player, level, box);
		});
		boolean[] moved = new boolean[1];
		Waits.until(session, 300, "a wrong card choice never wiggled", () -> {
			net.minecraft.world.entity.Entity box = ((ServerLevel) session.player().level()).getEntity(wrongCard[0]);
			if (box != null && box.getX() != home[0]) moved[0] = true;
			return moved[0];
		});
		Waits.until(session, 600, "the wrong-card round never settled", () -> !Rooms.of(session.player()).busy());
		session.command("/learn leave");
		Waits.home(session);
	}

	/** Builds the ed of a -ed word and checks whether that chunk was said aloud as word/ed. */
	private static void endChunk(Smoke.Session session, String text, boolean said) {
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Rooms.startChunk(player, word(text), 4), "no chunk round for ed in " + text);
			Room room = Rooms.of(player);
			List<BlockPos> gaps = room.gaps();
			check(gaps.size() == 2, text + "'s ed has " + gaps.size() + " gaps");
			player.level().setBlock(gaps.get(0), LearningBlocks.LETTER.showing(Letter.E), 3);
			player.level().setBlock(gaps.get(1), LearningBlocks.LETTER.showing(Letter.D), 3);
			mark(player);
			press(player, room);
		});
		Waits.until(session, 600, text + " was never joined and said", () -> since(session.player()).contains("clip:word/" + text));
		session.onServer(server -> {
			List<String> log = since(session.player());
			check(log.contains("chunk:ed"), text + "'s ed was never lit as a chunk: " + log);
			check(log.contains("clip:word/ed") == said, text + "'s ed was " + (said ? "not " : "") + "said as a word: " + log);
		});
		Waits.until(session, 600, "the " + text + " round never moved on", () -> !Rooms.of(session.player()).busy());
	}

	/** The row's positions, a tile at a time, as the board shows them. */
	private static List<BlockPos> rowOf(Room room) {
		return room.row();
	}

	private static Word word(String text) {
		return Words.all().stream().filter(w -> w.text().equals(text)).findFirst().orElseThrow(() -> new AssertionError("no word " + text));
	}

	private static void mark(ServerPlayer player) {
		Narrator.note(player, "mark");
	}

	private static List<String> since(ServerPlayer player) {
		List<String> log = Narrator.log(player);
		return log.subList(log.lastIndexOf("mark") + 1, log.size());
	}

	private static void press(ServerPlayer player, Room room) {
		BlockPos button = room.button();
		Rooms.useBlock(player, player.level(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(button), Direction.SOUTH, button, false));
	}

	private static void look(ServerPlayer player, Room room) {
		Vec3 from = room.spawn();
		Vec3 at = Vec3.atCenterOf(room.origin().offset(0, 2, -4));
		Vec3 aim = at.subtract(from.add(0, player.getEyeHeight(), 0));
		float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(aim.y, Math.sqrt(aim.x * aim.x + aim.z * aim.z))) + 8;
		player.teleportTo((ServerLevel) player.level(), from.x, from.y, from.z, java.util.Set.of(), yaw, pitch, true);
	}

	private static void shoot(Smoke.Session session, String name) {
		if (justfatlard.pandorical.gametest.Pictures.wanted()) session.context().takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}
}
