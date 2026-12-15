package ivangeevo.btx.impl.achievement;

import ivangeevo.btx.api.achievement.CompiledScene;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.SceneProgress;
import ivangeevo.btx.api.achievement.Transform;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.achievement.Achievement;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class SceneHover {
	private static final int GLOW_RGB = 0xFFE080;

	private SceneHover() {}

	public static @Nullable SceneObject<?> find(CompiledScene scene, SceneFrame frame, int mouseX, int mouseY) {
		if (!frame.contains(mouseX, mouseY)) {
			return null;
		}
		double tileX = frame.tileX(mouseX);
		double tileY = frame.tileY(mouseY);
		List<SceneObject<?>> objects = scene.objects();
		for (int i = objects.size() - 1; i >= 0; i--) {
			SceneObject<?> object = objects.get(i);
			if (!object.isHoverable() || !object.isActive(SceneProgress::isUnlocked)) {
				continue;
			}
			Transform t = object.transform();
			if (!t.visible) {
				continue;
			}
			double centerX = object.x() + 0.5 + t.dx;
			double centerY = object.y() + 0.5 + t.dy;
			if (Math.abs(tileX - centerX) <= object.hoverWidth() / 2.0 && Math.abs(tileY - centerY) <= object.hoverHeight() / 2.0) {
				return object;
			}
		}
		return null;
	}

	public static void drawGlow(Gui gui, AchievementPage page, Achievement achievement, SceneFrame frame) {
		AchievementPage.AchievementEntry entry = page.getEntry(achievement);
		if (entry == null) {
			return;
		}
		double x1 = frame.screenX(entry.x * 24.0);
		double y1 = frame.screenY(entry.y * 24.0);
		double x2 = frame.screenX(entry.x * 24.0 + 22.0);
		double y2 = frame.screenY(entry.y * 24.0 + 22.0);

		GLRenderer.pushFrame();
		GLRenderer.disableState(State.DEPTH_TEST);
		GLRenderer.setDepthMask(false);
		for (int ring = 3; ring >= 1; ring--) {
			double grow = ring * 2.0 * frame.zoom();
			int alpha = 0x18 + (3 - ring) * 0x20;
			gui.drawRectDouble(x1 - grow, y1 - grow, x2 + grow, y2 + grow, alpha << 24 | GLOW_RGB);
		}
		GLRenderer.popFrame();
	}
}