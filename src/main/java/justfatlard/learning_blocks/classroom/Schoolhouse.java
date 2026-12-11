package justfatlard.learning_blocks.classroom;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.pandorical.api.DialogApi;
import justfatlard.pandorical.api.PandoricalApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A village schoolhouse, and the class register on its lectern, which is a door into the classroom.
 *
 * <p>Village Builder builds the schoolhouse when it is installed: one template per village biome
 * ({@code generate_schoolhouse.py} writes them), all five in one limit group so a village has one
 * school. The lectern is a librarian's job site, so the village gets a teacher too.
 *
 * <p>The register is a book and quill marked with custom data the template writes. Clicking it asks
 * first (going in puts everything the player carries aside, which nobody should do by brushing past
 * a lectern) and then goes the one way in there is, {@link Travel#enter}, exactly as {@code /learn}
 * does. A lectern somebody builds by hand has no mark, so only a schoolhouse's leads anywhere.
 *
 * <p>Village Builder is reached by reflection, as village-mail and poopsmith reach it: nothing here
 * names one of its types, so the mod builds and runs without it.
 */
public final class Schoolhouse {
	private Schoolhouse() {}

	public static final String[] BIOMES = {"plains", "taiga", "snowy", "savanna", "desert"};

	/** Every schoolhouse counts against this, so a village has one. */
	public static final String LIMIT_GROUP = LearningBlocks.MOD_ID + ":schoolhouse";

	/** The custom data on the register: keep in step with generate_schoolhouse.py. */
	static final String REGISTER_KEY = LearningBlocks.MOD_ID;
	static final String REGISTER_VALUE = "class_register";

	/** The template is 11 by 9; a building turned a quarter needs the longer side both ways. */
	private static final int CLEARANCE = 11;

	public static Identifier template(String biome) {
		return Identifier.fromNamespaceAndPath(LearningBlocks.MOD_ID, "schoolhouse_" + biome);
	}

	/** Whether this is a class register: the book a schoolhouse's lectern holds. */
	public static boolean isRegister(ItemStack book) {
		CustomData data = book.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().getString(REGISTER_KEY).map(REGISTER_VALUE::equals).orElse(false);
	}

	/**
	 * A click on a lectern holding the register asks whether to go to the classroom, and the book
	 * is never opened or taken. Anything else passes.
	 */
	public static InteractionResult useBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
		if (!(level.getBlockEntity(hit.getBlockPos()) instanceof LecternBlockEntity lectern) || !isRegister(lectern.getBook())) {
			return InteractionResult.PASS;
		}
		if (hand == InteractionHand.MAIN_HAND) ask(serverPlayer);
		return InteractionResult.SUCCESS;
	}

	private static void ask(ServerPlayer player) {
		if (Places.isClassroom(player.level())) return;
		PandoricalApi.dialogs().open(player, new DialogApi.Dialog("Class Register",
				"The classroom is through here. Everything you carry is kept safe while you are there, "
					+ "and handed back when you come out.",
				null, new DialogApi.Choice("Go to the classroom", "#5CC85C", null), null,
				List.of(DialogApi.Choice.of("Not now"))),
			Schoolhouse::answered);
	}

	/** The register's question answered: the first answer goes in, anything else stays. */
	public static void answered(ServerPlayer player, int index) {
		if (index != 0) return;
		String refused = Travel.enter(player);
		if (refused != null) player.sendSystemMessage(Component.literal(refused));
	}

	/** Puts the schoolhouse in Village Builder's list, if Village Builder is here. */
	public static void register() {
		if (!FabricLoader.getInstance().isModLoaded("village-builder")) return;

		try {
			Class<?> api = Class.forName("justfatlard.village_builder.api.VillageBuilderAPI");
			Class<?> needs = Class.forName("justfatlard.village_builder.village.VillageNeedsAnalyzer$VillageNeed");
			@SuppressWarnings({"unchecked", "rawtypes"})
			Object profession = Enum.valueOf((Class) needs, "PROFESSION");
			@SuppressWarnings({"unchecked", "rawtypes"})
			Object prosperity = Enum.valueOf((Class) needs, "PROSPERITY");
			Constructor<?> requirement = Class.forName(
				"justfatlard.village_builder.building.StructureType$MaterialRequirement")
				.getDeclaredConstructor(Item.class, int.class);
			Method registerLimited = api.getMethod("registerStructurePersistent",
				Identifier.class, String.class, Set.class, List.class, Set.class, int.class, String.class, int.class);

			for (String biome : BIOMES) {
				List<Object> requirements = new ArrayList<>();
				for (Map.Entry<Item, Integer> each : materials(biome).entrySet()) {
					requirements.add(requirement.newInstance(each.getKey(), each.getValue()));
				}
				registerLimited.invoke(null, template(biome), "Schoolhouse", Set.of(profession, prosperity),
					requirements, Set.of(biome), CLEARANCE, LIMIT_GROUP, 1);
			}
			LearningBlocks.LOGGER.info("[{}] Registered the schoolhouse with Village Builder, {} biomes",
				LearningBlocks.MOD_ID, BIOMES.length);
		} catch (ReflectiveOperationException | LinkageError e) {
			LearningBlocks.LOGGER.warn("[{}] Village Builder is installed but its structure API is not the one expected; "
				+ "villages will not build schoolhouses ({})", LearningBlocks.MOD_ID, e.toString());
		}
	}

	/**
	 * What the builders gather, roughly what each biome's template is made of: the roof's stairs and
	 * slabs counted as the planks they are cut from, the bookshelves' books as leather, the board as
	 * terracotta, the lanterns as iron.
	 */
	static Map<Item, Integer> materials(String biome) {
		Map<Item, Integer> m = new LinkedHashMap<>();
		switch (biome) {
			case "taiga" -> {
				m.put(Items.COBBLESTONE, 56);
				m.put(Items.SPRUCE_PLANKS, 180);
				m.put(Items.SPRUCE_LOG, 48);
			}
			case "snowy" -> {
				m.put(Items.SPRUCE_PLANKS, 240);
				m.put(Items.SPRUCE_LOG, 48);
			}
			case "savanna" -> {
				m.put(Items.TERRACOTTA, 56);
				m.put(Items.ACACIA_PLANKS, 180);
				m.put(Items.ACACIA_LOG, 48);
			}
			case "desert" -> {
				m.put(Items.SANDSTONE, 200);
				m.put(Items.JUNGLE_PLANKS, 12);
			}
			default -> {
				m.put(Items.COBBLESTONE, 56);
				m.put(Items.OAK_PLANKS, 180);
				m.put(Items.OAK_LOG, 48);
			}
		}
		if (!biome.equals("desert")) m.put(Items.GLASS_PANE, 6);
		m.merge(Items.TERRACOTTA, 10, Integer::sum);
		m.put(Items.LEATHER, 6);
		m.put(Items.IRON_INGOT, 2);
		return m;
	}
}
