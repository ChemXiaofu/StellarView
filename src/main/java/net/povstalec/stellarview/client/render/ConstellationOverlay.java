package net.povstalec.stellarview.client.render;

import java.util.ArrayList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.povstalec.stellarview.StellarView;

/**
 * Draws constellation name labels collected during sky rendering.
 * Labels are collected as screen-space coordinates in ConstellationRenderer
 * and flushed here once per frame.
 */
@Mod.EventBusSubscriber(modid = StellarView.MODID, value = Dist.CLIENT)
public class ConstellationOverlay
{
	public static boolean showLines = false;
	public static boolean showNames = false;
	
	private static final int MAX_LABELS = 256;
	private static final ArrayList<Label> LABELS = new ArrayList<>();
	
	public record Label(String text, float x, float y, float alpha) {}
	
	public static void addLabel(String text, float x, float y, float alpha)
	{
		if(LABELS.size() >= MAX_LABELS)
			return;
		
		LABELS.add(new Label(text, x, y, alpha));
	}
	
	public static void clearLabels()
	{
		LABELS.clear();
	}
	
	@SubscribeEvent
	public static void onGuiRenderPost(RenderGuiEvent.Post event)
	{
		if(LABELS.isEmpty())
			return;
		
		Minecraft minecraft = Minecraft.getInstance();
		Font font = minecraft.font;
		double scale = minecraft.getWindow().getGuiScale();
		GuiGraphics guiGraphics = event.getGuiGraphics();
		
		for(Label label : LABELS)
		{
			int alpha = Mth.clamp((int) (label.alpha() * 255.0F), 4, 255); // Alpha below 4 gets forced to opaque by the font renderer
			
			if(label.text().startsWith("\u00A7e")) // Constellation name, golden
				guiGraphics.drawString(font, label.text(), (int) (label.x() / scale) - font.width(label.text()) / 2, (int) (label.y() / scale), (alpha << 24) | 0xFFFF55);
			else // Star name, white
				guiGraphics.drawString(font, label.text(), (int) (label.x() / scale) - font.width(label.text()) / 2, (int) (label.y() / scale), (alpha << 24) | 0xFFFFFF);
		}
		
		LABELS.clear();
	}
}
