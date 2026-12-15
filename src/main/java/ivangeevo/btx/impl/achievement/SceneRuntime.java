package ivangeevo.btx.impl.achievement;

import ivangeevo.btx.api.achievement.CompiledScene;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.ScenePage;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.client.gui.achievements.ScreenAchievements;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.lang.I18n;
import org.jetbrains.annotations.Nullable;

public final class SceneRuntime {
	private static @Nullable SceneFrame frame;
	private static @Nullable SceneObject<?> hovered;

	private SceneRuntime() {}

	public static void onInit(ScreenAchievements screen, ScenePage page) {
		recompile(screen, page);
	}

	public static void onTick(ScreenAchievements screen, ScenePage page) {
		if (page.isStale()) {
			recompile(screen, page);
		}
	}

	public static void recompile(ScreenAchievements screen, ScenePage page) {
		SceneRenderer.clearCache();
		page.compile();
		hovered = null;
		screen.lastTileX = Integer.MIN_VALUE;
	}

	public static void renderBackground(ScreenAchievements screen, ScenePage page, int left, int top, int width, int height, double zoom, double shiftX, double shiftY, int mouseX, int mouseY) {
		CompiledScene scene = page.scene() == null ? page.compile() : page.scene();
		SceneFrame current = new SceneFrame(left, top, width, height, zoom, shiftX, shiftY);
		frame = current;

		SceneRenderer.render(scene, current);

		hovered = SceneHover.find(scene, current, mouseX, mouseY);
		if (hovered != null && hovered.highlight() != null) {
			SceneHover.drawGlow(screen, page, hovered.highlight(), current);
		}
	}

	public static void renderOverlay(ScreenAchievements screen, ScenePage page, TooltipElement tooltip, int mouseX, int mouseY, @Nullable Achievement hoveredAchievement) {
		SceneFrame current = frame;
		CompiledScene scene = page.scene();
		if (current == null || scene == null) {
			return;
		}
		if (SceneDebug.isOverlayOn()) {
			SceneDebug.draw(screen, page, scene, current);
		}
		if (hoveredAchievement == null && hovered != null && hovered.tooltip() != null) {
			tooltip.render(I18n.getInstance().translateKey(hovered.tooltip()), mouseX, mouseY, 8, -8);
		}
	}

	public static boolean keyPressed(ScreenAchievements screen, ScenePage page, int keyCode) {
		return SceneDebug.keyPressed(screen, page, keyCode);
	}
}