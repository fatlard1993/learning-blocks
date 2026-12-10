package justfatlard.learning_blocks.classroom;

import java.util.Set;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.api.RealmApi;
import justfatlard.pandorical.api.VisitApi;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The classroom, told to Pandorical: a realm that holds a child's own things and is entered and
 * left only by its own way, and a keeper for the visits there, whose way out is the forced way home.
 * Pandorical's crossing guard keeps the edge (no teleport, command or other mod's, crosses it), and
 * tells this mod after the fact about anyone who crossed by another mod's door.
 */
public final class ClassroomKeeper implements VisitApi.Keeper {
	public static final Identifier ID = LearningBlocks.id("classroom");

	private ClassroomKeeper() {}

	public static void register() {
		PandoricalApi.realms().register(RealmApi.Realm.covering(ID, Component.literal("the classroom"), Set.of(Places.CLASSROOM),
			RealmApi.Trait.HOLDS_PACK, RealmApi.Trait.DOORS_ONLY));
		PandoricalApi.visits().register(new ClassroomKeeper());
		PandoricalApi.visits().onLeftRealm((player, realm, from, to) -> {
			if (realm.id().equals(ID)) Travel.leftClassroom(player);
			else if (realm.has(RealmApi.Trait.HOLDS_PACK)) Travel.leftHeldWorld(player);
		});
		PandoricalApi.visits().onEnteredRealm((player, realm, from, to) -> {
			if (realm.id().equals(ID)) Travel.enteredClassroom(player);
		});
	}

	@Override
	public Identifier id() {
		return ID;
	}

	@Override
	public boolean holds(ServerPlayer player) {
		return Visit.of(player) != null;
	}

	/** Home right now, whatever keeps them in: the way {@link Travel#forceHome} takes them. */
	@Override
	public boolean leave(ServerPlayer player, VisitApi.Reason why) {
		if (player.isDeadOrDying()) return false;
		return Travel.forceHome(player);
	}

	/** By choice (a teleport out, offered as leaving), not while lessons keep them; for anything that outranks the classroom, always. */
	@Override
	public boolean mayLeave(ServerPlayer player, VisitApi.Reason why) {
		return why != VisitApi.Reason.PLAYER || Travel.mayLeaveByChoice(player);
	}

	@Override
	public boolean mayCross(ServerPlayer player, ServerLevel to) {
		return Travel.mayCross(player, to);
	}

	@Override
	public @Nullable Component refuseTeleport(ServerPlayer player, ServerLevel to, Vec3 at) {
		String refused = Travel.refuseEntry(player, to);
		return refused == null ? null : Component.literal(refused);
	}
}
