package com.example.mousetrail;

import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

import javax.inject.Inject;
import java.awt.*;
import java.util.Deque;

public class MouseTrailOverlay extends Overlay
{
    private final MouseTrailPlugin plugin;
    private final MouseTrailConfig config;

    @Inject
    public MouseTrailOverlay(MouseTrailPlugin plugin, MouseTrailConfig config)
    {
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    @Override
    public Dimension render(Graphics2D g)
    {
        Deque<Point> trail = plugin.getTrail();
        if (trail.isEmpty())
        {
            return null;
        }

        // Round caps for nicer look
        g.setStroke(new BasicStroke(
            Math.max(1, Math.min(10, config.trailThickness())),
            BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND
        ));

        Color base = plugin.getTrailColor();
        Point prev = null;
        int i = 0;
        int size = trail.size();

        for (Point p : trail)
        {
            if (prev != null)
            {
                float t = (float) i / Math.max(1, size - 1); // 0 (newest) -> 1 (oldest)
                float alpha = 1.0f - t;                      // fade newest->oldest
                int a = Math.round(alpha * 255);
                Color faded = new Color(base.getRed(), base.getGreen(), base.getBlue(), a);
                g.setColor(faded);
                g.drawLine(prev.x, prev.y, p.x, p.y);
            }
            prev = p;
            i++;
        }
        return null;
    }
}
