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
import justfatlard.pvp_dimensions.api.Leaving;
import justfatlard.pvp_dimensions.arena.Arena;
import justfatlard.pvp_dimensions.arena.Arenas;
import justfatlard.pvp_dimensions.preset.Kinds;
import justfatlard.pvp_dimensions.preset.Preset;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Learning time comes for a child in a PvP Dimensions arena, one with no leave command: they are
 * warned, then taken out by the arena's own way out, told so, and sent into their lessons with
 * their own things (not the arena's kit) put aside at the classroom door. Going home after, they
 * come back to where they stood before the arena, holding their own things, and stay there.
 */
public final class ArenaLessons implements FabricClientGameTest {
	private static final double HOME_X = 12.5, HOME_Z = -7.5;
	private static final List<String> heard = new CopyOnWriteArrayList<>();
	private static boolean registered;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!registered) {
			registered = true;
			ClientReceiveMessageEvents.GAME.register((message, overlay) -> { if (!overlay) heard.add(message.getString()); });
		}
		Smoke.run(context, "learning-blocks-justfatlard", ArenaLessons::pulledOut);
	}

	private static void pulledOut(Smoke.Session session) {
		check(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("pvp-dimensions-justfatlard"), "PvP Dimensions is not loaded");
		UUID[] id = new UUID[1];
		String[] name = new String[1];
		double[] homeY = new double[1];
		session.onServer(server -> {
			ServerPlayer player = session.player();
			id[0] = player.getUUID();
			name[0] = player.getGameProfile().name();
			player.setGameMode(GameType.SURVIVAL);
			homeY[0] = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, 12, -8);
			player.teleportTo(server.overworld(), HOME_X, homeY[0], HOME_Z, Set.<Relative>of(), 0, 0, true);
			Inventory inventory = player.getInventory();
			inventory.clearContent();
			inventory.setItem(3, new ItemStack(Items.DIAMOND_PICKAXE));
			inventory.setItem(12, new ItemStack(Items.EMERALD, 7));

			Preset preset = Kinds.DEATHMATCH.make();
			preset.waitingRoom = false;
			preset.pvp = false;
			preset.shape = Preset.Shape.FLAT;
			preset.size = 2;
			preset.traversal = Preset.Traversal.ISOLATED;
			preset.exitCommand = false;
			preset.exitPortal = false;
			Arenas.Pending pending = Arenas.start(server, player, "learning-time-test", preset,
				new Arenas.Start(Arenas.Invite.NOBODY, List.of(), false, true), complaint -> {
					throw new AssertionError("the arena would not start: " + complaint);
				});
			check(pending != null, "no arena");
		});
		Waits.until(session, 2400, "never got into the arena", () -> {
			Arena arena = arena(session.player().level().getServer());
			return arena != null && arena.phase == Arena.Phase.LIVE && session.player().level().dimension().equals(arena.dimension)
				&& Leaving.inArena(session.player());
		});
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(player.getInventory().countItem(Items.DIAMOND_PICKAXE) == 0, "the child's own things came into the arena");
			check(Places.heldElsewhere(player.level()), "an arena is not a world holding the child's things");
			Schedules.set(id[0], name[0], 1);
		});
		heard.clear();
		// Learning time comes: warned first, and still in the arena for the warning.
		session.onServer(server -> Schedules.enforce(session.player()));
		Waits.until(session, 100, "never warned", () -> said("Learning time in") == 1);
		session.waitTicks(100);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(Leaving.inArena(player) && Visit.of(player) == null, "taken out before the warning was up");
		});

		Waits.inside(session);
		check(said("you've been taken out of the arena") == 1, "never told they were taken out of the arena: " + heard);
		check(said("Learning time is waiting") == 0, "told learning time waits, as if the arena still held them: " + heard);
		check(said("Learning time in") == 1, "warned more than once: " + heard);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(!Leaving.inArena(player), "the arena still holds them in the classroom");
			check(Travel.lessons(player) == 1, "sent in for the wrong number: " + Travel.lessons(player));
			Visit visit = Visit.of(player);
			check(visit.home().dimension().equals(Level.OVERWORLD) && Math.abs(visit.home().x() - HOME_X) < 1.5
				&& Math.abs(visit.home().z() - HOME_Z) < 1.5, "home is not where they stood before the arena: " + visit.home());
			check(visit.pack().items().stream().anyMatch(slot -> slot.slot() == 3 && slot.stack().is(Items.DIAMOND_PICKAXE))
				&& visit.pack().items().stream().anyMatch(slot -> slot.slot() == 12 && slot.stack().is(Items.EMERALD) && slot.stack().getCount() == 7),
				"what was put aside at the classroom door is not the child's own things: " + visit.pack().items());
			check(visit.pack().items().size() == 2, "the arena's kit was put aside as theirs: " + visit.pack().items());
			check(visit.pack().savedGameMode() == GameType.SURVIVAL, "the arena's game mode was put aside as theirs: " + visit.pack().gameMode());
			Schedules.set(id[0], name[0], 0);
			Travel.setLessons(player, 0);
		});

		session.command("/learn leave");
		Waits.home(session);
		session.waitTicks(60);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(player.level().dimension().equals(Level.OVERWORLD), "not home in the overworld but in " + player.level().dimension());
			check(Math.abs(player.getX() - HOME_X) < 1.5 && Math.abs(player.getZ() - HOME_Z) < 1.5,
				"not back where they stood before the arena: " + player.position());
			check(!Leaving.inArena(player) && Visit.of(player) == null, "a visit is still open");
			Inventory inventory = player.getInventory();
			check(inventory.getItem(3).is(Items.DIAMOND_PICKAXE), "the pickaxe is not back in its slot: " + inventory.getItem(3));
			check(inventory.getItem(12).is(Items.EMERALD) && inventory.getItem(12).getCount() == 7,
				"the emeralds are not back in their slot: " + inventory.getItem(12));
			check(player.gameMode() == GameType.SURVIVAL, "game mode not handed back: " + player.gameMode());
		});
	}

	private static Arena arena(MinecraftServer server) {
		List<Arena> running = Arenas.running(server);
		return running.isEmpty() ? null : running.get(0);
	}

	private static long said(String part) {
		return heard.stream().filter(line -> line.contains(part)).count();
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}
}
