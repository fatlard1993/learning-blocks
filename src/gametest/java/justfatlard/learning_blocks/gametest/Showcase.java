package justfatlard.learning_blocks.gametest;

import java.util.Set;

import justfatlard.learning_blocks.classroom.Places;
import justfatlard.learning_blocks.classroom.Visit;
import justfatlard.learning_blocks.puzzle.Room;
import justfatlard.learning_blocks.puzzle.Rooms;
import justfatlard.pandorical.api.PandoricalApi;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * The picture for the readme: a child's first round in a classroom of their own, the picture up and
 * the letter tiles on the floor, seen from the back of the room.
 */
public final class Showcase implements FabricClientGameTest {
	private static final long SEED = 20261218L;

	@Override
	public void runTest(ClientGameTestContext context) {
		// Pandorical's, named in full: this package has a Pictures of its own.
		if (!justfatlard.pandorical.gametest.Pictures.wanted()) return;
		try (TestSingleplayerContext world = justfatlard.pandorical.gametest.Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			server.waitFor(s -> PandoricalApi.isContentReady(connection.getServerPlayer()));
			server.runCommand("gamemode survival @a");
			server.runOnServer(s -> s.getCommands().performPrefixedCommand(connection.getServerPlayer().createCommandSourceStack(), "learn"));
			server.waitFor(s -> {
				ServerPlayer player = connection.getServerPlayer();
				Room room = Rooms.of(player);
				return Visit.of(player) != null && Places.isClassroom(player.level()) && room != null && !room.promptHeld();
			}, 1200);
			context.waitTicks(40);
			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				Room room = Rooms.of(player);
				Vec3 from = room.spawn().add(0.5, 0, 1.2);
				Vec3 at = Vec3.atBottomCenterOf(room.origin()).add(0, 0.8, 0);
				Vec3 aim = at.subtract(from.add(0, player.getEyeHeight(), 0));
				float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
				float pitch = (float) -Math.toDegrees(Math.atan2(aim.y, Math.sqrt(aim.x * aim.x + aim.z * aim.z)));
				player.teleportTo(player.level(), from.x, from.y, from.z, Set.of(), yaw, pitch, true);
			});
			context.runOnClient(client -> {
				if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
			});
			justfatlard.pandorical.gametest.Pictures.shoot(context, connection, "classroom");
			context.runOnClient(client -> {
				if (client.gui.hud.isHidden()) client.gui.hud.toggle();
			});
		}
	}
}
