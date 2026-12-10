package justfatlard.learning_blocks.classroom;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import justfatlard.learning_blocks.Later;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.learning_blocks.editor.Admins;
import justfatlard.learning_blocks.puzzle.Room;
import justfatlard.learning_blocks.puzzle.Rooms;
import justfatlard.learning_blocks.reward.Progress;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.api.RealmApi;
import justfatlard.pandorical.api.VisitApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/**
 * Daily lessons: for a child an operator has scheduled, a number of lessons to finish each day before
 * playing. Kept in {@code config/learning-blocks/schedules.json}, by player UUID with the name alongside, so it
 * can be set while they are offline:
 *
 * <pre>{@code
 * { "timezone": "America/Los_Angeles", "enforce_on_rollover": false,
 *   "players": { "<uuid>": { "name": "Sam", "enabled": true, "lessons": 5, "weekdays": { "saturday": 0 } } } }
 * }</pre>
 *
 * <p>A scheduled child joining with fewer rounds solved today than the day asks for is sent into the
 * classroom by the ordinary {@code /learn send} path, for what is left; rounds solved earlier the
 * same day, visits of their own included, count. A new day starting while they play is enforced at
 * their next login, or with {@code enforce_on_rollover}, after a minute's notice. The time zone is what
 * "a day" means here, and for the prize cap and the daily visit too.
 */
public final class Schedules {
	private Schedules() {}

	public record Entry(String name, boolean enabled, int lessons, Map<DayOfWeek, Integer> weekdays, Map<String, Integer> subjects) {
		public Entry(String name, boolean enabled, int lessons, Map<DayOfWeek, Integer> weekdays) {
			this(name, enabled, lessons, weekdays, Map.of());
		}

		int on(DayOfWeek day) {
			if (!enabled) return 0;
			return Math.max(0, weekdays.getOrDefault(day, lessons));
		}
	}

	private static volatile ZoneId zone = ZoneId.systemDefault();
	private static volatile boolean enforceOnRollover;
	private static final Map<UUID, Entry> entries = new LinkedHashMap<>();
	private static final Map<UUID, String> seenDay = new HashMap<>();
	/** Whose rollover send is on its way, so it is not queued twice. */
	private static final java.util.Set<UUID> pending = new java.util.HashSet<>();
	/**
	 * Whose daily lessons were refused for now (in another mod's world, on loan, dead): tried again
	 * every few seconds that day until they can start, so the day's lessons wait rather than being
	 * lost. By the day they were refused on: a new day is the rollover's to enforce, or not.
	 */
	private static final Map<UUID, String> waiting = new HashMap<>();
	/** Who was sent in for the day's lessons and is waiting on their room: sent once, not again. */
	private static final java.util.Set<UUID> sending = new java.util.HashSet<>();
	/** How long a child held by another mod's visit (an arena, a workshop) is warned before learning time takes them out of it. */
	public static final int ARENA_WARNING_TICKS = 20 * 10;

	public static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("learning-blocks").resolve("schedules.json");
	}

	public static ZoneId zone() {
		return zone;
	}

	public static void useZone(ZoneId zoneId) {
		zone = zoneId;
	}

	public static void useRollover(boolean enforce) {
		enforceOnRollover = enforce;
	}


	public static synchronized void load() {
		entries.clear();
		together.clear();
		unreadable = false;
		skipped.clear();
		zone = ZoneId.systemDefault();
		enforceOnRollover = false;
		Path file = file();
		if (!Files.exists(file)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			if (root.has("timezone")) {
				try {
					zone = ZoneId.of(root.get("timezone").getAsString());
				} catch (RuntimeException e) {
					LearningBlocks.LOGGER.warn("[{}] schedules.json: unknown timezone {}; using the server's", LearningBlocks.MOD_ID, root.get("timezone"));
				}
			}
			enforceOnRollover = root.has("enforce_on_rollover") && root.get("enforce_on_rollover").getAsBoolean();
			JsonObject players = root.has("players") ? root.getAsJsonObject("players") : new JsonObject();
			for (Map.Entry<String, JsonElement> player : players.entrySet()) {
				try {
					JsonObject json = player.getValue().getAsJsonObject();
					Map<DayOfWeek, Integer> weekdays = new EnumMap<>(DayOfWeek.class);
					if (json.has("weekdays")) {
						for (Map.Entry<String, JsonElement> day : json.getAsJsonObject("weekdays").entrySet()) {
							DayOfWeek dow = weekday(day.getKey());
							if (dow != null) weekdays.put(dow, day.getValue().getAsInt());
						}
					}
					if (json.has("together_with")) together.put(UUID.fromString(player.getKey()), UUID.fromString(json.get("together_with").getAsString()));
					Map<String, Integer> subjects = new LinkedHashMap<>();
					if (json.has("subjects")) {
						for (Map.Entry<String, JsonElement> subject : json.getAsJsonObject("subjects").entrySet()) {
							subjects.put(subject.getKey(), Math.max(0, subject.getValue().getAsInt()));
						}
					}
					entries.put(UUID.fromString(player.getKey()), new Entry(json.has("name") ? json.get("name").getAsString() : "",
						!json.has("enabled") || json.get("enabled").getAsBoolean(), json.has("lessons") ? json.get("lessons").getAsInt() : 0, weekdays,
						Map.copyOf(subjects)));
				} catch (RuntimeException e) {
					LearningBlocks.LOGGER.warn("[{}] schedules.json: skipping {}: {}; kept in the file as it is", LearningBlocks.MOD_ID, player.getKey(), e.getMessage());
					skipped.put(player.getKey(), player.getValue());
				}
			}
		} catch (IOException | RuntimeException e) {
			unreadable = true;
			LearningBlocks.LOGGER.error("[{}] Could not read {}; no daily schedules until it reads, and it is left as it is", LearningBlocks.MOD_ID, file, e);
		}
	}

	/** The file would not read: nothing is written over it until it does (a fix, then /learn reload or a restart). */
	private static boolean unreadable;
	/** Entries that would not read, written back exactly as they were. */
	private static final Map<String, JsonElement> skipped = new LinkedHashMap<>();

	private static synchronized void save() {
		if (unreadable) {
			LearningBlocks.LOGGER.error("[{}] {} would not read; not writing over it", LearningBlocks.MOD_ID, file());
			return;
		}
		JsonObject root = new JsonObject();
		root.addProperty("timezone", zone.getId());
		root.addProperty("enforce_on_rollover", enforceOnRollover);
		JsonObject players = new JsonObject();
		for (Map.Entry<UUID, Entry> entry : entries.entrySet()) {
			Entry schedule = entry.getValue();
			JsonObject json = new JsonObject();
			json.addProperty("name", schedule.name());
			json.addProperty("enabled", schedule.enabled());
			json.addProperty("lessons", schedule.lessons());
			if (!schedule.weekdays().isEmpty()) {
				JsonObject days = new JsonObject();
				for (Map.Entry<DayOfWeek, Integer> day : schedule.weekdays().entrySet()) days.addProperty(day.getKey().name().toLowerCase(Locale.ROOT), day.getValue());
				json.add("weekdays", days);
			}
			if (!schedule.subjects().isEmpty()) {
				JsonObject subjects = new JsonObject();
				for (Map.Entry<String, Integer> subject : schedule.subjects().entrySet()) subjects.addProperty(subject.getKey(), subject.getValue());
				json.add("subjects", subjects);
			}
			UUID with = together.get(entry.getKey());
			if (with != null) json.addProperty("together_with", with.toString());
			players.add(entry.getKey().toString(), json);
		}
		for (Map.Entry<String, JsonElement> kept : skipped.entrySet()) if (!players.has(kept.getKey())) players.add(kept.getKey(), kept.getValue());
		root.add("players", players);
		try {
			Files.createDirectories(file().getParent());
			Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(root) + "\n");
		} catch (IOException e) {
			LearningBlocks.LOGGER.error("[{}] Could not write {}", LearningBlocks.MOD_ID, file(), e);
		}
	}

	public static @Nullable DayOfWeek weekday(String name) {
		try {
			return DayOfWeek.valueOf(name.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}


	public static synchronized @Nullable Entry of(UUID player) {
		return entries.get(player);
	}

	public static synchronized Map<UUID, Entry> all() {
		return Map.copyOf(entries);
	}

	private static final Map<UUID, UUID> together = new HashMap<>();

	public static synchronized @Nullable UUID together(UUID player) {
		return together.get(player);
	}

	/** These two learn together at daily lesson time (both get a schedule entry if they had none); null partner for nobody. */
	public static synchronized void setTogether(UUID player, String name, @Nullable UUID other, String otherName) {
		UUID was = together.remove(player);
		if (was != null) together.remove(was, player);
		if (other != null) {
			together.put(player, other);
			together.put(other, player);
			entries.putIfAbsent(other, new Entry(otherName, false, 0, new EnumMap<>(DayOfWeek.class)));
		}
		entries.putIfAbsent(player, new Entry(name, false, 0, new EnumMap<>(DayOfWeek.class)));
		save();
	}

	public static synchronized void refreshName(UUID player, String name) {
		Entry old = entries.get(player);
		if (old == null || old.name().equals(name)) return;
		entries.put(player, new Entry(name, old.enabled(), old.lessons(), old.weekdays(), old.subjects()));
		save();
	}

	public static synchronized void set(UUID player, String name, int lessons) {
		Entry old = entries.get(player);
		// A plain number is that many of any subject: a split set before is gone.
		entries.put(player, new Entry(name, lessons > 0, Math.max(0, lessons), old == null ? new EnumMap<>(DayOfWeek.class) : old.weekdays(), Map.of()));
		save();
	}

	/**
	 * Some of each subject a day ({@code reading} 5, {@code numbers} 5), the day's lessons their sum;
	 * empty for any subject at all. On, if it was off.
	 */
	public static synchronized void setSubjects(UUID player, String name, Map<String, Integer> subjects) {
		Entry old = entries.get(player);
		Map<String, Integer> kept = new LinkedHashMap<>();
		for (Map.Entry<String, Integer> subject : subjects.entrySet()) if (subject.getValue() > 0) kept.put(subject.getKey(), subject.getValue());
		int total = kept.values().stream().mapToInt(Integer::intValue).sum();
		entries.put(player, new Entry(name, total > 0 || old != null && old.enabled(), kept.isEmpty() ? (old == null ? 0 : old.lessons()) : total,
			old == null ? new EnumMap<>(DayOfWeek.class) : old.weekdays(), Map.copyOf(kept)));
		save();
	}

	public static synchronized void setWeekday(UUID player, String name, DayOfWeek day, int lessons) {
		Entry old = entries.get(player);
		Map<DayOfWeek, Integer> weekdays = new EnumMap<>(DayOfWeek.class);
		if (old != null) weekdays.putAll(old.weekdays());
		weekdays.put(day, Math.max(0, lessons));
		entries.put(player, new Entry(name, true, old == null ? 0 : old.lessons(), weekdays, old == null ? Map.of() : old.subjects()));
		save();
	}

	public static synchronized void setWeekendsOff(UUID player, String name, boolean off) {
		Entry old = entries.get(player);
		Map<DayOfWeek, Integer> weekdays = new EnumMap<>(DayOfWeek.class);
		if (old != null) weekdays.putAll(old.weekdays());
		if (off) {
			weekdays.put(DayOfWeek.SATURDAY, 0);
			weekdays.put(DayOfWeek.SUNDAY, 0);
		} else {
			weekdays.remove(DayOfWeek.SATURDAY);
			weekdays.remove(DayOfWeek.SUNDAY);
		}
		entries.put(player, new Entry(name, old != null && old.enabled(), old == null ? 0 : old.lessons(), weekdays, old == null ? Map.of() : old.subjects()));
		save();
	}

	public static boolean weekendsOff(UUID player) {
		Entry entry = of(player);
		return entry != null && Integer.valueOf(0).equals(entry.weekdays().get(DayOfWeek.SATURDAY))
			&& Integer.valueOf(0).equals(entry.weekdays().get(DayOfWeek.SUNDAY));
	}


	public static int required(UUID player, LocalDate date) {
		Entry entry = of(player);
		return entry == null ? 0 : entry.on(date.getDayOfWeek());
	}

	public static int requiredToday(ServerPlayer player) {
		return Math.min(Travel.MOST_LESSONS, required(player.getUUID(), Progress.date()));
	}

	/** Lessons still to do today: the day's number, less the rounds already solved today; or, some of each subject, what each still asks. */
	public static int remaining(ServerPlayer player) {
		Map<String, Integer> each = perSubjectToday(player);
		if (!each.isEmpty()) {
			int left = 0;
			Progress progress = Progress.of(player);
			for (Map.Entry<String, Integer> subject : each.entrySet()) left += Math.max(0, subject.getValue() - progress.doneToday(subject.getKey()));
			return left;
		}
		return Math.max(0, requiredToday(player) - Progress.of(player).doneToday());
	}

	/** What a schedule asking for some of each subject asks today, by subject; empty if it asks for any subject (or nothing) today. */
	public static Map<String, Integer> perSubjectToday(ServerPlayer player) {
		Entry entry = of(player.getUUID());
		if (entry == null || entry.subjects().isEmpty() || requiredToday(player) == 0) return Map.of();
		// Only the subjects this child has on: one turned off can't be done, so it isn't asked for.
		// With none of them on, the day is any subject's lessons, as a plain number would be.
		Map<String, Integer> on = new LinkedHashMap<>();
		for (Map.Entry<String, Integer> subject : entry.subjects().entrySet()) {
			var which = justfatlard.learning_blocks.subject.Subjects.of(subject.getKey());
			if (which != null && justfatlard.learning_blocks.subject.Subjects.on(player, which)) on.put(subject.getKey(), subject.getValue());
		}
		return on;
	}

	public static java.util.List<String> askedButOff(ServerPlayer player) {
		Entry entry = of(player.getUUID());
		if (entry == null) return java.util.List.of();
		java.util.List<String> off = new java.util.ArrayList<>();
		for (String id : entry.subjects().keySet()) {
			var which = justfatlard.learning_blocks.subject.Subjects.of(id);
			if (which != null && !justfatlard.learning_blocks.subject.Subjects.on(player, which)) off.add(id);
		}
		return off;
	}

	/** Whether today's schedule asks this child for anything: the only thing that keeps an operator in. */
	public static boolean scheduledToday(ServerPlayer player) {
		return requiredToday(player) > 0;
	}

	public static boolean metToday(ServerPlayer player) {
		return scheduledToday(player) && remaining(player) == 0;
	}

	/**
	 * A scheduled child with lessons left today, not in the classroom: sent in for what is left, the
	 * ordinary way in, and "Learning time first!" before the first word. True if they were.
	 */
	public static boolean enforce(ServerPlayer player) {
		return enforce(player, false);
	}

	/**
	 * The same, with the child already told learning time is coming ({@code warned}): held by
	 * another mod's visit, taken out of it at once rather than warned first.
	 *
	 * <p>Held by another mod's visit (a PvP Dimensions arena, a Minicraft workshop, a dream), a child
	 * is told it is coming and taken out ten seconds later through {@code PandoricalApi.visits().leave},
	 * by that mod's own way out, so it hands back their own things and, in an arena, counts them gone
	 * from the game as a leave would. That sets them down where they stood before, so the way into the
	 * classroom remembers that spot as home, and the lessons end there. A visit that will not let them
	 * go keeps them, and the lessons wait for them.
	 */
	private static boolean enforce(ServerPlayer player, boolean warned) {
		UUID id = player.getUUID();
		seenDay.put(id, Progress.today());
		boolean wasWaiting = waiting.remove(id) != null;
		int left = remaining(player);
		if (left <= 0 || Visit.of(player) != null) return false;
		// Already sent, their room still going up: this is the same trip, not another.
		if (sending.contains(id)) {
			if (justfatlard.learning_blocks.puzzle.RoomBuilds.waiting(player)) return false;
			sending.remove(id);
		}
		if (player.isDeadOrDying()) {
			waiting.put(id, Progress.today());
			return false;
		}
		String heldIn = heldIn(player);
		if (heldIn != null) {
			if (!warned) {
				if (!pending.add(id)) return false;
				player.sendSystemMessage(Component.literal("Learning time in " + ARENA_WARNING_TICKS / 20
					+ " seconds: you'll be taken out of " + heldIn + "."));
				Later.after(player, ARENA_WARNING_TICKS, p -> {
					pending.remove(p.getUUID());
					enforce(p, true);
				});
				return false;
			}
			// Out by whichever mod holds them, its own way: their things back, home where they stood.
			// One that refuses (or a death) leaves them held, and the lessons wait below.
			if (PandoricalApi.visits().leave(player, VisitApi.Reason.OUTRANKED) == VisitApi.Result.LEFT) {
				player.sendSystemMessage(Component.literal("Learning time: you've been taken out of " + heldIn + "."));
				LearningBlocks.LOGGER.info("[{}] {} was taken out of {} for daily lessons", LearningBlocks.MOD_ID,
					player.getGameProfile().name(), heldIn);
			}
		}
		String refused = Travel.send(player, left, in -> {
			sending.remove(in.getUUID());
			// Paired for daily lessons: in with their partner, if they are already learning.
			UUID with = together(in.getUUID());
			ServerPlayer partner = with == null ? null : in.level().getServer().getPlayerList().getPlayer(with);
			Room theirs = partner == null ? null : Rooms.of(partner);
			if (theirs != null && !theirs.leaving()) {
				String moved = Travel.readWith(in, theirs);
				if (moved != null) LearningBlocks.LOGGER.info("[{}] {} could not join {} for daily lessons: {}", LearningBlocks.MOD_ID,
					in.getGameProfile().name(), partner.getGameProfile().name(), moved);
			}
			Rooms.learningTime(in);
			Progress.of(in).lessonNote(in, "daily lessons: " + left + " to go today");
			LearningBlocks.LOGGER.info("[{}] {} has {} of today's {} lessons to read first", LearningBlocks.MOD_ID, in.getGameProfile().name(), left,
				requiredToday(in));
		});
		if (refused == null && Visit.of(player) == null) sending.add(id);
		if (refused != null) {
			waiting.put(player.getUUID(), Progress.today());
			if (!wasWaiting) {
				// Told once, plainly, and tried again until it can start: the day's lessons wait for them.
				player.sendSystemMessage(Component.literal(Places.heldElsewhere(player.level())
					? "Learning time is waiting for you: it starts when you leave this world."
					: "Learning time is waiting for you (" + refused + "): it starts as soon as it can."));
				LearningBlocks.LOGGER.info("[{}] {}'s daily lessons wait: {}", LearningBlocks.MOD_ID, player.getGameProfile().name(), refused);
			}
			return false;
		}
		return true;
	}

	/**
	 * Now and then: a day that turned while a scheduled child plays. By default nothing happens until
	 * their next login; with {@code enforce_on_rollover}, a minute's notice, then in they go.
	 */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 0) return;
		String today = Progress.today();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			// Refused before: tried again, and in they go once nothing stands in the way.
			String refusedOn = waiting.get(player.getUUID());
			if (refusedOn != null && !refusedOn.equals(today)) waiting.remove(player.getUUID());
			else if (refusedOn != null && !pending.contains(player.getUUID())) enforce(player);
			String seen = seenDay.put(player.getUUID(), today);
			if (seen == null || seen.equals(today) || !enforceOnRollover) continue;
			if (remaining(player) <= 0 || Visit.of(player) != null || !pending.add(player.getUUID())) continue;
			player.sendSystemMessage(Component.literal("It's a new day! Learning time starts in a minute"
				+ (heldIn(player) instanceof String heldIn ? ": you'll be taken out of " + heldIn + "." : ".")));
			Later.after(player, 20 * 60, p -> {
				pending.remove(p.getUUID());
				enforce(p, true);
			});
		}
	}

	public static void rememberDay(ServerPlayer player, String day) {
		seenDay.put(player.getUUID(), day);
	}

	public static void forget(UUID player) {
		seenDay.remove(player);
		pending.remove(player);
		waiting.remove(player);
		sending.remove(player);
	}

	/**
	 * The world stopped. A pending child is let out of it only by the minute's job, which stopping
	 * drops: left behind, they were never told of a new day in the next world in the same game.
	 */
	public static void clearSeen() {
		seenDay.clear();
		pending.clear();
		waiting.clear();
		sending.clear();
	}

	/** Whether this player's daily lessons were refused for now and are waiting to start. */
	public static boolean waiting(ServerPlayer player) {
		return waiting.containsKey(player.getUUID());
	}

	/**
	 * Where another mod's visit holds this player (an arena, a workshop, a dream), named for them, or
	 * null when nobody but the classroom does: by Pandorical's keepers, so any mod's visit is left
	 * the same way.
	 */
	static @Nullable String heldIn(ServerPlayer player) {
		VisitApi.Keeper keeper = PandoricalApi.visits().heldBy(player);
		if (keeper == null || keeper.id().equals(ClassroomKeeper.ID)) return null;
		RealmApi.Realm realm = PandoricalApi.realms().of(player.level().dimension());
		return realm != null ? realm.name().getString() : "the world you're visiting";
	}

	public static boolean mayLeave(ServerPlayer player) {
		return Admins.may(player) && !scheduledToday(player);
	}
}
