package net.povstalec.stellarview.common.util;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import net.povstalec.stellarview.common.config.GeneralConfig;

/**
 * Maps the real-world clock onto Stellar View's tick-based astronomy simulation.
 *
 * The Sol system's orbital periods (in ticks) are calibrated by the mod authors so that
 * Earth's orbital period of 2 304 000 ticks corresponds to one real (tropical) year of
 * 365.25 days, with all other planets scaled proportionally. Earth's orbit JSON defines
 * epoch mean anomaly = 180°, i.e. tick counts congruent to 0 modulo the orbital period
 * put Earth at its aphelion.
 *
 * Therefore a global conversion rate suffices:
 *   1 real day = 2 304 000 / 365.25 ≈ 6308.02 ticks (orbital motion)
 * and the daily (spin) rotation uses the view center's rotation period
 * (24000 ticks for the Overworld) per real solar day, offset by the observer's longitude.
 *
 * The effective date/time can be overridden (manual date/time or day offset),
 * which is useful both for previewing other dates and for calibration.
 */
public class RealTimeSky
{
	/** Earth's orbital period in ticks (earth.json orbital_period) = 1 real year */
	public static final long EARTH_ORBITAL_PERIOD_TICKS = 2304000L;
	
	/** Length of a real year in days */
	public static final double REAL_DAYS_PER_YEAR = 365.25;
	
	/** Length of a real day in milliseconds */
	public static final double MILLIS_PER_DAY = 86400000.0;
	
	/** Ticks of orbital motion per millisecond of real time */
	public static final double ORBITAL_TICKS_PER_MILLI = EARTH_ORBITAL_PERIOD_TICKS / (REAL_DAYS_PER_YEAR * MILLIS_PER_DAY);
	
	/**
	 * Reference epoch: 2026-07-06 00:00 UTC ≈ Earth's aphelion of 2026.
	 * At this instant Earth's mean anomaly is 180°, matching epoch_mean_anomaly in earth.json,
	 * so the orbital tick counter is defined as 0 here (mod the orbital period).
	 */
	private static final long EPOCH_MILLIS = ZonedDateTime.of(2026, 7, 6, 0, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli();
	
	/**
	 * @return The effective real-world instant in UTC milliseconds, honoring the
	 *         manual date/time overrides and the day offset from the config.
	 */
	public static long effectiveMillis()
	{
		ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
		
		int year = GeneralConfig.manual_year.get();
		if(year > 0)
		{
			int month = GeneralConfig.manual_month.get();
			int day = GeneralConfig.manual_day.get();
			
			try
			{
				now = ZonedDateTime.of(year, month, day, now.getHour(), now.getMinute(), now.getSecond(), 0, ZoneOffset.UTC);
			}
			catch(Exception e) {} // Invalid date (e.g. Feb 30th) falls back to the real clock
		}
		
		int hour = GeneralConfig.manual_hour.get();
		if(hour >= 0)
		{
			int minute = GeneralConfig.manual_minute.get();
			minute = (minute >= 0 && minute <= 59) ? minute : now.getMinute();
			
			now = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0);
		}
		
		long millis = now.toInstant().toEpochMilli();
		millis += GeneralConfig.real_time_date_offset_days.get() * MILLIS_PER_DAY;
		
		return millis;
	}
	
	/**
	 * @return The orbital tick counter for the current effective real-world time.
	 *         Seasons (star field orientation along the ecliptic, planetary positions)
	 *         follow the real date.
	 */
	public static long orbitalTicks()
	{
		return (long) ((effectiveMillis() - EPOCH_MILLIS) * ORBITAL_TICKS_PER_MILLI);
	}
	
	/**
	 * @param rotationPeriod Ticks per rotation of the view center (e.g. 24000 for the Overworld)
	 * @param longitudeDegrees Observer longitude, East positive (-180..180)
	 * @param phaseOffsetDegrees Manual calibration offset in degrees of sky rotation
	 * @return The daily-rotation tick counter for the current effective real-world local solar time.
	 *         Follows the vanilla convention that dayTime 0 = sunrise (06:00 local apparent solar time).
	 */
	public static long dayTicks(long rotationPeriod, double longitudeDegrees, double phaseOffsetDegrees)
	{
		if(rotationPeriod <= 0)
			return 0;
		
		// Local apparent solar time: Earth turns 360° per solar day, so 1° of longitude = 1/360 of a day
		double longitudeOffsetMillis = longitudeDegrees * MILLIS_PER_DAY / 360.0;
		long millisNow = effectiveMillis() + (long) longitudeOffsetMillis;
		
		// Fraction of the local solar day elapsed since local midnight (0..1)
		double fractionOfDay = (((millisNow % (long) MILLIS_PER_DAY) + MILLIS_PER_DAY) % MILLIS_PER_DAY) / MILLIS_PER_DAY;
		
		// Hours since sunrise (vanilla dayTime 0 = sunrise at 06:00 local solar time)
		double hoursSinceSunrise = fractionOfDay * 24.0 - 6.0;
		
		double ticks = hoursSinceSunrise * rotationPeriod / 24.0 + phaseOffsetDegrees * rotationPeriod / 360.0;
		
		return ((long) Math.floor(ticks) % rotationPeriod + rotationPeriod) % rotationPeriod;
	}
}
