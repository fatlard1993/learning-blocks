package justfatlard.learning_blocks.gametest;

import java.util.ArrayList;
import java.util.List;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.learning_blocks.plush.Plush;
import justfatlard.learning_blocks.plush.Plushies;
import justfatlard.learning_blocks.toy.Toy;
import justfatlard.learning_blocks.toy.Toys;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Everything the mod gives a player sits in Functional Blocks by the nearest thing vanilla has:
 * the letter and number tiles straight after the lectern, the props after the decorated pot, the
 * toys and then the plushies after the last copper golem statue. No creative tab of its own.
 */
public final class CreativeTabPlacing implements FabricClientGameTest {
	private static final List<String> PROPS = List.of("bin", "tub", "box", "jar", "fan", "mop", "corn", "mug", "desk", "fork");

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, LearningBlocks.MOD_ID, session -> {
			List<Item> figures = new ArrayList<>();
			for (Toy toy : Toy.values()) figures.add(Toys.item(toy));
			for (Plush plush : Plush.values()) figures.add(Plushies.item(plush));
			CreativePlacing.check(session, LearningBlocks.MOD_ID)
				.after(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LECTERN, LearningBlocks.LETTER_ITEM, LearningBlocks.NUMBER_ITEM)
				.after(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.DECORATED_POT, PROPS.stream().map(CreativeTabPlacing::prop).toArray(Item[]::new))
				.after(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.COPPER_GOLEM_STATUE.waxed().oxidized(), figures.toArray(Item[]::new))
				.verify();
		});
		System.out.println("[learning-blocks test] PASSED CreativeTabPlacing");
	}

	private static Item prop(String name) {
		var id = LearningBlocks.id(name);
		if (!BuiltInRegistries.ITEM.containsKey(id)) throw new AssertionError(id + " is not registered");
		return BuiltInRegistries.ITEM.getValue(id);
	}
}
