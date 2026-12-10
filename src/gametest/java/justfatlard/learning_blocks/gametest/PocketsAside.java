package justfatlard.learning_blocks.gametest;

import justfatlard.learning_blocks.classroom.Places;
import justfatlard.learning_blocks.classroom.Travel;
import justfatlard.learning_blocks.classroom.Visit;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The classroom puts aside another mod's added inventory slot (a stand-in for Map Plus Plus's map)
 * with the rest of what a child carries, along with the pointer and the little crafting grid: none
 * of it is in the room, and all of it comes home. With no lessons keeping them, a {@code /tp} out is
 * offered to the child as leaving rather than refused.
 */
public final class PocketsAside implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "learning-blocks-justfatlard", PocketsAside::run);
	}

	private static void run(Smoke.Session session) {
		session.onServer(server -> {
			ServerPlayer player = session.player();
			Inventory inventory = player.getInventory();
			inventory.clearContent();
			inventory.setItem(5, new ItemStack(Items.EMERALD, 4));
			player.inventoryMenu.setCarried(new ItemStack(Items.GOLD_INGOT, 2));
			player.inventoryMenu.getCraftSlots().setItem(1, new ItemStack(Items.OAK_PLANKS, 3));
			PandoricalApi.playerInventory().setSlot(player, HeldWorlds.POCKET, 0, new ItemStack(Items.COMPASS));
		});
		session.command("/learn");
		Waits.inside(session);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(PandoricalApi.playerInventory().getSlot(player, HeldWorlds.POCKET, 0).isEmpty(), "the added slot came into the classroom");
			check(player.inventoryMenu.getCarried().isEmpty() && player.inventoryMenu.getCraftSlots().isEmpty(),
				"the pointer or the crafting grid came into the classroom");
			check(player.getInventory().countItem(Items.EMERALD) == 0, "the child's own things came into the classroom");
			// With no lessons keeping them, an operator's /tp out is offered to them as leaving: asked, not moved.
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
				"execute in minecraft:overworld run tp " + player.getGameProfile().name() + " 0.5 100 0.5");
			check(Places.isClassroom(player.level()) && Visit.of(player) != null, "/tp took the child out without asking");
			check(justfatlard.pandorical.realm.LeaveOffers.pending(player) != null, "/tp out of the classroom did not offer leaving");
			Travel.forceHome(player);
		});
		session.waitTicks(5);
		session.onServer(server -> {
			ServerPlayer player = session.player();
			check(!Places.isClassroom(player.level()) && Visit.of(player) == null, "never got home");
			Inventory inventory = player.getInventory();
			check(inventory.getItem(5).is(Items.EMERALD) && inventory.getItem(5).getCount() == 4, "the emeralds are not back: " + inventory.getItem(5));
			check(inventory.countItem(Items.GOLD_INGOT) == 2, "what was on the pointer did not come home");
			check(inventory.countItem(Items.OAK_PLANKS) == 3, "what was in the crafting grid did not come home");
			ItemStack pocket = PandoricalApi.playerInventory().getSlot(player, HeldWorlds.POCKET, 0);
			check(pocket.is(Items.COMPASS), "the added slot's compass is not back in its slot: " + pocket);
			PandoricalApi.playerInventory().setSlot(player, HeldWorlds.POCKET, 0, ItemStack.EMPTY);
			player.getInventory().clearContent();
		});
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}
}
