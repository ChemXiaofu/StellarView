package net.povstalec.stellarview.common.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class GeneralConfig
{
	public static final String PREFIX = "client.general";
	
	public static StellarViewConfigValue.BooleanValue static_sky;
	public static StellarViewConfigValue.BooleanValue instancing;
	public static StellarViewConfigValue.BooleanValue alt_vertex_build_order;
	
	public static StellarViewConfigValue.BooleanValue use_game_ticks;
	public static StellarViewConfigValue.IntValue tick_multiplier;
	
	public static StellarViewConfigValue.BooleanValue use_real_time;
	public static StellarViewConfigValue.IntValue observer_latitude;
	public static StellarViewConfigValue.IntValue observer_longitude;
	public static StellarViewConfigValue.IntValue real_time_phase_offset;
	public static StellarViewConfigValue.IntValue real_time_date_offset_days;
	public static StellarViewConfigValue.IntValue real_time_annual_offset;
	public static StellarViewConfigValue.IntValue manual_year;
	public static StellarViewConfigValue.IntValue manual_month;
	public static StellarViewConfigValue.IntValue manual_day;
	public static StellarViewConfigValue.IntValue manual_hour;
	public static StellarViewConfigValue.IntValue manual_minute;
	
	public static StellarViewConfigValue.BooleanValue disable_view_center_rotation;
	
	public static StellarViewConfigValue.IntValue space_region_render_distance;
	
	public static StellarViewConfigValue.BooleanValue gravitational_lensing;
	public static StellarViewConfigValue.BooleanValue dust_clouds;
	
	public static StellarViewConfigValue.BooleanValue disable_stars;
	public static StellarViewConfigValue.BooleanValue textured_stars;
	public static StellarViewConfigValue.BooleanValue light_pollution;
	public static StellarViewConfigValue.IntValue star_brightness;
	public static StellarViewConfigValue.IntValue dust_cloud_brightness;
	
	public static void init(ForgeConfigSpec.Builder client)
	{
		static_sky = new StellarViewConfigValue.BooleanValue(client, "client.static_sky",
				false,
				"Makes the sky static (compatible with shaders)");
		
		instancing = new StellarViewConfigValue.BooleanValue(client, "client.instancing",
				true,
				"Renders stars and dust clouds using instancing");
		
		alt_vertex_build_order = new StellarViewConfigValue.BooleanValue(client, "client.alt_vertex_build_order",
				false,
				"Changes the order in which vertices used in static_sky are built");
		
		
		
		use_game_ticks = new StellarViewConfigValue.BooleanValue(client, "client.use_game_ticks",
				false,
				"False - Positions along orbits, supernovae and meteor effects are affected when /time set command is used | True - Only planetary rotation is affected, everything else is unaffected (good choice if you want to use /time set 0 command without the sky reverting back to how it looked at tick 0)");
		
		tick_multiplier = new StellarViewConfigValue.IntValue(client, "client.tick_multiplier",
				1, 1, 1000,
				"Specifies the max distance at which a Space Region can render");

		
		
		use_real_time = new StellarViewConfigValue.BooleanValue(client, "client.use_real_time",
				false,
				"Syncs the sky to the real-world date, time and observer location instead of the in-game time (Live Sky mode)");
		
		observer_latitude = new StellarViewConfigValue.IntValue(client, "client.observer_latitude",
				30, -90, 90,
				"Latitude of the observer in degrees (North positive). Raises the celestial pole to its real altitude above the horizon");
		
		observer_longitude = new StellarViewConfigValue.IntValue(client, "client.observer_longitude",
				116, -180, 180,
				"Longitude of the observer in degrees (East positive). Offsets the sky rotation to your local apparent solar time");
		
		real_time_phase_offset = new StellarViewConfigValue.IntValue(client, "client.real_time_phase_offset",
				0, -180, 180,
				"Manual calibration of the real-time sky rotation phase in degrees. Adjust until the Sun/moon line up with the real horizon");

		real_time_date_offset_days = new StellarViewConfigValue.IntValue(client, "client.real_time_date_offset_days",
				0, -100000, 100000,
				"Shifts the simulated real-time date by this many days (can be fractional usage via manual date below). Set 90 to preview the sky 90 days from now");

		real_time_annual_offset = new StellarViewConfigValue.IntValue(client, "client.real_time_annual_offset",
				0, -360, 360,
				"Manual calibration of the seasonal star-sphere alignment in degrees. Adjust until tonight's constellations match the real sky");

		manual_year = new StellarViewConfigValue.IntValue(client, "client.manual_year",
				0, 0, 9999,
				"Manual date override (UTC): year. Set 0 to follow the real clock");

		manual_month = new StellarViewConfigValue.IntValue(client, "client.manual_month",
				1, 1, 12,
				"Manual date override (UTC): month, only used when manual_year > 0");

		manual_day = new StellarViewConfigValue.IntValue(client, "client.manual_day",
				1, 1, 31,
				"Manual date override (UTC): day of month, only used when manual_year > 0");

		manual_hour = new StellarViewConfigValue.IntValue(client, "client.manual_hour",
				-1, -1, 23,
				"Manual time override (UTC): hour. Set -1 to follow the real clock");

		manual_minute = new StellarViewConfigValue.IntValue(client, "client.manual_minute",
				-1, -1, 59,
				"Manual time override (UTC): minute, only used when manual_hour >= 0");

		
		disable_view_center_rotation = new StellarViewConfigValue.BooleanValue(client, "client.disable_view_center_rotation", 
				false, 
				"Gets rid of any rotation caused by the view center, making the space XYZ coordinates align with the XYZ directions in Minecraft");
		
		
		
		space_region_render_distance = new StellarViewConfigValue.IntValue(client, "client.space_region_render_distance",
				8, 1, 12,
				"Specifies the max distance at which a Space Region can render");
		
		
		
		gravitational_lensing = new StellarViewConfigValue.BooleanValue(client, "client.gravitational_lensing",
				true,
				"Enables gravitational lensing effects");
		
		dust_clouds = new StellarViewConfigValue.BooleanValue(client, "client.dust_clouds",
				true,
				"Enables dust cloud rendering");
		
		
		
		disable_stars = new StellarViewConfigValue.BooleanValue(client, "client.disable_stars", 
				false, 
				"Removes Stars");
		
		textured_stars = new StellarViewConfigValue.BooleanValue(client, "client.textured_stars",
				true,
				"Enables the use of textures for stars");
		
		light_pollution = new StellarViewConfigValue.BooleanValue(client, "client.light_pollution",
				true,
				"Makes sky objects dimmer when the player is near a light source");
		
		star_brightness = new StellarViewConfigValue.IntValue(client, "client.star_brightness",
				100, 0, 100,
				"Specifies the base brightness of stars and planets");
		
		dust_cloud_brightness = new StellarViewConfigValue.IntValue(client, "client.dust_cloud_brightness",
				100, 0, 100,
				"Specifies the base brightness of dust clouds and nebulae");
	}
}
