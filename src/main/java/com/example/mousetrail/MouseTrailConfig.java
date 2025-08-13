package com.example.mousetrail;

import java.awt.Color;                      // <-- add this
import net.runelite.client.config.Alpha;    // <-- and this
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("mousetrail")
public interface MouseTrailConfig extends Config
{
    @ConfigItem(
            keyName = "fadeTime",
            name = "Fade Duration (ms)",
            description = "How long before the trail fully disappears"
    )
    @Range(min = 100, max = 5000)
    default int fadeTime()
    {
        return 500;
    }

    @ConfigItem(
            keyName = "thickness",
            name = "Trail Thickness",
            description = "How thick the mouse trail is"
    )
    @Range(min = 1, max = 10)
    default int thickness()
    {
        return 2;
    }

    @ConfigItem(
            keyName = "trailColor",
            name = "Trail Color",
            description = "Color of the mouse trail",
            position = 1
    )
    @Alpha
    default Color trailColor()
    {
        return new Color(255, 0, 0, 255); // red
    }

    @ConfigItem(
            keyName = "trailColor2",
            name = "Second Trail Color",
            description = "Second color used for gradient",
            position = 2
    )
    @Alpha
    default Color trailColor2()
    {
        return new Color(0, 0, 255, 255); // default blue
    }

}
