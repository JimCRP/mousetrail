package com.example.mousetrail;

import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

import javax.inject.Inject;
import java.awt.*;
import java.util.LinkedList;

public class MouseTrailOverlay extends Overlay
{
    private final MouseTrailPlugin plugin;

    @Inject
    public MouseTrailOverlay(MouseTrailPlugin plugin)
    {
        this.plugin = plugin;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ALWAYS_ON_TOP); // Draw on top of UI
        setPriority(OverlayPriority.HIGH);
    }

    @Override
    public Dimension render(Graphics2D g)
    {
        LinkedList<MouseTrailPlugin.TrailPoint> trail = plugin.getTrail();
        if (trail == null || trail.size() < 2)
            return null;

        final int thickness = plugin.getTrailThickness();
        final Color colorStart = plugin.getTrailColor();
        final Color colorEnd = plugin.getTrailColor2();

        // Skip segments that jump too far (prevents ghost lines)
        final double maxDistance = 100.0;

        g.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int size = trail.size();

        for (int i = 0; i < size - 1; i++)
        {
            MouseTrailPlugin.TrailPoint p1 = trail.get(i);
            MouseTrailPlugin.TrailPoint p2 = trail.get(i + 1);

            double dx = p1.getX() - p2.getX();
            double dy = p1.getY() - p2.getY();
            double dist = Math.hypot(dx, dy);
            if (dist > maxDistance)
                continue;

            // compute blend based on position in trail (0 = newest, 1 = oldest)
            float ratio = i / (float) (size - 1);

            int r = (int) (colorStart.getRed() * (1 - ratio) + colorEnd.getRed() * ratio);
            int gr = (int) (colorStart.getGreen() * (1 - ratio) + colorEnd.getGreen() * ratio);
            int b = (int) (colorStart.getBlue() * (1 - ratio) + colorEnd.getBlue() * ratio);

            // keep alpha fading with age
            long now = System.currentTimeMillis();
            float age = (now - p1.getTime()) / (float) plugin.getFadeTime();
            if (age > 1f) continue;
            float alpha = 1f - age;
            int a = Math.min(255, Math.max(0, Math.round(alpha * 255f)));

            g.setColor(new Color(r, gr, b, a));
            g.drawLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        }

        return null;
    }

}
