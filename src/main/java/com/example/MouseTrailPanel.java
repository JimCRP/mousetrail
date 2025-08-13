package com.example.mousetrail;

import net.runelite.client.ui.PluginPanel;

import javax.inject.Inject;
import javax.swing.*;
import java.awt.*;

public class MouseTrailPanel extends PluginPanel
{
    private final JPanel colorSwatch;

    @Inject
    public MouseTrailPanel(MouseTrailPlugin plugin, MouseTrailConfig config)
    {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Mouse Trail");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton chooseColor = new JButton("Choose Trail Color");
        chooseColor.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Pick a Trail Color", plugin.getTrailColor());
            if (chosen != null)
            {
                plugin.setTrailColor(chosen);
                colorSwatch.setBackground(chosen);
                colorSwatch.repaint();
            }
        });

        colorSwatch = new JPanel();
        colorSwatch.setPreferredSize(new Dimension(24, 24));
        colorSwatch.setBackground(config.trailColor());
        colorSwatch.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        top.add(chooseColor);
        top.add(colorSwatch);

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setText(
            "Use the button to pick a color.\n" +
            "Trail length and thickness are in the plugin settings."
        );
        info.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(title, BorderLayout.NORTH);
        add(top, BorderLayout.CENTER);
        add(info, BorderLayout.SOUTH);
    }
}
