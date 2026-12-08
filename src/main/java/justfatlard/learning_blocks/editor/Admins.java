package justfatlard.learning_blocks.editor;

import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.commands.CommandPermissionLevels;
/** Who may change what learning pays: operators, the same as {@code /learn reload}. */
public final class Admins {
	private Admins() {}

	public static boolean may(ServerPlayer player) {
		return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.createCommandSourceStack().permissions());
	}
}
