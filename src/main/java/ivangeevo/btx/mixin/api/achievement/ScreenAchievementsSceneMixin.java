package ivangeevo.btx.mixin.api.achievement;

import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.impl.achievement.SceneRuntime;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.client.gui.achievements.ScreenAchievements;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.achievement.Achievement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenAchievements.class)
public abstract class ScreenAchievementsSceneMixin {
	@Shadow private int viewportLeft;
	@Shadow private int viewportTop;
	@Shadow private int viewportWidth;
	@Shadow private int viewportHeight;
	@Shadow private double viewportZoom;
	@Shadow private AchievementPage currentPage;
	@Shadow private Achievement hoveredAchievement;
	@Shadow @Final private TooltipElement tooltip;

	@Unique private int btx$mouseX;
	@Unique private int btx$mouseY;

	@Unique
	private ScreenAchievements btx$self() {
		return (ScreenAchievements) (Object) this;
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void btx$compileScene(CallbackInfo ci) {
		if (this.currentPage instanceof ScenePage page && page.hasScene()) {
			SceneRuntime.onInit(btx$self(), page);
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void btx$refreshScene(CallbackInfo ci) {
		if (this.currentPage instanceof ScenePage page && page.hasScene()) {
			SceneRuntime.onTick(btx$self(), page);
		}
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void btx$captureMouse(int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		this.btx$mouseX = mouseX;
		this.btx$mouseY = mouseY;
	}

	@Inject(method = "drawBackgroundTiles", at = @At("TAIL"))
	private void btx$renderScene(double shiftX, double shiftY, CallbackInfo ci) {
		if (this.currentPage instanceof ScenePage page && page.hasScene()) {
			SceneRuntime.renderBackground(btx$self(), page, this.viewportLeft, this.viewportTop, this.viewportWidth, this.viewportHeight, this.viewportZoom, shiftX, shiftY, this.btx$mouseX, this.btx$mouseY);
		}
	}

	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/achievements/ScreenAchievements;renderLabels()V"))
	private void btx$renderSceneOverlay(int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (this.currentPage instanceof ScenePage page && page.hasScene()) {
			SceneRuntime.renderOverlay(btx$self(), page, this.tooltip, mouseX, mouseY, this.hoveredAchievement);
		}
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void btx$sceneKeys(char c, int key, int a, int b, CallbackInfo ci) {
		if (this.currentPage instanceof ScenePage page && page.hasScene() && SceneRuntime.keyPressed(btx$self(), page, key)) {
			ci.cancel();
		}
	}
}