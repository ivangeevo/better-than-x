package ivangeevo.btx.impl.achievement;

import ivangeevo.btx.api.achievement.CompiledScene;
import ivangeevo.btx.api.achievement.Orientation;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.api.achievement.SceneProgress;
import ivangeevo.btx.api.achievement.Tile;
import ivangeevo.btx.api.achievement.Transform;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.CompareFunc;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.world.WorldEmpty;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.LightIndexHelper;
import net.minecraft.core.world.World;
import org.joml.Math;
import org.lwjgl.opengl.GL41;
import org.useless.dragonfly.models.block.StaticBlockModel;

import java.util.HashMap;
import java.util.Map;

public final class SceneRenderer {
	private static final float BACKDROP_Z = -700.0F;
	private static final byte FULL_BRIGHT = LightIndexHelper.lightIndex2i(15, 15);
	private static final double CULL_MARGIN_TILES = 10.0;
	private static final Map<String, StaticBlockModel> VARIANTS = new HashMap<>();

	private SceneRenderer() {}

	public static float seconds() {
		return (System.currentTimeMillis() % 3_600_000L) / 1000.0F;
	}

	public static void render(CompiledScene scene, SceneFrame frame) {
		GLRenderer.pushFrame();
		GLRenderer.enableState(State.DEPTH_TEST);
		GLRenderer.disableState(State.CULL_FACE);
		GLRenderer.setDepthMask(true);
		GLRenderer.setDepthFunc(CompareFunc.LESS_EQUAL);

		// scissored to the viewport, so only the achievement map is cleared
		GL41.glClear(GL41.GL_DEPTH_BUFFER_BIT);

		World world = WorldEmpty.INSTANCE;
		float seconds = seconds();
		boolean drawn = false;

		for (SceneObject<?> object : scene.objects()) {
			if (!object.isActive(SceneProgress::isUnlocked) || isOffScreen(object, frame)) {
				continue;
			}
			object.update(world, seconds);
			Transform t = object.transform();
			if (!t.visible) {
				continue;
			}
			drawn |= switch (object.kind()) {
				case BLOCK -> drawBlock(object, t, frame);
				case ENTITY -> drawEntity(object, t, frame, world);
				case SPRITE -> drawSprite(object, t, frame);
			};
		}

		if (drawn) {
			shadeLikeBackground(frame);
			GL41.glClear(GL41.GL_DEPTH_BUFFER_BIT);
		}

		GLRenderer.popFrame();
	}

	// the margin covers big entities and walking/bobbing offsets that move an object away from its base tile
	private static boolean isOffScreen(SceneObject<?> object, SceneFrame frame) {
		double tile = frame.tileSize();
		double margin = CULL_MARGIN_TILES * tile * java.lang.Math.max(1.0F, object.scale());
		double x = frame.originX() + (object.x() + 0.5) * tile;
		double y = frame.originY() + (object.y() + 0.5) * tile;
		return x < frame.left() - margin || x > frame.left() + frame.width() + margin || y < frame.top() - margin || y > frame.top() + frame.height() + margin;
	}

	public static void clearCache() {
		VARIANTS.clear();
	}

	private static boolean drawBlock(SceneObject<?> object, Transform t, SceneFrame frame) {
		BlockModel<?> model = BlockModelDispatcher.getInstance().getDispatch(object.block());
		if (model == null) {
			return false;
		}
		String[] variants = object.variants();
		if (variants.length > 0 && model instanceof BlockModelGeneric<?> owner) {
			StaticBlockModel variant = VARIANTS.computeIfAbsent(variants[java.lang.Math.floorMod(t.frame, variants.length)], path -> BlockModelDispatcher.loadDataModel(path).asModel());
			begin(object, t, frame, object.isLit());
			TextureRegistry.worldAtlas.bind();
			variant.renderStandalone(owner, GLRenderer.getTessellator(), 0.0, 0.0, 0.0, object.data(), FULL_BRIGHT, BlockColorDispatcher.getInstance().getDispatch(object.block()));
			end();
			return true;
		}
		begin(object, t, frame, object.isLit());
		TextureRegistry.worldAtlas.bind();
		model.renderStandalone(GLRenderer.getTessellator(), object.data(), FULL_BRIGHT);
		end();
		return true;
	}

	private static boolean drawEntity(SceneObject<?> object, Transform t, SceneFrame frame, World world) {
		if (!(object.target(world) instanceof Entity entity)) {
			return false;
		}
		begin(object, t, frame, object.isLit());
		entity.entityBrightness = 1.0F;
		GLRenderer.setLightmapCoord1i(FULL_BRIGHT);
		EntityRendererDispatcher.instance.renderEntityPreviewWithPosYaw(GLRenderer.getTessellator(), entity, 0.0, 0.0, 0.0, 0.0F, 0.0F);
		end();
		return true;
	}

	private static boolean drawSprite(SceneObject<?> object, Transform t, SceneFrame frame) {
		Tile[] frames = object.frames();
		IconCoordinate icon = frames[java.lang.Math.floorMod(t.frame, frames.length)].icon();
		if (icon == null) {
			return false;
		}
		begin(object, t, frame, false);
		TextureRegistry.worldAtlas.bind();
		GLRenderer.setLightmapCoord1i(FULL_BRIGHT);
		TessellatorGeneral tess = GLRenderer.getTessellator();
		tess.startDrawingQuads();
		tess.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		tess.setLightmapCoord1i(FULL_BRIGHT);
		tess.setNormal(0.0F, 0.0F, 1.0F);
		double uSpan = icon.getIconUMax() - icon.getIconUMin();
		double vSpan = icon.getIconVMax() - icon.getIconVMin();
		double u0 = icon.getIconUMin() + uSpan * object.cropU();
		double u1 = u0 + uSpan * object.cropSize();
		double v0 = icon.getIconVMin() + vSpan * object.cropV();
		double v1 = v0 + vSpan * object.cropSize();
		tess.addVertexWithUV(-0.5, -0.5, 0.0, u0, v1);
		tess.addVertexWithUV(0.5, -0.5, 0.0, u1, v1);
		tess.addVertexWithUV(0.5, 0.5, 0.0, u1, v0);
		tess.addVertexWithUV(-0.5, 0.5, 0.0, u0, v0);
		tess.draw();
		end();
		return true;
	}

	private static void begin(SceneObject<?> object, Transform t, SceneFrame frame, boolean lit) {
		GLRenderer.pushFrame();
		GLRenderer.setShader(Shaders.WORLD);
		GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		double tile = frame.tileSize();
		float scale = (float) (tile * object.scale() * t.scale);
		Orientation o = object.orientation();

		GLRenderer.modelM4f()
			.translate((float) (frame.originX() + (object.x() + 0.5 + t.dx) * tile), (float) (frame.originY() + (object.y() + 0.5 + t.dy) * tile), 0.0F)
			.scale(scale, -scale, scale)
			.rotateZ(Math.toRadians(o.roll() + t.roll))
			.rotateY(Math.toRadians(o.yaw() + t.yaw))
			.rotateX(Math.toRadians(o.pitch() + t.pitch));

		if (lit) {
			Lighting.enableLight();
			GLRenderer.globalGetNormalTransformMatrix().scale(1.0F, -1.0F, 1.0F);
		} else {
			Lighting.disable();
		}
	}

	private static void end() {
		Lighting.disable();
		GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GLRenderer.popFrame();
	}

	// multiplies only the scene's pixels by the background's per-row brightness: the backdrop sits behind
	// everything, so GREATER passes where the scene wrote depth and fails on the cleared background
	private static void shadeLikeBackground(SceneFrame frame) {
		GLRenderer.pushFrame();
		GLRenderer.setShader(Shaders.COLOR);
		GLRenderer.setDepthMask(false);
		GLRenderer.setDepthFunc(CompareFunc.GREATER);
		GLRenderer.enableState(State.BLEND);
		GLRenderer.setBlendFunc(BlendFactor.DST_COLOR, BlendFactor.ZERO);

		double tileSize = frame.tileSize();
		double originY = frame.originY();
		int firstRow = (int) Math.floor((frame.top() - originY) / tileSize);
		int lastRow = (int) Math.floor((frame.top() + frame.height() - originY) / tileSize);

		TessellatorGeneral t = GLRenderer.getTessellator();

		t.startDrawingQuads();

		for (int row = firstRow; row <= lastRow; row++) {
			float brightness = 0.6F - (row + ScenePage.ORIGIN) / 25.0F * 0.3F;
			double rowTop = originY + row * tileSize;
			t.setColor4f(brightness, brightness, brightness, 1.0F);
			t.addVertex(frame.left(), rowTop + tileSize, BACKDROP_Z);
			t.addVertex(frame.left() + frame.width(), rowTop + tileSize, BACKDROP_Z);
			t.addVertex(frame.left() + frame.width(), rowTop, BACKDROP_Z);
			t.addVertex(frame.left(), rowTop, BACKDROP_Z);
		}

		t.draw();

		GLRenderer.popFrame();
	}
}