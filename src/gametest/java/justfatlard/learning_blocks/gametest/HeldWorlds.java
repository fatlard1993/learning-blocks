package justfatlard.learning_blocks.gametest;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.api.PlayerInventoryApi;
import justfatlard.pandorical.api.RealmApi;
import justfatlard.pandorical.api.VisitApi;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * What other mods would register at their init, stood in for: the test datapack's world that holds
 * a player's things, told to Pandorical as such a realm (not doors-only, so a test can teleport in
 * and out of it), with a keeper for visits there that a test can hold a player on, and one added
 * inventory slot, as Map Plus Plus adds its map's.
 */
public final class HeldWorlds implements ModInitializer {
	static final ResourceKey<Level> HELD = ResourceKey.create(Registries.DIMENSION,
		Identifier.fromNamespaceAndPath("minicraft-justfatlard", "held_test"));
	static final Identifier POCKET = Identifier.fromNamespaceAndPath("learning-blocks-gametest", "pocket");

	/** Who the stand-in keeper is holding on a visit to the stand-in world, as that mod's own visit would. */
	static final Set<UUID> HOLDING = ConcurrentHashMap.newKeySet();

	@Override
	public void onInitialize() {
		PandoricalApi.visits().register(new VisitApi.Keeper() {
			@Override
			public Identifier id() {
				return Identifier.fromNamespaceAndPath("learning-blocks-gametest", "held_test");
			}

			@Override
			public boolean holds(ServerPlayer player) {
				return HOLDING.contains(player.getUUID());
			}

			/** Out its own way: to the overworld's spawn, the visit ended. */
			@Override
			public boolean leave(ServerPlayer player, VisitApi.Reason why) {
				ServerLevel overworld = player.level().getServer().overworld();
				BlockPos spawn = overworld.getRespawnData().pos();
				PandoricalApi.visits().throughDoor(() -> player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
					Set.of(), 0, 0, true));
				HOLDING.remove(player.getUUID());
				return true;
			}
		});
		PandoricalApi.realms().register(RealmApi.Realm.covering(Identifier.fromNamespaceAndPath("learning-blocks-gametest", "held_test"),
			Component.literal("a held test world"), Set.of(HELD), RealmApi.Trait.HOLDS_PACK));
		PandoricalApi.playerInventory().registerSlots(POCKET, List.of(new PlayerInventoryApi.SlotEntry(0, 77, 44, stack -> true, null)));
	}
}
