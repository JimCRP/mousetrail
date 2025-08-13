package com.example.mousetrail;

import com.google.inject.Provides;
import net.runelite.api.Client;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

import javax.inject.Inject;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;

@PluginDescriptor(
    name = "Mouse Trail",
    description = "Draws a fading, colored trail behind your mouse with a color wheel picker",
    tags = { "mouse", "trail", "color", "picker" }
)
public class MouseTrailPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private MouseManager mouseManager;
    @Inject private OverlayManager overlayManager;
    @Inject private MouseTrailOverlay overlay;
    @Inject private MouseTrailConfig config;
    @Inject private ConfigManager configManager;
    @Inject private ClientToolbar clientToolbar;
    @Inject private MouseTrailPanel panel;

    private final Deque<Point> trail = new ArrayDeque<>();
    private Color trailColor = Color.RED;
    private NavigationButton navButton;

    @Override
    protected void startUp()
    {
        // Restore saved color from config
        this.trailColor = config.trailColor();

        overlayManager.add(overlay);
        mouseManager.registerMouseListener(mouseListener);
        mouseManager.registerMouseMotionListener(mouseListener);

        // Create a simple icon for the sidebar (16x16) so the nav button shows up
        BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setColor(new Color(255, 0, 0, 220));
        g.fillOval(2, 2, 12, 12);
        g.dispose();

        navButton = NavigationButton.builder()
            .tooltip("Mouse Trail")
            .icon(icon)
            .priority(6)
            .panel(panel)
            .build();
        clientToolbar.addNavigation(navButton);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        mouseManager.unregisterMouseListener(mouseListener);
        mouseManager.unregisterMouseMotionListener(mouseListener);
        trail.clear();

        if (navButton != null)
        {
            clientToolbar.removeNavigation(navButton);
            navButton = null;
        }
    }

    public Deque<Point> getTrail()
    {
        return trail;
    }

    public Color getTrailColor()
    {
        return trailColor;
    }

    public void setTrailColor(Color color)
    {
        this.trailColor = color;
        // Persist to config so it's saved between sessions
        configManager.setConfiguration("mousetrail", "trailColor", color);
    }

    private final MouseAdapter mouseListener = new MouseAdapter()
    {
        @Override
        public void mouseMoved(MouseEvent e)
        {
            trail.addFirst(e.getPoint());
            int max = Math.max(10, Math.min(200, config.trailLength()));
            while (trail.size() > max)
            {
                trail.removeLast();
            }
        }
    };

    @Provides
    MouseTrailConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(MouseTrailConfig.class);
    }
}
