package ivangeevo.btx.impl.achievement;

import ivangeevo.btx.api.achievement.CompiledScene;
import ivangeevo.btx.api.achievement.Heightmap;
import ivangeevo.btx.api.achievement.Pos;
import ivangeevo.btx.api.achievement.ScenePage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.achievements.ScreenAchievements;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.render.font.FontRenderer;
import org.lwjgl.input.Keyboard;

public final class SceneDebug {
	private static final boolean ENABLED = FabricLoader.getInstance().isDevelopmentEnvironment() || Boolean.getBoolean("btx.sceneDebug");
	private static final int GRID = 0x18FFFFFF;
	private static final int GRID_MAJOR = 0x40FFFFFF;
	private static final int SURFACE = 0xC0FFFF00;
	private static final int REGION = 0xC0FF8800;
	private static final int MARKER = 0xE0FF00FF;
	private static final int NODE = 0xC000FFFF;

	private static boolean overlay;

	private SceneDebug() {}

	public static boolean isEnabled() {
		return ENABLED;
	}

	public static boolean isOverlayOn() {
		return ENABLED && overlay;
	}

	public static boolean keyPressed(ScreenAchievements screen, ScenePage page, int keyCode) {
		if (!ENABLED) {
			return false;
		}
		if (keyCode == Keyboard.KEY_G) {
			overlay = !overlay;
			return true;
		}
		if (keyCode == Keyboard.KEY_R) {
			SceneRuntime.recompile(screen, page);
			return true;
		}
		if (keyCode == Keyboard.KEY_N) {
			page.reseed();
			SceneRuntime.recompile(screen, page);
			return true;
		}
		return false;
	}

	public static void draw(ScreenAchievements screen, ScenePage page, CompiledScene scene, SceneFrame frame) {
		FontRenderer font = Minecraft.getMinecraft().font;
		double tile = frame.tileSize();
		int firstX = (int) Math.floor(frame.tileX(frame.left()));
		int lastX = (int) Math.ceil(frame.tileX(frame.left() + frame.width()));
		int firstY = (int) Math.floor(frame.tileY(frame.top()));
		int lastY = (int) Math.ceil(frame.tileY(frame.top() + frame.height()));

		for (int x = firstX; x <= lastX; x++) {
			double sx = frame.screenX(x * 16.0);
			boolean major = Math.floorMod(x, 4) == 0;
			rect(screen, frame, sx, frame.top(), sx + 1, frame.top() + frame.height(), major ? GRID_MAJOR : GRID);
			if (major) {
				label(screen, font, frame, String.valueOf(x), sx + 2, frame.top() + 2, 0xFFFFFF);
			}
		}
		for (int y = firstY; y <= lastY; y++) {
			double sy = frame.screenY(y * 16.0);
			boolean major = Math.floorMod(y, 4) == 0;
			rect(screen, frame, frame.left(), sy, frame.left() + frame.width(), sy + 1, major ? GRID_MAJOR : GRID);
			if (major) {
				label(screen, font, frame, String.valueOf(y), frame.left() + 2, sy + 2, 0xFFFFFF);
			}
		}

		for (Heightmap surface : scene.surfaces()) {
			for (int x = firstX; x <= lastX; x++) {
				double sx = frame.screenX(x * 16.0);
				double sy = frame.screenY(surface.at(x) * 16.0);
				rect(screen, frame, sx, sy, sx + tile, sy + 2, SURFACE);
			}
		}

		for (CompiledScene.Region region : scene.regions()) {
			double x1 = frame.screenX(region.x() * 16.0);
			double y1 = frame.screenY(region.y() * 16.0);
			double x2 = frame.screenX((region.x() + region.width()) * 16.0);
			double y2 = frame.screenY((region.y() + region.height()) * 16.0);
			outline(screen, frame, x1, y1, x2, y2, REGION);
			label(screen, font, frame, region.label() + " " + region.x() + "," + region.y(), x1 + 2, y1 + 2, REGION & 0xFFFFFF);
		}

		for (CompiledScene.Marker marker : scene.markers()) {
			tileBox(screen, font, frame, marker.pos(), marker.label(), MARKER);
		}

		for (AchievementPage.AchievementEntry entry : page.getAchievementEntries()) {
			Pos pos = page.nodeTile(entry.achievement);
			double x1 = frame.screenX(pos.x() * 16.0);
			double y1 = frame.screenY(pos.y() * 16.0);
			outline(screen, frame, x1, y1, x1 + tile, y1 + tile, NODE);
		}

		label(screen, font, frame, "seed " + scene.seed() + "  [G] overlay  [R] rebuild  [N] reseed", frame.left() + 2, frame.top() + frame.height() - 10, 0xFFFFFF);
	}

	private static void tileBox(ScreenAchievements screen, FontRenderer font, SceneFrame frame, Pos pos, String text, int color) {
		double x1 = frame.screenX(pos.x() * 16.0);
		double y1 = frame.screenY(pos.y() * 16.0);
		double size = frame.tileSize();
		outline(screen, frame, x1, y1, x1 + size, y1 + size, color);
		label(screen, font, frame, text + " " + pos.x() + "," + pos.y(), x1 + size + 2, y1, color & 0xFFFFFF);
	}

	private static void outline(ScreenAchievements screen, SceneFrame frame, double x1, double y1, double x2, double y2, int color) {
		rect(screen, frame, x1, y1, x2, y1 + 1, color);
		rect(screen, frame, x1, y2 - 1, x2, y2, color);
		rect(screen, frame, x1, y1, x1 + 1, y2, color);
		rect(screen, frame, x2 - 1, y1, x2, y2, color);
	}

	private static void rect(ScreenAchievements screen, SceneFrame frame, double x1, double y1, double x2, double y2, int color) {
		double cx1 = Math.max(x1, frame.left());
		double cy1 = Math.max(y1, frame.top());
		double cx2 = Math.min(x2, frame.left() + frame.width());
		double cy2 = Math.min(y2, frame.top() + frame.height());
		if (cx2 > cx1 && cy2 > cy1) {
			screen.drawRectDouble(cx1, cy1, cx2, cy2, color);
		}
	}

	private static void label(ScreenAchievements screen, FontRenderer font, SceneFrame frame, String text, double x, double y, int color) {
		if (frame.contains((int) x, (int) y) && frame.contains((int) x, (int) y + 8)) {
			screen.drawStringShadow(font, text, (int) x, (int) y, color);
		}
	}
}