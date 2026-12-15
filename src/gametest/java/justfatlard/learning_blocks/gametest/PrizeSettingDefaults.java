package justfatlard.learning_blocks.gametest;

import com.google.gson.JsonElement;
import justfatlard.learning_blocks.LearningBlocks;
import justfatlard.learning_blocks.reward.PrizeFile;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.settings.SettingsRegistry;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The prize settings on the mod menu page reset to what the prize file ships with. The page keeps a
 * default of its own beside the file's, and when they parted, resetting Payouts a day took the daily
 * cap away instead of putting back 20.
 */
public final class PrizeSettingDefaults implements FabricClientGameTest {
	private static final Map<String, String> PATHS = Map.of(
		"prizes_enabled", "enabled",
		"prizes_daily_cap", "daily_cap",
		"prizes_points", "points.enabled");

	@Override
	public void runTest(ClientGameTestContext context) {
		SettingsRegistry settings = (SettingsRegistry) PandoricalApi.settings();
		List<String> parted = new ArrayList<>();
		PATHS.forEach((key, path) -> {
			var setting = settings.find(LearningBlocks.MOD_ID, key);
			if (setting == null) {
				parted.add(key + " is not on the page");
				return;
			}
			JsonElement shipped = PrizeFile.get(PrizeFile.defaults(), path);
			String file = shipped == null ? "nothing" : shipped.getAsString();
			String page = String.valueOf(setting.fallback());
			if (!page.equals(file)) parted.add(key + " resets to " + page + ", the prize file ships " + path + " as " + file);
		});
		if (!parted.isEmpty()) throw new AssertionError(String.join("; ", parted));
		System.out.println("[learning-blocks-test] prize setting defaults passed");
	}
}
