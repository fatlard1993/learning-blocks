package justfatlard.learning_blocks.gametest;

import justfatlard.learning_blocks.classroom.Schoolhouse;
import justfatlard.pandorical.api.PandoricalApi;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

/**
 * The picture of the schoolhouse for the classroom page: the plains schoolhouse put up through
 * Village Builder's own placement on a village street, seen from inside: the seats and desks, the
 * green board, the teacher at the lectern with the class register, and the village's children.
 *
 * <p>Pandorical's Pictures is named in full: this package has a Pictures of its own.
 */
public final class SchoolhouseShowcase implements FabricClientGameTest {
	private static final long SEED = 20261218L;
	private static final Identifier NEIGHBOUR = Identifier.withDefaultNamespace("village/plains/houses/plains_small_house_1");

	@Override
	public void runTest(ClientGameTestContext context) {
		// Only a picture comes of this, so without -Ppictures its world is not built at all.
		if (!justfatlard.pandorical.gametest.Pictures.wanted()) return;
		try (TestSingleplayerContext world = justfatlard.pandorical.gametest.Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			server.waitFor(s -> PandoricalApi.isAvailable(connection.getServerPlayer()));
			justfatlard.pandorical.gametest.Pictures.stage(context, server, justfatlard.pandorical.gametest.Pictures.MORNING);

			Vec3 corner = server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				BlockPos spawn = connection.getServerPlayer().blockPosition();
				BlockPos site = justfatlard.pandorical.gametest.Pictures.flattest(level, spawn, "minecraft:plains", 64, 24);
				if (site == null) site = justfatlard.pandorical.gametest.Pictures.dryGround(level, spawn.getX(), spawn.getZ(), 24);
				if (site == null) throw new AssertionError("no ground for a schoolhouse near spawn");
				site = justfatlard.pandorical.gametest.Pictures.ground(level, site.getX(), site.getZ());
				justfatlard.pandorical.gametest.Pictures.clearAround(level, site, 30, 18);
				Identifier school = Schoolhouse.template("plains");
				Vec3i size = level.getStructureTemplateManager().get(school).orElseThrow().getSize();
				// Level grass all round, so the street and both buildings stand on the ground.
				for (BlockPos pos : BlockPos.betweenClosed(site.offset(-16, -1, -14), site.offset(size.getX() + 10, -1, size.getZ() + 12))) {
					for (int down = 1; down <= 3; down++) level.setBlock(pos.below(down), Blocks.DIRT.defaultBlockState(), 2 | 16);
					level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16);
					for (int up = 1; up <= 22; up++) level.setBlock(pos.above(up), Blocks.AIR.defaultBlockState(), 2 | 16);
				}
				// The street the building fronts onto, run on past the levelled ground along the land as it lies.
				for (int x = site.getX() - 40; x <= site.getX() + size.getX() + 30; x++) {
					for (int z = site.getZ() - 4; z <= site.getZ() - 2; z++) {
						level.setBlock(justfatlard.pandorical.gametest.Pictures.ground(level, x, z).below(), Blocks.DIRT_PATH.defaultBlockState(), 2 | 16);
					}
				}
				if (!justfatlard.village_builder.Main.BUILDING_MANAGER.placeTemplate(level, site, school, site, Rotation.NONE)) {
					throw new AssertionError("Village Builder could not build the schoolhouse at " + site);
				}
				BlockPos next = site.offset(-12, 0, 0);
				if (!justfatlard.village_builder.Main.BUILDING_MANAGER.placeTemplate(level, next, NEIGHBOUR, site, Rotation.NONE)) {
					throw new AssertionError("the house beside the schoolhouse was not built at " + next);
				}
				return Vec3.atLowerCornerOf(site);
			});
			// Inside, from the back of the aisle: the children between the desks and the lectern, facing
			// the board, and the teacher behind the lectern with the class register on it.
			Vec3 room = corner;
			villager(server, room.add(3.2, 1, 4.4), "minecraft:none", 10, true);
			villager(server, room.add(4.3, 1, 4.6), "minecraft:none", 350, true);
			villager(server, room.add(7.4, 1, 4.4), "minecraft:none", 0, true);
			villager(server, room.add(5.5, 1, 6.2), "minecraft:librarian", 180, false);

			justfatlard.pandorical.gametest.Pictures.look(server, room.add(5.5, 1.0, 2.2), room.add(5.5, 2.2, 7.0));
			justfatlard.pandorical.gametest.Pictures.shoot(context, connection, "schoolhouse");
		}
	}

	private static void villager(TestServerContext server, Vec3 at, String profession, float yaw, boolean child) {
		server.runCommand(("summon minecraft:villager %s %s %s {NoAI:1b,Rotation:[%sf,0f],Age:%d,"
			+ "VillagerData:{profession:\"%s\",level:2,type:\"minecraft:plains\"}}")
			.formatted(at.x, at.y, at.z, yaw, child ? -24000 : 0, profession));
	}
}
