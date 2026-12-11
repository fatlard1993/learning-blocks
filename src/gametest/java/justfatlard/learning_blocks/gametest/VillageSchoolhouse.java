package justfatlard.learning_blocks.gametest;

import java.util.concurrent.atomic.AtomicBoolean;
import justfatlard.learning_blocks.classroom.Places;
import justfatlard.learning_blocks.classroom.Schoolhouse;
import justfatlard.learning_blocks.classroom.Travel;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Smoke;
import justfatlard.village_builder.building.StructureEntry;
import justfatlard.village_builder.village.VillageNeedsAnalyzer;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A village with Village Builder can build a schoolhouse: one per biome is in its build list, one
 * per village, each goes up through Village Builder's own placement with the class register on its
 * lectern, and the register is a way into the classroom. Clicking it asks, and answering "Go to the
 * classroom" goes in by the ordinary way; a lectern somebody built by hand is only a lectern.
 */
public final class VillageSchoolhouse implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "learning-blocks-justfatlard", session -> {
			if (!FabricLoader.getInstance().isModLoaded("village-builder")) {
				throw new AssertionError("village-builder is not loaded beside the mod: the schoolhouse is not tested");
			}
			BlockPos[] standing = new BlockPos[1];
			// The player is the server's, and only to be asked on its thread.
			session.onServer(server -> standing[0] = session.player().blockPosition());
			BlockPos spawn = standing[0];
			load(session, spawn.offset(-80, 0, 24), spawn.offset(80, 0, 24));
			BlockPos[] register = new BlockPos[1];
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				int index = 0;
				for (String biome : Schoolhouse.BIOMES) {
					Identifier id = Schoolhouse.template(biome);
					StructureEntry entry = justfatlard.village_builder.Main.STRUCTURE_REGISTRY.get(id);
					check(entry != null, "the " + biome + " schoolhouse is not in Village Builder's list");
					check(entry.fitsInBiome(biome) && entry.biomePreferences().size() == 1,
						"the " + biome + " schoolhouse is offered in " + entry.biomePreferences());
					check(entry.limitGroup().equals(Schoolhouse.LIMIT_GROUP) && entry.maxPerVillage() == 1,
						"the " + biome + " schoolhouse is not one per village");
					check(entry.satisfiesNeed(VillageNeedsAnalyzer.VillageNeed.PROFESSION),
						"the " + biome + " schoolhouse does not answer a need for work");

					BlockPos at = spawn.offset(-64 + 32 * index++, 0, 24);
					check(justfatlard.village_builder.Main.BUILDING_MANAGER.placeTemplate(level, at, id, at),
						"Village Builder could not place the " + biome + " schoolhouse");
					BlockPos lectern = null;
					for (BlockPos pos : BlockPos.betweenClosed(at.offset(-12, -4, -12), at.offset(12, 16, 12))) {
						if (level.getBlockEntity(pos) instanceof LecternBlockEntity found) {
							check(lectern == null, "the " + biome + " schoolhouse has two lecterns");
							check(Schoolhouse.isRegister(found.getBook()), "the " + biome + " schoolhouse's lectern holds no register");
							lectern = pos.immutable();
						}
					}
					check(lectern != null, "the " + biome + " schoolhouse has no lectern");
					register[0] = lectern;
				}

				// A lectern built by hand, with a book on it, is a lectern.
				BlockPos plain = spawn.offset(0, 0, -6);
				level.setBlockAndUpdate(plain, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.HAS_BOOK, true));
				check(Schoolhouse.useBlock(session.player(), level, InteractionHand.MAIN_HAND, hit(plain)) == InteractionResult.PASS,
					"a plain lectern was taken for a register");

				// The register asks before anything is set aside, and never opens as a book.
				check(Schoolhouse.useBlock(session.player(), level, InteractionHand.MAIN_HAND, hit(register[0])) == InteractionResult.SUCCESS,
					"clicking the register did not stop the book opening");
				check(PandoricalApi.dialogs().isOpen(session.player()), "clicking the register asked nothing");
				check(!Places.isClassroom(session.player().level()), "clicking the register went in without asking");

				// "Not now" stays; "Go to the classroom" goes in.
				PandoricalApi.dialogs().close(session.player());
				Schoolhouse.answered(session.player(), 1);
				check(!Places.isClassroom(session.player().level()), "\"Not now\" went in");
				Schoolhouse.answered(session.player(), 0);
			});
			Waits.inside(session);
			session.onServer(server -> Travel.leave(session.player()));
			Waits.home(session);
		});
	}

	private static BlockHitResult hit(BlockPos pos) {
		return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
	}

	/** Force-loads the chunks between two corners, and waits until every one of them is in. */
	private static void load(Smoke.Session session, BlockPos from, BlockPos to) {
		int x0 = Math.min(from.getX(), to.getX()) - 16, x1 = Math.max(from.getX(), to.getX()) + 16;
		int z0 = Math.min(from.getZ(), to.getZ()) - 16, z1 = Math.max(from.getZ(), to.getZ()) + 16;
		session.onServer(server -> {
			for (int cx = SectionPos.blockToSectionCoord(x0); cx <= SectionPos.blockToSectionCoord(x1); cx++) {
				for (int cz = SectionPos.blockToSectionCoord(z0); cz <= SectionPos.blockToSectionCoord(z1); cz++) {
					server.overworld().setChunkForced(cx, cz, true);
				}
			}
		});
		AtomicBoolean ready = new AtomicBoolean();
		for (int tries = 0; tries < 120 && !ready.get(); tries++) {
			session.waitTicks(10);
			session.onServer(server -> {
				boolean all = true;
				for (int cx = SectionPos.blockToSectionCoord(x0); cx <= SectionPos.blockToSectionCoord(x1) && all; cx++) {
					for (int cz = SectionPos.blockToSectionCoord(z0); cz <= SectionPos.blockToSectionCoord(z1) && all; cz++) {
						all = server.overworld().hasChunk(cx, cz);
					}
				}
				ready.set(all);
			});
		}
		check(ready.get(), "the ground at " + from + " to " + to + " never loaded");
	}

	private static void check(boolean condition, String failure) {
		if (!condition) throw new AssertionError(failure);
	}
}
