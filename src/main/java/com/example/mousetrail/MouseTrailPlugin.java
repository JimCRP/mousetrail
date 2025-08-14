package com.example.mousetrail;

import com.google.inject.Provides;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.input.MouseListener;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import javax.inject.Inject;
import java.awt.event.MouseEvent;
import java.util.LinkedList;
import java.awt.Color;

@PluginDescriptor(
        name = "Mouse Trail",
        description = "Mouse trail with time-based fade",
        tags = {"mouse", "trail"}
)

public class MouseTrailPlugin extends Plugin
{
    /** Simple point+time struct (no Lombok). */
    public static class TrailPoint
    {
        private final int x;
        private final int y;
        private final long timeMs;

        public TrailPoint(int x, int y, long timeMs)
        {
            this.x = x;
            this.y = y;
            this.timeMs = timeMs;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public long getTime() { return timeMs; }
    }

    private final LinkedList<TrailPoint> trail = new LinkedList<>();

    @Inject private OverlayManager overlayManager;
    @Inject private MouseManager mouseManager;
    @Inject private MouseTrailOverlay overlay;
    @Inject private MouseTrailConfig config;

    private final MouseListener mouseListener = new MouseAdapter()
    {
        @Override
        public MouseEvent mouseMoved(MouseEvent e)
        {
            addPoint(e);
            return e;
        }

        @Override
        public MouseEvent mouseDragged(MouseEvent e)
        {
            addPoint(e);
            return e;
        }
    };

    //private void addPoint(MouseEvent e)
    //{
    //    trail.addFirst(new TrailPoint(e.getX(), e.getY(), System.currentTimeMillis()));
    //}

    private void addPoint(MouseEvent e)
    {
        long now = System.currentTimeMillis();
        if (!trail.isEmpty()) {
            TrailPoint last = trail.getFirst();
            double dx = e.getX() - last.getX();
            double dy = e.getY() - last.getY();
            double dist = Math.hypot(dx, dy);

            if (dist > 100.0 || dist < 1.0) return; // distance filter
            if (now - last.getTime() > 100) return; // ignore if >100ms since last point
        }
        trail.addFirst(new TrailPoint(e.getX(), e.getY(), now));
    }


    /** Called by overlay each frame. Also prunes expired points. */
    LinkedList<TrailPoint> getTrail()
    {
        final long now = System.currentTimeMillis();
        final int fadeMs = getFadeTime(); // from config
        trail.removeIf(p -> now - p.getTime() > fadeMs);
        return trail;
    }

    int getFadeTime()
    {
        return config.fadeTime();
    }

    @Override
    protected void startUp()
    {
        overlayManager.add(overlay);
        mouseManager.registerMouseListener(mouseListener);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        mouseManager.unregisterMouseListener(mouseListener);
        trail.clear();
    }

    /** Keep this INSIDE the class. */
    @Provides
    MouseTrailConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(MouseTrailConfig.class);
    }

    int getTrailThickness()
    {
        return config.thickness();
    }

    Color getTrailColor()
    {
        return config.trailColor();
    }

    Color getTrailColor2()
    {
        return config.trailColor2();
    }

}
