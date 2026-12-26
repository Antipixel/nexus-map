package net.antipixel.nexus;

import java.awt.Rectangle;
import java.util.IdentityHashMap;
import java.util.Map;
import net.antipixel.nexus.ui.UIComponent;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;

/**
 * One layout per menu opening. Keep positions in the definitions' native
 * coordinates, even for hidden pages. Never rescale already rounded pixels.
 */
final class MapLayout
{
	static final int WIDTH = 478;
	static final int HEIGHT = 272;
	private static final int LEFT = 7;
	private static final int TOP = 35;

	private final Widget frame;
	private Widget host;
	private int nativeWidth;
	private int nativeHeight;
	private final Map<UIComponent, Rectangle> items = new IdentityHashMap<>();
	private int requested = 100;
	private int percent = 100;

	MapLayout(Widget frame)
	{
		this.frame = frame;
	}

	void add(UIComponent item, int x, int y, int width, int height)
	{
		Rectangle bounds = new Rectangle(x, y, width, height);
		items.put(item, bounds);
		place(item, bounds);
	}

	void move(UIComponent item, int x, int y)
	{
		Rectangle bounds = items.get(item);
		if (bounds != null)
		{
			bounds.setLocation(x, y);
			place(item, bounds);
			item.getWidget().revalidate();
		}
	}

	private void place(UIComponent item, Rectangle original)
	{
		Rectangle bounds = scale(original, percent);
		item.setPosition(LEFT + bounds.x, TOP + bounds.y);
		item.setSize(bounds.width, bounds.height);
	}

	// Scale centres so the enlarged hover and its smaller button stay concentric.
	static Rectangle scale(Rectangle original, int percent)
	{
		int width = pixels(original.width, percent);
		int height = pixels(original.height, percent);
		if (original.width == WIDTH && original.height == HEIGHT)
		{
			// The index layers slide vertically on hover. Round just the
			// displacement, independently of the scaled image height.
			return new Rectangle(0, pixels(original.y, percent), width, height);
		}
		int x = (int) Math.round(original.getCenterX() * percent / 100 - width / 2.0);
		int y = (int) Math.round(original.getCenterY() * percent / 100 - height / 2.0);
		// Three neighbour buttons touch the right edge. Rounding their
		// centres and widths separately can otherwise put one pixel outside.
		int right = pixels(WIDTH, percent);
		int bottom = pixels(HEIGHT, percent);
		return new Rectangle(Math.min(x, right - width), Math.min(y, bottom - height), width, height);
	}

	private static int pixels(int value, int percent)
	{
		return Math.floorDiv(value * percent + 50, 100);
	}

	// Invert nearest-pixel rounding. For example 125% needs 598 x 340.
	static int fit(int requested, int width, int height)
	{
		int horizontal = (width * 100 + 49) / WIDTH;
		int vertical = (height * 100 + 49) / HEIGHT;
		return Math.max(100, Math.min(requested, Math.min(horizontal, vertical)));
	}

	static int available(int parent, int offset, int mode)
	{
		if (mode >= WidgetPositionMode.LEFT_16384THS)
		{
			offset = parent * offset >> 14;
		}
		boolean centred = mode == WidgetPositionMode.ABSOLUTE_CENTER || mode == WidgetPositionMode.CENTER_16384THS;
		return parent - Math.abs(offset) * (centred ? 2 : 1);
	}

	void setScale(int requested)
	{
		this.requested = Math.max(100, Math.min(requested, 200));
		refresh();
	}

	// FRAME can fill UNIVERSE, which in turn fills the 512 x 334 modal
	// minus its margins. Only follow those specific size relationships.
	private Widget findHost()
	{
		Widget layer = frame;
		if (fillsParent(layer))
		{
			layer = layer.getParent();
			if (layer != null && layer.getId() == InterfaceID.TelenexusTeleport.UNIVERSE && fillsParent(layer))
			{
				layer = layer.getParent();
			}
		}
		if (layer == null || layer.getWidthMode() != WidgetSizeMode.ABSOLUTE
			|| layer.getHeightMode() != WidgetSizeMode.ABSOLUTE)
		{
			return null;
		}
		switch (layer.getId())
		{
			case InterfaceID.TelenexusTeleport.FRAME:
			case InterfaceID.TelenexusTeleport.UNIVERSE:
			case InterfaceID.ToplevelOsrsStretch.MAINMODAL:
			case InterfaceID.ToplevelPreEoc.MAINMODAL:
				return layer;
			default:
				return null;
		}
	}

	private static boolean fillsParent(Widget widget)
	{
		return widget.getWidthMode() == WidgetSizeMode.MINUS && widget.getHeightMode() == WidgetSizeMode.MINUS;
	}

	private int fittedScale()
	{
		if (requested == 100)
		{
			return 100;
		}
		Widget candidate = findHost();
		if (candidate == null || candidate.getParent() == null || frame.getWidth() < LEFT + WIDTH
			|| frame.getHeight() < TOP + HEIGHT)
		{
			return 100;
		}
		if (host == null)
		{
			host = candidate;
			nativeWidth = host.getOriginalWidth();
			nativeHeight = host.getOriginalHeight();
		}
		if (host != candidate)
		{
			// Restore the old host before moving between resizable layouts.
			return 100;
		}

		Widget parent = host.getParent();
		int width = available(parent.getWidth(), host.getOriginalX(), host.getXPositionMode());
		int height = available(parent.getHeight(), host.getOriginalY(), host.getYPositionMode());
		return fit(requested, width - nativeWidth + WIDTH, height - nativeHeight + HEIGHT);
	}

	// Only reflow when the effective scale changes, including on client resize.
	void refresh()
	{
		// The modal is shared. If the client or another plugin has changed
		// an axis, leave that value alone and withdraw the enlargement.
		boolean ownsWidth = host == null || host.getOriginalWidth() == nativeWidth + pixels(WIDTH, percent) - WIDTH;
		boolean ownsHeight = host == null || host.getOriginalHeight() == nativeHeight + pixels(HEIGHT, percent) - HEIGHT;
		if (!ownsWidth || !ownsHeight)
		{
			requested = 100;
		}
		int next = fittedScale();
		if (next != percent)
		{
			// Leave the title, checkbox and border insets at their native size.
			percent = next;
			if (ownsWidth)
			{
				host.setOriginalWidth(nativeWidth + pixels(WIDTH, percent) - WIDTH);
			}
			if (ownsHeight)
			{
				host.setOriginalHeight(nativeHeight + pixels(HEIGHT, percent) - HEIGHT);
			}
			items.forEach(this::place);
			host.revalidate();
			host.revalidateScroll();
			if (host != frame)
			{
				frame.revalidate();
				frame.revalidateScroll();
			}
		}
		if (percent == 100)
		{
			host = null;
		}
	}
}
