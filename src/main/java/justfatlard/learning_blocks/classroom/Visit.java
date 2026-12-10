package justfatlard.learning_blocks.classroom;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.pandorical.api.Home;
import justfatlard.pandorical.api.Pack;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * A child's time in the classroom, kept on the player: where they came from, and everything that
 * was set aside on the way in so it could be handed back on the way out, as a Pandorical
 * {@link Pack}: the pack, the pointer and the little crafting grid, the slots other mods add,
 * experience, effects, health and hunger, and the game mode.
 *
 * <p>On the player, persistent and carried through deaths, because the pack and its stash must
 * never disagree: the player's own save holds both, written together, so a crash between the two
 * doors can lose neither and double neither.
 *
 * <p>Saved with the field names this mod always used ({@code kit}, {@code experience},
 * {@code game_mode}, {@code effects}, {@code vitals}), which the pack reads, so a visit begun before
 * the pack moved to Pandorical comes home the same.
 *
 * <p>Prizes earned inside wait here too, never in the classroom inventory: they are saved in the
 * same record as the stash, so there is no moment at which a prize exists in two places or none.
 * They are handed over only after the stash is back, at home, by whichever way the visit ends.
 */
public record Visit(Home home, Pack pack, List<ItemStack> prizes, int prizeXp, int lessons) {

	/** What the way in puts aside. */
	public static final Set<Pack.Part> PARTS = Set.copyOf(EnumSet.of(Pack.Part.INVENTORY, Pack.Part.HANDS, Pack.Part.ADDED_SLOTS,
		Pack.Part.XP, Pack.Part.EFFECTS, Pack.Part.VITALS, Pack.Part.GAME_MODE));

	/** One inventory slot and what was in it, armour and off hand included. */
	public record Slot(int slot, ItemStack stack) {
		public static final Codec<Slot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("slot").forGetter(Slot::slot),
			// One item this server cannot read never takes the rest of the stash with it.
			LenientItems.CODEC.fieldOf("item").forGetter(Slot::stack)
		).apply(instance, Slot::new));
	}

	public static final Codec<Visit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Home.CODEC.fieldOf("home").forGetter(Visit::home),
		Pack.mapCodec("kit").forGetter(Visit::pack),
		// Absent on visits begun before prizes existed, which have none waiting.
		LenientItems.CODEC.listOf().optionalFieldOf("prizes", List.of()).forGetter(Visit::prizes),
		Codec.INT.optionalFieldOf("prize_xp", 0).forGetter(Visit::prizeXp),
		// Lessons an operator sent this child for, still to do before the portal opens.
		Codec.INT.optionalFieldOf("lessons", 0).forGetter(Visit::lessons)
	).apply(instance, Visit::new));

	public static final AttachmentType<Visit> ATTACHMENT = AttachmentRegistry.<Visit>builder()
		.persistent(CODEC)
		.copyOnDeath()
		.buildAndRegister(LearningBlocks.id("visit"));

	/** Loads the class, which is what registers the attachment; it must happen at init. */
	public static void init() {}

	public static @Nullable Visit of(ServerPlayer player) {
		return player.getAttached(ATTACHMENT);
	}

	public static void set(ServerPlayer player, @Nullable Visit visit) {
		if (visit == null) player.removeAttached(ATTACHMENT);
		else player.setAttached(ATTACHMENT, visit);
	}

	/** Everything the way in takes, put aside, and those parts emptied: the visit to write. */
	public static Visit take(ServerPlayer player) {
		Home home = Home.of(player);
		return new Visit(home, Pack.take(player, PARTS), List.of(), 0, 0);
	}

	/**
	 * A visit recording what the player has now, taking nothing: for tests that stand a visit up
	 * around a player who keeps what they hold.
	 */
	public static Visit snapshot(ServerPlayer player) {
		List<Pack.Slot> items = new ArrayList<>();
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (!stack.isEmpty()) items.add(new Pack.Slot(slot, stack.copy()));
		}
		ItemStack carried = player.containerMenu.getCarried();
		if (!carried.isEmpty()) items.add(new Pack.Slot(Pack.CURSOR, carried.copy()));
		var grid = player.inventoryMenu.getCraftSlots();
		for (int i = 0; i < grid.getContainerSize(); i++) {
			if (!grid.getItem(i).isEmpty()) items.add(new Pack.Slot(Pack.CRAFTING - i, grid.getItem(i).copy()));
		}
		List<MobEffectInstance> effects = new ArrayList<>();
		for (MobEffectInstance effect : player.getActiveEffects()) effects.add(new MobEffectInstance(effect));
		Pack pack = new Pack(PARTS, items, List.of(), Pack.Experience.of(player), effects, Pack.Vitals.of(player),
			player.gameMode().getName(), Pack.Flight.NONE);
		return new Visit(Home.of(player), pack, List.of(), 0, 0);
	}

	public Visit withPrizes(List<ItemStack> more, int moreXp) {
		List<ItemStack> all = new ArrayList<>(prizes);
		for (ItemStack stack : more) if (!stack.isEmpty()) all.add(stack.copy());
		return new Visit(home, pack, List.copyOf(all), prizeXp + moreXp, lessons);
	}

	public Visit withLessons(int remaining) {
		return new Visit(home, pack, prizes, prizeXp, Math.max(0, remaining));
	}

	public boolean hasPrizes() {
		return !prizes.isEmpty() || prizeXp > 0;
	}

	public static List<Slot> pack(ServerPlayer player) {
		List<Slot> slots = new ArrayList<>();
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (!stack.isEmpty()) slots.add(new Slot(slot, stack.copy()));
		}
		return List.copyOf(slots);
	}

	public static void clearHands(ServerPlayer player) {
		player.containerMenu.setCarried(ItemStack.EMPTY);
		player.inventoryMenu.getCraftSlots().clearContent();
		player.inventoryMenu.slotsChanged(player.inventoryMenu.getCraftSlots());
	}

	public static void lay(ServerPlayer player, List<Slot> slots) {
		Inventory inventory = player.getInventory();
		for (Slot slot : slots) {
			ItemStack stack = slot.stack().copy();
			if (slot.slot() >= 0 && slot.slot() < inventory.getContainerSize() && inventory.getItem(slot.slot()).isEmpty()) {
				inventory.setItem(slot.slot(), stack);
			} else {
				inventory.placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
			}
		}
	}
}
