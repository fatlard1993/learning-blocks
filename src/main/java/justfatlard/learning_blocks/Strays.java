package justfatlard.learning_blocks;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.Entity;

/** Clouds, props and feelings read back from disk, taken away at the end of the tick: not while the world is still taking them in. */
public final class Strays {
	private Strays() {}

	private static final List<Entity> found = new ArrayList<>();

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (Entity stray : found) Safely.run("Taking a stray away", stray::discard);
			found.clear();
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> found.clear());
	}

	public static void add(Entity stray) {
		found.add(stray);
	}
}
