package net.antipixel.nexus.config;

import net.antipixel.nexus.ui.BorderStyle;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

/**
 * Config options
 * @author Antipixel
 */
@ConfigGroup("nexusmenu")
public interface NexusConfig extends Config
{
	String KEY_DISPLAY_SHORTCUTS = "displayShortcuts";
	String KEY_INITIAL_MODE = "initialMode";
	String KEY_TELEPORT_NAME = "teleportName";
	String KEY_TELEPORT_ICON_BORDER = "teleportIconBorder";
	String KEY_TELEPORT_FADE_ANIM = "teleportFade";
	String KEY_NEIGHBOUR_REGIONS = "showNeighbourRegions";
	String KEY_OVERWORLD_MODE = "overworldMode";
	String KEY_MAP_SCALE = "nexusMapScale";

	@ConfigSection(
		name = "Appearance",
		description = "Modify the appearance of the map",
		position = 3
	)
	String CONFIG_SECTION_APPEARANCE = "Appearance";

	@ConfigItem(
		keyName = KEY_DISPLAY_SHORTCUTS,
		name = "Display shortcuts",
		description = "Display the shortcut keys in the right-click menu of each teleport",
		position = 0
	)
	default boolean displayShortcuts()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_INITIAL_MODE,
		name = "Open to",
		description = "Configures which menu will be first displayed when the Nexus menu is opened",
		position = 1
	)
	default DisplayMode initialMode()
	{
		return DisplayMode.NEXUS_MAP;
	}

	@ConfigItem(
		keyName = KEY_TELEPORT_NAME,
		name = "Teleport Name",
		description = "Configures how the name of each teleport is to be displayed",
		position = 2
	)
	default TeleportNameMode teleportName()
	{
		return TeleportNameMode.BOTH;
	}

	@ConfigItem(
		keyName = KEY_TELEPORT_ICON_BORDER,
		name = "Teleport Icon Border",
		description = "Select the border style for the teleport icons",
		position = 3,
		section = CONFIG_SECTION_APPEARANCE
	)
	default BorderStyle borderStyle()
	{
		return BorderStyle.BLACK;
	}

	@ConfigItem(
		keyName = KEY_TELEPORT_FADE_ANIM,
		name = "Teleport Icon Fade Animation",
		description = "Fade animation for the teleport icons",
		position = 4,
		section = CONFIG_SECTION_APPEARANCE
	)
	default boolean fadeAnimation()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_NEIGHBOUR_REGIONS,
		name = "Show Neighbour Regions",
		description = "Show neighbouring region buttons in the per-region menus, making navigation easier",
		position = 5,
		section = CONFIG_SECTION_APPEARANCE
	)
	default boolean showNeighbourRegions()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_OVERWORLD_MODE,
		name = "All Teleports on Overworld",
		description = "Teleports are all on the overworld, no per-region menus" +
			"<br>Setting Icon Border to 'White' is recommended" +
			"<br><b>Warning:</b> Will conflict with the 'Zoom Out Nexus' plugin",
		position = 6,
		section = CONFIG_SECTION_APPEARANCE
	)
	default boolean overworldMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = KEY_MAP_SCALE,
		name = "Map size",
		description = "Enlarge the map and buttons when space allows in a resizable layout" +
			"<br>Keep at 100% if using Zoom Out Nexus",
		position = 7,
		section = CONFIG_SECTION_APPEARANCE
	)
	@Range(min = 100, max = 200)
	@Units(Units.PERCENT)
	default int mapScale()
	{
		return 100;
	}
}
