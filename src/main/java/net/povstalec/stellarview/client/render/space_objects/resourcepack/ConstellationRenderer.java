package net.povstalec.stellarview.client.render.space_objects.resourcepack;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.povstalec.stellarview.api.common.space_objects.resourcepack.Constellation;
import net.povstalec.stellarview.api.common.space_objects.resourcepack.StarField;
import net.povstalec.stellarview.client.render.ConstellationOverlay;
import net.povstalec.stellarview.client.render.space_objects.SpaceObjectRenderer;
import net.povstalec.stellarview.client.resourcepack.ViewCenter;
import net.povstalec.stellarview.client.util.StarData;
import net.povstalec.stellarview.common.config.GeneralConfig;
import net.povstalec.stellarview.common.util.AxisRotation;
import net.povstalec.stellarview.common.util.SpaceCoords;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ConstellationRenderer<T extends Constellation> extends SpaceObjectRenderer<T>
{
	public static final float SKY_DISTANCE = 100.0F; // Must match DEFAULT_DISTANCE in the star shaders
	
	protected boolean hasTexture = GeneralConfig.textured_stars.get();
	
	protected StarData starData;
	
	public ConstellationRenderer(T constellation)
	{
		super(constellation);
	}
	
	public ResourceLocation getStarTexture()
	{
		if(renderedObject().getStarTexture() != null)
			return renderedObject().getStarTexture();
		
		return StarField.DEFAULT_STAR_TEXTURE;
	}
	
	// Constellation should render itself only when it has no Star Field which it would be a part of, or when it specifies its own star texture
	public boolean shouldRender()
	{
		return !renderedObject().hasStarField() || renderedObject().getStarTexture() != null;
	}
	
	public boolean requiresReset()
	{
		return hasTexture != GeneralConfig.textured_stars.get();
	}
	
	public void reset()
	{
		if(starData != null)
			starData.reset();
	}
	
	//============================================================================================
	//*******************************************Stars********************************************
	//============================================================================================
	
	protected void generateStars(StarData.LOD lod, ArrayList<Constellation.StarDefinition> definedStars)
	{
		for(Constellation.StarDefinition star : definedStars)
		{
			lod.newStar(star, this.spaceCoords());
		}
	}
	
	protected void setStars()
	{
		starData = new StarData()
		{
			@Override
			protected LOD newStars(StarField.LevelOfDetail levelOfDetail)
			{
				int stars;
				ArrayList<Constellation.StarDefinition> definedStars;
				
				switch(levelOfDetail)
				{
					case LOD1:
						stars = renderedObject.lod1stars().size();
						definedStars = renderedObject.lod1stars();
						break;
					case LOD2:
						stars = renderedObject.lod2stars().size();
						definedStars = renderedObject.lod2stars();
						break;
					default:
						stars = renderedObject.lod3stars().size();
						definedStars = renderedObject.lod3stars();
				}
				
				LOD lod = new LOD(stars);
				generateStars(lod, definedStars);
				return lod;
			}
		};
	}
	
	//============================================================================================
	//**************************************Lines and Names***************************************
	//============================================================================================
	
	@Nullable
	private Vector3f skyPosition(Constellation.StarDefinition star, ViewCenter viewCenter)
	{
		SpaceCoords direction = star.coords().sub(viewCenter.getCoords());
		
		double x = direction.x().toLy();
		double y = direction.y().toLy();
		double z = direction.z().toLy();
		
		double length = Math.sqrt(x * x + y * y + z * z);
		if(length <= 1.0D)
			return null;
		
		float scale = (float) (SKY_DISTANCE / length);
		return new Vector3f((float) (x * scale), (float) (y * scale), (float) (z * scale));
	}
	
	private void renderLines(ViewCenter viewCenter, PoseStack stack, float brightness)
	{
		int alpha = (int) Mth.clamp(brightness * 220.0F, 10.0F, 220.0F);
		
		// Draw each link as a thin ribbon quad lying in the plane tangent to the sky sphere
		// (like a planetarium chart line), using the plain position_color shader. This avoids
		// the special vertex semantics (and core-profile line width limits) of rendertype_lines.
		RenderSystem.enableBlend();
		RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		
		Matrix4f pose = stack.last().pose();
		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder builder = tesselator.getBuilder();
		builder.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
		
		final float halfWidth = 0.55F; // ~0.3 degrees on the radius-100 sky sphere
		
		for(List<String> link : renderedObject.links())
		{
			if(link.size() != 2)
				continue;
			
			Constellation.StarDefinition starA = renderedObject.getStar(link.get(0));
			Constellation.StarDefinition starB = renderedObject.getStar(link.get(1));
			
			if(starA == null || starB == null)
				continue;
			
			Vector3f a = skyPosition(starA, viewCenter);
			Vector3f b = skyPosition(starB, viewCenter);
			
			if(a == null || b == null)
				continue;
			
			Vector3f dir = new Vector3f(b).sub(a);
			float length = dir.length();
			if(length < 1.0E-4F)
				continue;
			dir.div(length);
			
			Vector3f mid = new Vector3f(a).add(b).normalize();
			Vector3f perp = new Vector3f(dir).cross(mid);
			float perpLength = perp.length();
			if(perpLength < 1.0E-6F)
				continue; // Degenerate: segment points along the radial direction
			perp.mul(halfWidth / perpLength);
			
			Vector3f a1 = new Vector3f(a).add(perp);
			Vector3f a2 = new Vector3f(a).sub(perp);
			Vector3f b1 = new Vector3f(b).add(perp);
			Vector3f b2 = new Vector3f(b).sub(perp);
			
			builder.vertex(pose, a1.x, a1.y, a1.z).color(255, 255, 255, alpha).endVertex();
			builder.vertex(pose, a2.x, a2.y, a2.z).color(255, 255, 255, alpha).endVertex();
			builder.vertex(pose, b2.x, b2.y, b2.z).color(255, 255, 255, alpha).endVertex();
			
			builder.vertex(pose, a1.x, a1.y, a1.z).color(255, 255, 255, alpha).endVertex();
			builder.vertex(pose, b2.x, b2.y, b2.z).color(255, 255, 255, alpha).endVertex();
			builder.vertex(pose, b1.x, b1.y, b1.z).color(255, 255, 255, alpha).endVertex();
		}
		
		BufferUploader.drawWithShader(builder.end());
		
		RenderSystem.enableCull();
		RenderSystem.defaultBlendFunc();
	}
	
	private void collectLabels(ViewCenter viewCenter, PoseStack stack, Matrix4f projectionMatrix, float brightness)
	{
		Minecraft minecraft = Minecraft.getInstance();
		float windowWidth = minecraft.getWindow().getWidth();
		float windowHeight = minecraft.getWindow().getHeight();
		
		Matrix4f total = new Matrix4f(projectionMatrix).mul(stack.last().pose());
		float alpha = Mth.clamp(brightness, 0.0F, 1.0F);
		
		ArrayList<Constellation.StarDefinition> stars = new ArrayList<>();
		stars.addAll(renderedObject.lod1stars());
		stars.addAll(renderedObject.lod2stars());
		stars.addAll(renderedObject.lod3stars());
		
		Vector3f centroid = new Vector3f(0.0F);
		int centroidCount = 0;
		
		for(Constellation.StarDefinition star : stars)
		{
			Vector3f position = skyPosition(star, viewCenter);
			
			if(position != null)
			{
				centroid.add(position);
				centroidCount++;
				
				if(!star.name().isEmpty())
				{
					Vector4f clip = total.transform(new Vector4f(position.x() * 0.95F, position.y() * 0.95F, position.z() * 0.95F, 1.0F));
					
					if(clip.w() > 0.0F)
					{
						float screenX = (clip.x() / clip.w() * 0.5F + 0.5F) * windowWidth;
						float screenY = (0.5F - clip.y() / clip.w() * 0.5F) * windowHeight;
						
						if(screenX >= -100.0F && screenX <= windowWidth + 100.0F && screenY >= -100.0F && screenY <= windowHeight + 100.0F)
							ConstellationOverlay.addLabel(star.name(), screenX, screenY, alpha);
					}
				}
			}
		}
		
		if(!renderedObject.name().isEmpty() && centroidCount > 0)
		{
			centroid.div(centroidCount);
			float length = centroid.length();
			
			if(length > 0.0F)
			{
				Vector3f centerPosition = new Vector3f(centroid).mul(SKY_DISTANCE * 0.9F / length);
				Vector4f clip = total.transform(new Vector4f(centerPosition, 1.0F));
				
				if(clip.w() > 0.0F)
				{
					float screenX = (clip.x() / clip.w() * 0.5F + 0.5F) * windowWidth;
					float screenY = (0.5F - clip.y() / clip.w() * 0.5F) * windowHeight;
					
					if(screenX >= -100.0F && screenX <= windowWidth + 100.0F && screenY >= -100.0F && screenY <= windowHeight + 100.0F)
						ConstellationOverlay.addLabel("\u00A7e" + renderedObject.name(), screenX, screenY, alpha);
				}
			}
		}
	}
	
	//============================================================================================
	//******************************************Rendering*****************************************
	//============================================================================================
	
	@Override
	public void render(ViewCenter viewCenter, ClientLevel level, float partialTicks, PoseStack stack, Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog, BufferBuilder bufferbuilder, Vector3f parentVector, AxisRotation parentRotation)
	{
		if(!GeneralConfig.disable_stars.get() && viewCenter.starBrightness() > 0.0F)
		{
			SpaceCoords difference = viewCenter.getCoords().sub(spaceCoords());
			
			if(shouldRender())
			{
				if(starData == null)
					setStars();
				else if(requiresReset())
				{
					hasTexture = GeneralConfig.textured_stars.get();
					starData.reset();
				}
				
				stack.pushPose();
				
				if(hasTexture)
					RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
				RenderSystem.setShaderColor(1, 1, 1, viewCenter.starBrightness());
				if(hasTexture)
					RenderSystem.setShaderTexture(0, getStarTexture());
				FogRenderer.setupNoFog();
				
				Quaternionf q = SpaceCoords.getQuaternionf(level, viewCenter, partialTicks);
				
				stack.mulPose(q);
				this.starData.renderStars(StarField.LevelOfDetail.fromDistance(difference), stack.last().pose(), projectionMatrix, difference, viewCenter.isStatic(), hasTexture);
				
				setupFog.run();
				stack.popPose();
			}
			
			// Constellation lines and name labels are rendered even when the stars are rendered by a parent Star Field
			if(ConstellationOverlay.showLines || ConstellationOverlay.showNames)
			{
				stack.pushPose();
				stack.mulPose(SpaceCoords.getQuaternionf(level, viewCenter, partialTicks));
				
				if(ConstellationOverlay.showLines)
					renderLines(viewCenter, stack, viewCenter.starBrightness());
				
				if(ConstellationOverlay.showNames)
					collectLabels(viewCenter, stack, projectionMatrix, viewCenter.starBrightness());
				
				stack.popPose();
			}
		}
		
		for(SpaceObjectRenderer<?> child : children)
		{
			child.render(viewCenter, level, partialTicks, stack, camera, projectionMatrix, isFoggy, setupFog, bufferbuilder, parentVector, AxisRotation.NONE);
		}
	}
}
