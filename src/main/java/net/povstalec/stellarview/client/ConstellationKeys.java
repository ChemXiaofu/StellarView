package net.povstalec.stellarview.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import net.povstalec.stellarview.StellarView;
import net.povstalec.stellarview.client.render.ConstellationOverlay;

/**
 * Keybinds for toggling constellation lines and names.
 * Defaults: K = lines, J = names (rebindable in Controls).
 */
public class ConstellationKeys
{
	public static final KeyMapping TOGGLE_LINES = new KeyMapping("key.stellarview.toggle_lines",
			KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.stellarview");
	public static final KeyMapping TOGGLE_NAMES = new KeyMapping("key.stellarview.toggle_names",
			KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.stellarview");
	
	@Mod.EventBusSubscriber(modid = StellarView.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class ModBusEvents
	{
		@SubscribeEvent
		public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event)
		{
			event.register(TOGGLE_LINES);
			event.register(TOGGLE_NAMES);
		}
	}
	
	@Mod.EventBusSubscriber(modid = StellarView.MODID, value = Dist.CLIENT)
	public static class ForgeBusEvents
	{
		@SubscribeEvent
		public static void onClientTick(TickEvent.ClientTickEvent event)
		{
			if(event.phase != TickEvent.Phase.END)
				return;
			
			while(TOGGLE_LINES.consumeClick())
			{
				ConstellationOverlay.showLines = !ConstellationOverlay.showLines;
				displayMessage("message.stellarview.lines_" + (ConstellationOverlay.showLines ? "on" : "off"));
			}
			
			while(TOGGLE_NAMES.consumeClick())
			{
				ConstellationOverlay.showNames = !ConstellationOverlay.showNames;
				
				if(!ConstellationOverlay.showNames)
					ConstellationOverlay.clearLabels();
				
				displayMessage("message.stellarview.names_" + (ConstellationOverlay.showNames ? "on" : "off"));
			}
		}
		
		private static void displayMessage(String key)
		{
			Minecraft minecraft = Minecraft.getInstance();
			
			if(minecraft.player != null)
				minecraft.player.displayClientMessage(Component.translatable(key), true);
		}
	}
}
