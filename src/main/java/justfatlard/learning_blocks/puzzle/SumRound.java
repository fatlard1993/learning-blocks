package justfatlard.learning_blocks.puzzle;

import java.util.ArrayList;
import java.util.List;
import justfatlard.learning_blocks.ForTests;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.learning_blocks.Later;
import justfatlard.learning_blocks.narration.CaptionLine;
import justfatlard.learning_blocks.narration.Narration;
import justfatlard.learning_blocks.numbers.NumberBlock;
import justfatlard.learning_blocks.numbers.NumberCourse;
import justfatlard.learning_blocks.subject.Numbers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Adding and taking away, with real things: creatures pop out of the button, then more come (or
 * some go home), and the board shows it as a number sentence, 3 + 1 = _, its gap filled with the
 * tile picked from three. "Here are three pigs. One more comes! How many now?"
 *
 * <p>A wrong pick tells the story again, each group glowing as it is named, rather than counting
 * the answer aloud: the counting is the child's to do. Right, everything left is counted, and the
 * sentence read: "three plus one equals four".
 *
 * <p>Targets: {@code small} (up to 5 in all) and {@code big} (6 to 10); items {@code numbers:add:small}
 * and so on.
 */
public final class SumRound extends NumbersRound {
	private final boolean add;
	private final int first;
	private final int change;
	private final int answer;
	private final Counting.What what;
	private final List<Entity> firstOnes = new ArrayList<>();
	private final List<Entity> changed = new ArrayList<>();
	private boolean happened;

	public SumRound(Room room, NumberCourse.Kind kind, String size, int stage, RandomSource random) {
		super(room, kind, size, stage, random);
		this.add = kind == NumberCourse.Kind.ADD;
		boolean big = size.equals("big");
		if (add) {
			int total = big ? 6 + random.nextInt(5) : 2 + random.nextInt(4);
			this.change = 1 + random.nextInt(Math.min(4, total - 1));
			this.first = total - change;
			this.answer = total;
		} else {
			this.first = big ? 6 + random.nextInt(5) : 2 + random.nextInt(4);
			this.change = 1 + random.nextInt(Math.min(4, first - 1));
			this.answer = first - change;
		}
		this.what = Counting.What.CREATURES.get(random.nextInt(Counting.What.CREATURES.size()));
		tiles(answer, 0, 10);
	}

	@ForTests
	public int first() {
		return first;
	}

	@ForTests
	public int change() {
		return change;
	}

	@ForTests
	public int sum() {
		return answer;
	}

	@ForTests
	public boolean happened() {
		return happened;
	}

	private BlockPos sentence(int i) {
		return layout.rowSpot(i, 5);
	}

	@Override
	protected BlockPos tileGap() {
		return sentence(4);
	}

	@Override
	protected void board() {
		set(sentence(0), LearningBlocks.NUMBER.showing(first));
		set(sentence(1), LearningBlocks.NUMBER.showing(add ? NumberBlock.PLUS : NumberBlock.MINUS));
		set(sentence(2), LearningBlocks.NUMBER.showing(change));
		set(sentence(3), LearningBlocks.NUMBER.showing(NumberBlock.EQUALS));
		set(sentence(4), LearningBlocks.BOARD_LETTER.showing(Letter.BLANK));
	}

	@Override
	protected void started(ServerPlayer player) {
		int all = add ? first + change : first;
		List<Vec3> spots = new ArrayList<>();
		for (int i = 0; i < all; i++) spots.add(Counting.spot(layout, i, all));
		firstOnes.addAll(Counting.dispense(this, player, what, first, spots.subList(0, first), 4, null, 0.5F));
	}

	/** The more that come out of the button, or the ones that go back into it: once, the first time the story is told. */
	private void happen(ServerPlayer player) {
		if (happened) return;
		happened = true;
		if (add) {
			int all = first + change;
			for (int i = 0; i < change; i++) {
				Entity thing = Counting.make(level, what, 0.5F);
				if (thing == null) continue;
				changed.add(thing);
				Counting.fly(this, player, thing, Counting.spot(layout, first + i, all), i * 4, null);
			}
			return;
		}
		// The last ones out go home first, back into the button.
		for (int i = 0; i < change && i < firstOnes.size(); i++) {
			Entity thing = firstOnes.get(firstOnes.size() - 1 - i);
			changed.add(thing);
			goHome(player, thing, i * 4);
		}
	}

	private void goHome(ServerPlayer player, Entity thing, int delay) {
		Vec3 from = thing.position();
		Vec3 to = layout.mouth().add(0, -0.4, 0);
		int flight = Dispenser.FLIGHT;
		for (int t = 1; t <= flight; t++) {
			double f = t / (double) flight;
			Vec3 at = from.lerp(to, f).add(0, Math.sin(Math.PI * f) * 1.1, 0);
			boolean last = t == flight;
			Later.after(player, delay + t, p -> {
				if (room.subjectRound != this || !thing.isAlive()) return;
				thing.setNoGravity(true);
				thing.snapTo(at.x, at.y, at.z, thing.getYRot(), 0);
				if (last) {
					level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 4, 0.08, 0.08, 0.08, 0.02);
					thing.discard();
				}
			});
		}
	}

	/** Those still standing: everything for adding, the ones that stayed for taking away. */
	private List<Entity> left() {
		List<Entity> out = new ArrayList<>(firstOnes);
		if (add) out.addAll(changed);
		else out.removeAll(changed);
		return out;
	}

	private Narration glowing(Narration narration, String clip, String label, List<Entity> ones, CaptionLine caption) {
		narration.say(clip, label, p -> ones.forEach(one -> Counting.glow(one, true)), caption, 2);
		return narration.then(label + ":off", p -> ones.forEach(one -> Counting.glow(one, false)), 2);
	}

	@Override
	public Narration ask(Narration narration) {
		if (!happened) {
			line(narration, "phrase/here_are", "Here are");
			narration.say(NumberBlock.soundOf(first), "first:" + first, p -> {}, CaptionLine.plain(Numbers.word(first)), 1);
			narration.say(what.clip(), "what:" + what.plural, p -> {}, CaptionLine.plain(what.plural + "."), Narration.GAP);
			narration.say(NumberBlock.soundOf(change), "change:" + change, this::happen, CaptionLine.plain(Numbers.word(change)), 1);
			line(narration, add ? (change == 1 ? "phrase/more_comes" : "phrase/more_come") : (change == 1 ? "phrase/goes_home" : "phrase/go_home"),
				add ? (change == 1 ? "more comes!" : "more come!") : (change == 1 ? "goes home!" : "go home!"));
			narration.then("settled", p -> {}, Counting.dispenseTicks(change, 4));
		}
		return line(narration, add ? "phrase/how_many_now" : "phrase/how_many_left", add ? "How many now?" : "How many are left?");
	}

	@Override
	protected void tellWrong(ServerPlayer player, Choice picked, Narration telling) {
		super.tellWrong(player, picked, telling);
		if (add) {
			glowing(telling, NumberBlock.soundOf(first), "again:first", firstOnes, CaptionLine.plain(Numbers.word(first) + " " + what.plural));
			line(telling, "phrase/and", "and");
			glowing(telling, NumberBlock.soundOf(change), "again:more", changed, CaptionLine.plain(Numbers.word(change) + " more"));
			return;
		}
		glowing(telling, "phrase/these_are_left", "again:left", left(), CaptionLine.plain("These are left."));
	}

	@Override
	protected void tellRight(ServerPlayer player, Choice picked, Narration telling) {
		line(telling, "phrase/count_with_me", "Let's count them!");
		Counting.chant(telling, answer, left(), false);
		read(telling, List.of(String.valueOf(first), add ? "plus" : "minus", String.valueOf(change), "equals", String.valueOf(answer)));
	}

	@Override
	protected void showRight(ServerPlayer player, Choice right) {
		set(sentence(4), LearningBlocks.NUMBER.showing(answer));
	}
}
