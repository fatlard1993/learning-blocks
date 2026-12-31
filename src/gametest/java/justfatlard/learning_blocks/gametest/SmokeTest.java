package justfatlard.learning_blocks.gametest;

import java.util.ArrayList;
import java.util.List;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.learning_blocks.classroom.Places;
import justfatlard.learning_blocks.plush.Plush;
import justfatlard.learning_blocks.plush.Plushies;
import justfatlard.learning_blocks.puzzle.Puzzle;
import justfatlard.learning_blocks.puzzle.Words;
import justfatlard.learning_blocks.toy.Toy;
import justfatlard.learning_blocks.toy.Toys;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * This mod loads, its mixins bind, a world comes up with it installed, and the two things that only
 * exist once a world does are there: the classroom dimension, from the datapack, and the words,
 * from the reload listener, enough of them to make a puzzle.
 *
 * <p>At the full level it also checks the room's composed sound effects: each one the code plays is
 * shipped, each loads on the client as Pandorical's composed sound, and each names only sounds the
 * game has, since a composed sound naming a missing one plays nothing.
 */
public final class SmokeTest implements FabricClientGameTest {
	private static final List<String> PROPS = List.of("bin", "tub", "box", "jar", "fan", "mop", "corn", "mug", "desk", "fork");

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "learning-blocks-justfatlard", session -> {
			List<Item> figures = new ArrayList<>();
			for (Toy toy : Toy.values()) figures.add(Toys.item(toy));
			for (Plush plush : Plush.values()) figures.add(Plushies.item(plush));
			CreativePlacing.check(session, LearningBlocks.MOD_ID)
				.after(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LECTERN, LearningBlocks.LETTER_ITEM, LearningBlocks.NUMBER_ITEM)
				.after(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.DECORATED_POT, PROPS.stream().map(SmokeTest::prop).toArray(Item[]::new))
				.after(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.COPPER_GOLEM_STATUE.waxed().oxidized(), figures.toArray(Item[]::new))
				.verify();
			session.onServer(server -> {
				if (server.getLevel(Places.CLASSROOM) == null) {
					throw new AssertionError("the classroom dimension did not load");
				}
				if (Words.all().size() < 3) {
					throw new AssertionError("only " + Words.all().size() + " words loaded");
				}
				Puzzle puzzle = Puzzle.pick(Words.all(), RandomSource.create(1));
				if (puzzle == null) throw new AssertionError("no puzzle could be made from the shipped words");
				if (puzzle.shelf().size() < 2) {
					throw new AssertionError("a puzzle with " + puzzle.shelf().size() + " tile to try: " + puzzle);
				}

				// The written defaults read without a single complaint; a file full of mistakes reads too,
				// naming each one and keeping everything else.
				java.util.List<String> clean = justfatlard.learning_blocks.reward.PrizeConfig.load(server);
				if (!clean.isEmpty()) throw new AssertionError("the default prizes file has problems: " + clean);
				java.util.List<String> messy = justfatlard.learning_blocks.reward.PrizeConfig.use("""
				{ "word_book": "scroll", "daily_cap": "lots",
				  "events": { "new_word": { "enabled": true, "prizes": [
				    { "item": "nomod:nothing" }, { "loot_table": "nomod:nowhere" }, { "xp": -3 }, { "teleport": true },
				    { "word_book": true }, { "item": "minecraft:cookie", "count": 2 } ] } } }
				""", server);
				// The word book, gone, is skipped without a complaint: the old setting and the old prize.
				if (messy.size() != 5) throw new AssertionError("expected five problems, got " + messy);
				if (justfatlard.learning_blocks.reward.PrizeConfig.get().newWord.prizes().size() != 1) {
					throw new AssertionError("the one good prize did not survive the bad ones");
				}
				justfatlard.learning_blocks.reward.PrizeConfig.load(server);
			});
		});
		if (Smoke.full()) composedSounds(context);
	}

	/** The effects the code plays by name (the word files' are checked through EveryWord's usable outcomes). */
	private static final java.util.List<String> PLAYED = java.util.List.of("fx/squeak", "fx/flutter", "fx/pop", "fx/shiver",
		"fx/spring", "fx/sneeze", "fx/zap", "fx/dim", "fx/undim", "fx/portal_open", "fx/portal_step");

	private static void composedSounds(ClientGameTestContext context) {
		java.util.Set<String> shipped = justfatlard.learning_blocks.sound.Sounds.composed();
		for (String name : PLAYED) {
			if (!shipped.contains(name)) throw new AssertionError("the code plays " + name + ", which is not a shipped composed sound: " + shipped);
		}
		// Pandorical's client classes are not on this test's compile path, so it is asked by name.
		for (String name : shipped) {
			var id = justfatlard.learning_blocks.LearningBlocks.id(name);
			Object composed = context.computeOnClient(client -> call(strands(), null, "composed", id));
			if (composed == null) throw new AssertionError(name + " was not loaded as a composed sound");
			java.util.List<?> sounds = (java.util.List<?>) call(composed.getClass(), composed, "sounds");
			if (sounds.isEmpty()) throw new AssertionError(name + " names no sound at all");
			for (Object named : sounds) {
				if (context.computeOnClient(client -> client.getSoundManager().getSoundEvent((net.minecraft.resources.Identifier) named)) == null) {
					throw new AssertionError(name + " names " + named + ", which the game has no sound for");
				}
			}
		}
	}

	private static Class<?> strands() {
		try {
			return Class.forName("justfatlard.pandorical.client.ambience.Strands");
		} catch (ClassNotFoundException e) {
			throw new AssertionError("Pandorical has no Strands to ask for composed sounds", e);
		}
	}

	private static Object call(Class<?> type, Object on, String method, Object... args) {
		try {
			for (var each : type.getMethods()) {
				if (each.getName().equals(method) && each.getParameterCount() == args.length) return each.invoke(on, args);
			}
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("could not ask Pandorical's " + type.getSimpleName() + "." + method, e);
		}
		throw new AssertionError("Pandorical's " + type.getSimpleName() + " has no " + method);
	}

	private static Item prop(String name) {
		var id = LearningBlocks.id(name);
		if (!BuiltInRegistries.ITEM.containsKey(id)) throw new AssertionError(id + " is not registered");
		return BuiltInRegistries.ITEM.getValue(id);
	}
}
