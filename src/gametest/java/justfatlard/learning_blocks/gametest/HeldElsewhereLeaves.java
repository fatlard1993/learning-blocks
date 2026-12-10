package justfatlard.learning_blocks.gametest;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import justfatlard.learning_blocks.classroom.Places;
import justfatlard.learning_blocks.classroom.Schedules;
import justfatlard.learning_blocks.classroom.Travel;
import justfatlard.learning_blocks.classroom.Visit;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;

/**
 * Learning time takes a child out of any mod's visit, not only a pvp arena: held on a visit to the
 * stand-in world by its keeper, they are warned naming that world, taken out by that keeper's own way
 * out ({@code PandoricalApi.visits().leave}), told so, and sent in, rather than left waiting.
 */
public final class HeldElsewhereLeaves implements FabricClientGameTest {
	private static final List<String> heard = new CopyOnWriteArrayList<>();
	private static boolean registered;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!registered) {
			registered = true;
			ClientReceiveMessageEvents.GAME.register((message, overlay) -> { if (!overlay) heard.add(message.getString()); });
		}
		Smoke.run(context, "learning-blocks-justfatlard", HeldElsewhereLeaves::run);
	}

	private static void run(Smoke.Session session) {
		UUID[] id = new UUID[1];
		String[] name = new String[1];
		session.onServer(server -> {
			ServerPlayer player = session.player();
			id[0] = player.getUUID();
			name[0] = player.getGameProfile().name();
			ServerLevel held = server.getLevel(HeldWorlds.HELD);
			check(held != null, "the stand-in world is missing");
			player.teleportTo(held, 0.5, 65, 0.5, Set.<Relative>of(), 0, 0, true);
			check(player.level() == held, "could not get into the stand-in world");
			HeldWorlds.HOLDING.add(id[0]);
			Schedules.set(id[0], name[0], 1);
		});
		heard.clear();
		try {
			session.onServer(server -> Schedules.enforce(session.player()));
			Waits.until(session, 100, "never warned: " + heard, () -> said("Learning time in") == 1);
			check(said("you'll be taken out of a held test world") == 1, "the warning does not name the world they are in: " + heard);
			Waits.inside(session);
			check(said("you've been taken out of a held test world") == 1, "never told they were taken out: " + heard);
			check(said("Learning time is waiting") == 0, "told learning time waits, as if the visit still held them: " + heard);
			session.onServer(server -> {
				ServerPlayer player = session.player();
				check(!HeldWorlds.HOLDING.contains(id[0]), "the stand-in keeper still holds them");
				check(Places.isClassroom(player.level()) && Visit.of(player) != null, "not in the classroom");
				check(Travel.lessons(player) == 1, "sent in for the wrong number: " + Travel.lessons(player));
			});
		} finally {
			session.onServer(server -> {
				HeldWorlds.HOLDING.remove(id[0]);
				Schedules.set(id[0], name[0], 0);
				Travel.setLessons(session.player(), 0);
				Travel.forceHome(session.player());
			});
		}
	}

	private static long said(String part) {
		return heard.stream().filter(line -> line.contains(part)).count();
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}
}
