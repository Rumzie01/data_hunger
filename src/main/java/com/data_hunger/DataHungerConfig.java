package com.data_hunger;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("DataHunger")
public interface DataHungerConfig extends Config
{
	@ConfigItem(
		keyName = "DataHunger",
		name = "Data Hunger Plugin",
		description = "Yo you just got hungry for data ;)"
	)
	default String greeting()
	{
		return "Hello hungry data";
	}
}
