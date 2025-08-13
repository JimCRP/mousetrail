package com.example.mousetrail;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

import java.awt.Color;

@ConfigGroup("mousetrail")
public interface MouseTrailConfig extends Config
{
    @ConfigItem(
        keyName = "trailLength",
        name = "Trail Length",
        description = "Number of points to keep in the trail"
    )
    @Range(min = 10, max = 200)
    default int trailLength()
    {
        return 50;
    }

    @ConfigItem(
        keyName = "trailThickness",
        name = "Trail Thickness",
        description = "Width of the trail in pixels"
    )
    @Range(min = 1, max = 10)
    default int trailThickness()
    {
        return 2;
    }

    @ConfigItem(
        keyName = "trailColor",
        name = "Trail Color",
        description = "Color of the mouse trail"
    )
    default Color trailColor()
    {
        return Color.RED;
    }
}
