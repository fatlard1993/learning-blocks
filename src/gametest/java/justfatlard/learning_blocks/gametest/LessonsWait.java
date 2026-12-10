package justfatlard.learning_blocks.gametest;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import justfatlard.learning_blocks.classroom.Places;
import justfatlard.learning_blocks.classroom.Schedules;
import justfatlard.learning_blocks.classroom.Travel;
import justfatlard.learning_blocks.classroom.Visit;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;

/**
 * Daily lessons that cannot start just now wait for the child rather than being lost. Joining in
 * another mod's world (a stand-in for a minicraft world, by its namespace): told once that learning
 * time waits until they leave, kept waiting while they stay, and sent in as they come out. (A pvp
 * arena is left for them: {@link ArenaLessons}.) Joining with
 * a pack on loan: told it waits, and sent in once the loan ends, with no trip between worlds to
 * set it off.
 */
public final class LessonsWait implements FabricClientGameTest {
	private static final ResourceKey<Level> HELD = ResourceKey.create(Registries.DIMENSION,
		Identifier.fromNamespaceAndPath("minicraft-justfatlard", "held_test"));
	private static final List<String> heard = new CopyOnWriteArrayList<>();
	private static volatile boolean lending;
	private static boolean registered;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!registered) {
			registered = true;
			ClientReceiveMessageEvents.GAME.register((message, overlay) -> { if (!overlay) heard.add(message.getString()); });
			PandoricalApi.loans().register(player -> lending ? Component.literal("playing a test game") : null);
		}
		try {
			Smoke.run(context, "learning-blocks-justfatlard", LessonsWait::fromAnotherWorld);
			Smoke.run(context, "learning-blocks-justfatlard", LessonsWait::onLoan);
		} finally {
			lending = false;
		}
	}

	private static void fromAnotherWorld(Smoke.Session session) {
		UUID[] id = new UUID[1];
		String[] name = new String[1];
		session.onServer(server -> {
			ServerPlayer player = session.player();
			id[0] = player.getUUID();
			name[0] = player.getGameProfile().name();
			ServerLevel held = server.getLevel(HELD);
			check(held != null, "the stand-in for another mod's world is missing");
			check(Places.heldElsewhere(held), "the stand-in is not another mod's held world");
			player.teleportTo(held, 0.5, 65, 0.5, Set.<Relative>of(), 0, 0, true);
			check(player.level() == held, "could not get into the other world");
			Schedules.set(id[0], name[0], 1);
		});
		heard.clear();
		session.onServer(server -> Travel.loggedIn(session.player()));
		session.waitTicks(10);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Visit.of(player) == null && !Places.isClassroom(player.level()), "sent in from another mod's world");
			check(Schedules.waiting(player), "the day's lessons are not waiting for them");
		});
		Waits.until(session, 100, "never told the lessons wait: " + heard, () -> told("starts when you leave this world") == 1);
		session.waitTicks(220);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Visit.of(player) == null && player.level().dimension().equals(HELD), "taken out of the other world while still in it");
			check(Schedules.waiting(player), "stopped waiting while still in the other world");
		});
		check(told("starts when you leave this world") == 1, "told more than once: " + heard);
		session.onServer(server -> session.player().teleportTo(server.overworld(), 0.5, 100, 0.5, Set.<Relative>of(), 0, 0, true));
		Waits.inside(session);
		session.onServer(server -> {
			check(Travel.lessons(session.player()) == 1, "sent in for the wrong number: " + Travel.lessons(session.player()));
			check(!Schedules.waiting(session.player()), "still waiting once in");
			Schedules.set(id[0], name[0], 0);
		});
	}

	private static void onLoan(Smoke.Session session) {
		UUID[] id = new UUID[1];
		String[] name = new String[1];
		session.onServer(server -> {
			id[0] = session.player().getUUID();
			name[0] = session.player().getGameProfile().name();
			Schedules.set(id[0], name[0], 1);
		});
		heard.clear();
		lending = true;
		session.onServer(server -> Travel.loggedIn(session.player()));
		session.waitTicks(10);
		session.onServer(server -> {
			check(Visit.of(session.player()) == null, "sent in with a pack on loan");
			check(Schedules.waiting(session.player()), "the day's lessons are not waiting for them");
		});
		Waits.until(session, 100, "never told the lessons wait: " + heard, () -> told("playing a test game") == 1);
		lending = false;
		Waits.inside(session);
		session.onServer(server -> {
			check(Travel.lessons(session.player()) == 1, "sent in for the wrong number: " + Travel.lessons(session.player()));
			Schedules.set(id[0], name[0], 0);
		});
	}

	private static long told(String part) {
		return heard.stream().filter(line -> line.contains("Learning time is waiting") && line.contains(part)).count();
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}
}
