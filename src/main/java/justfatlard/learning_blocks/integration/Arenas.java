package justfatlard.learning_blocks.integration;

import java.lang.reflect.Method;
import justfatlard.learning_blocks.LearningBlocks;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

/**
 * PvP Dimensions, when it is loaded: whether a child is in one of its arenas, and taking them out
 * by its own way out, the one {@code /pvp leave} takes, so their own things, game mode and team
 * come back from it and the game counts them gone, as if they had left. Reached by reflection on
 * its class name, so this mod needs nothing of it to build or run: without it (or with a PvP
 * Dimensions from before it could be asked) nobody is in an arena, and an arena's world holds a
 * child's lessons as any other mod's world does.
 */
public final class Arenas {
	private static final String MOD = "pvp-dimensions-justfatlard";
	private static final String CLASS = "justfatlard.pvp_dimensions.api.Leaving";
	private static Method inArena;
	private static Method takeOut;
	private static boolean looked;

	private Arenas() {
	}

	private static boolean available() {
		if (!looked) {
			looked = true;
			if (FabricLoader.getInstance().isModLoaded(MOD)) {
				try {
					Class<?> leaving = Class.forName(CLASS);
					inArena = leaving.getMethod("inArena", ServerPlayer.class);
					takeOut = leaving.getMethod("takeOut", ServerPlayer.class);
				} catch (ReflectiveOperationException | LinkageError missing) {
					LearningBlocks.LOGGER.warn("[{}] PvP Dimensions is loaded but can't be asked to let a child out of an arena (too old?);"
						+ " learning time waits until they leave", LearningBlocks.MOD_ID);
					inArena = null;
				}
			}
		}
		return inArena != null;
	}

	/** Whether this player is in a PvP Dimensions arena, which is holding them and, in most, their own things. */
	public static boolean holding(ServerPlayer player) {
		if (!available()) return false;
		try {
			return (boolean) inArena.invoke(null, player);
		} catch (ReflectiveOperationException | RuntimeException failed) {
			LearningBlocks.LOGGER.warn("[{}] Asking PvP Dimensions about {} failed", LearningBlocks.MOD_ID, player.getGameProfile().name(), failed);
			return false;
		}
	}

	/** Out of their arena and home to where they stood before it, by PvP Dimensions' own way out. True if they are out. */
	public static boolean takeOut(ServerPlayer player) {
		if (!available()) return false;
		try {
			return (boolean) takeOut.invoke(null, player);
		} catch (ReflectiveOperationException | RuntimeException failed) {
			LearningBlocks.LOGGER.warn("[{}] PvP Dimensions could not take {} out of their arena", LearningBlocks.MOD_ID,
				player.getGameProfile().name(), failed);
			return false;
		}
	}
}
