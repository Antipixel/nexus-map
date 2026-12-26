package net.antipixel.nexus;

import com.google.gson.Gson;
import java.awt.Rectangle;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.antipixel.nexus.definition.IconDefinition;
import net.antipixel.nexus.definition.NeighbourDefinition;
import net.antipixel.nexus.definition.RegionDefinition;
import net.antipixel.nexus.definition.TeleportDefinition;
import net.runelite.api.widgets.WidgetPositionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapLayoutTest
{
	private static final Rectangle MAP = new Rectangle(0, 0, 478, 272);

	@Test
	public void keepsTheAnchorInsideItsParent()
	{
		assertEquals(800, MapLayout.available(800, 0, WidgetPositionMode.ABSOLUTE_CENTER));
		assertEquals(760, MapLayout.available(800, 20, WidgetPositionMode.ABSOLUTE_CENTER));
		assertEquals(760, MapLayout.available(800, -20, WidgetPositionMode.ABSOLUTE_CENTER));
		assertEquals(780, MapLayout.available(800, 20, WidgetPositionMode.ABSOLUTE_LEFT));
		assertEquals(700, MapLayout.available(800, 2048, WidgetPositionMode.RIGHT_16384THS));
		assertEquals(600, MapLayout.available(800, 2048, WidgetPositionMode.CENTER_16384THS));
	}

	@Test
	public void fitsWidthAndHeightIndependently()
	{
		assertEquals(100, MapLayout.fit(200, 0, 0));
		assertEquals(100, MapLayout.fit(200, 478, 272));
		assertEquals(100, MapLayout.fit(100, 956, 544));
		assertEquals(125, MapLayout.fit(125, 956, 544));
		assertEquals(125, MapLayout.fit(200, 598, 340));
		assertEquals(124, MapLayout.fit(200, 597, 340));
		assertEquals(124, MapLayout.fit(200, 598, 339));
		assertEquals(200, MapLayout.fit(200, 956, 544));
	}

	@Test
	public void takesLargestWholePercentThatFits()
	{
		for (int p = 101; p <= 200; p++)
		{
			int w = (int) Math.round(478.0 * p / 100);
			int h = (int) Math.round(272.0 * p / 100);
			assertEquals(new Rectangle(0, 0, w, h), MapLayout.scale(MAP, p));
			assertEquals(p, MapLayout.fit(200, w, h));
			assertEquals(p - 1, MapLayout.fit(200, w - 1, h));
			assertEquals(p - 1, MapLayout.fit(200, w, h - 1));
		}
	}

	@Test
	public void regionHoverKeepsTheSameImageSize()
	{
		for (int p = 100; p <= 200; p++)
		{
			Rectangle normal = MapLayout.scale(MAP, p);
			Rectangle raised = MapLayout.scale(new Rectangle(0, -2, 478, 272), p);
			assertEquals(normal.getSize(), raised.getSize());
			assertEquals(0, raised.x);
			assertEquals(-2.0 * p / 100, raised.y, 0.501);
		}
	}

	@Test
	public void shippedTargetsStayOnMap() throws Exception
	{
		RegionDefinition[] regions;
		try (InputStream in = getClass().getResourceAsStream("definition/RegionDef.json"))
		{
			assertNotNull(in);
			regions = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), RegionDefinition[].class);
		}

		for (int p = 100; p <= 200; p++)
		{
			checkTarget(new Rectangle(6, 6, 30, 23), p);
			for (RegionDefinition region : regions)
			{
				IconDefinition icon = region.getIcon();
				if (icon != null)
				{
					checkTarget(new Rectangle(icon.getX(), icon.getY(), 50, 41), p);
				}
				for (NeighbourDefinition link : region.getNeighbourDefinitions())
				{
					checkTarget(new Rectangle(link.getX(), link.getY(), 50, 41), p);
				}
				for (TeleportDefinition target : region.getTeleportDefinitions())
				{
					checkTarget(new Rectangle(target.getSpriteX(), target.getSpriteY(), 24, 24), p);
					TeleportDefinition.OverworldSprite orb = target.getOverworld();
					if (orb != null)
					{
						int x = orb.getSpriteX();
						int y = orb.getSpriteY();
						Rectangle button = checkTarget(new Rectangle(x, y, 14, 14), p);
						Rectangle hover = checkTarget(new Rectangle(x - 5, y - 5, 24, 24), p);
						assertEquals(button.getCenterX(), hover.getCenterX(), 0.5);
						assertEquals(button.getCenterY(), hover.getCenterY(), 0.5);
					}
				}
			}
		}
	}

	private static Rectangle checkTarget(Rectangle nativeBounds, int percent)
	{
		Rectangle target = MapLayout.scale(nativeBounds, percent);
		if (percent == 100)
		{
			assertEquals(nativeBounds, target);
		}
		assertTrue(MapLayout.scale(MAP, percent).contains(target));
		assertEquals(nativeBounds.getCenterX() * percent / 100, target.getCenterX(), 1.0);
		assertEquals(nativeBounds.getCenterY() * percent / 100, target.getCenterY(), 1.0);
		assertEquals(nativeBounds.width * percent / 100.0, target.width, 0.501);
		assertEquals(nativeBounds.height * percent / 100.0, target.height, 0.501);
		return target;
	}
}
