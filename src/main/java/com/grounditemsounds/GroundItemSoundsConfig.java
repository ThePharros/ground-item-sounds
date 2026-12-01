package com.grounditemsounds;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("grounditemsounds")
public interface GroundItemSoundsConfig extends Config
{
	@Range(max=100)
	@ConfigItem(
		keyName = "masterVolume",
		name = "Master Volume",
		description = "Sets the master volume of all ground item sounds.",
		position = 0
	)
	@Units(Units.PERCENT)
	default int masterVolume()
	{
		return 50;
	}

	@ConfigItem(
			keyName = "useOwnershipFilter",
			name = "Use ownership filter",
			description = "Only play sounds for items allowed by the Ground Items ownership filter.",
			position = 1
	)
	default boolean useOwnershipFilter()
	{
		return true;
	}

	@ConfigSection(
			name = "Highlighted",
			description = "Configure sound settings for highlighted items.",
			position = 2
	)
	String highlightSection = "highlightSection";

	@Range(max=100)
	@ConfigItem(
			keyName = "highlightVolume",
			name = "Highlight Volume",
			description = "Sets the sound volume for highlighted ground items.",
			section = highlightSection,
			position = 0
	)
	@Units(Units.PERCENT)
	default int highlightVolume()
	{
		return 100;
	}

	@ConfigItem(
			keyName = "highlightSound",
			name = "Highlight Sound",
			description = "Play a sound when an item on the Ground Items highlight list appears.",
			section = highlightSection,
			position = 1
	)
	default boolean highlightSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightSoundId",
		name = "highlight Sound ID",
		description = "Sets the ID for which sound effect should be played instead for highlighted items. Set to 0 to disable.<br>NOTE: Volume settings only work for sound effects if Sound Effects Volume is muted in-game, otherwise the sound gets played at the in-game setting volume.",
		section = highlightSection,
		position = 2
	)
	default int highlightSoundId() {return 0;}

	@ConfigSection(
			name = "Low Value",
			description = "Configure sound settings for low value items.",
			position = 3
	)
	String lowValueSection = "lowValueSection";

	@Range(max=100)
	@ConfigItem(
			keyName = "lowValueVolume",
			name = "Low Value Volume",
			description = "Sets the sound volume for low-valued ground items.",
			section = lowValueSection,
			position = 0
	)
	@Units(Units.PERCENT)
	default int lowValueVolume()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "lowValueSound",
		name = "Low Value Sound",
		description = "Play a sound when an item in the Ground Items low value tier appears.",
		section = lowValueSection,
		position = 1
	)
	default boolean lowValueSound()
	{
		return false;
	}

	@ConfigItem(
		keyName = "lowValueSoundId",
		name = "Low Value Sound ID",
		description = "Sets the ID for which sound effect should be played instead for low value items. Set to 0 to disable.<br>NOTE: Volume settings only work for sound effects if Sound Effects Volume is muted in-game, otherwise the sound gets played at the in-game setting volume.",
		section = lowValueSection,
		position = 2
	)
	default int lowValueSoundId() {return 0;}

	@ConfigSection(
			name = "Medium Value",
			description = "Configure sound settings for medium value items.",
			position = 4
	)
	String mediumValueSection = "mediumValueSection";

	@Range(max=100)
	@ConfigItem(
			keyName = "mediumValueVolume",
			name = "Medium Value Volume",
			description = "Sets the sound volume for medium-valued ground items.",
			section = mediumValueSection,
			position = 0
	)
	@Units(Units.PERCENT)
	default int mediumValueVolume()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "mediumValueSound",
		name = "Medium Value Sound",
		description = "Play a sound when an item in the Ground Items medium value tier appears.",
		section = mediumValueSection,
		position = 1
	)
	default boolean mediumValueSound()
	{
		return false;
	}

	@ConfigItem(
		keyName = "mediumValueSoundId",
		name = "Medium Value Sound ID",
		description = "Sets the ID for which sound effect should be played instead for medium value items. Set to 0 to disable.<br>NOTE: Volume settings only work for sound effects if Sound Effects Volume is muted in-game, otherwise the sound gets played at the in-game setting volume.",
		section = mediumValueSection,
		position = 2
	)
	default int mediumValueSoundId() {return 0;}

	@ConfigSection(
			name = "High Value",
			description = "Configure sound settings for high value items.",
			position = 5
	)
	String highValueSection = "highValueSection";

	@Range(max=100)
	@ConfigItem(
			keyName = "highValueVolume",
			name = "High Value Volume",
			description = "Sets the sound volume for high-valued ground items.",
			section = highValueSection,
			position = 0
	)
	@Units(Units.PERCENT)
	default int highValueVolume()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "highValueSound",
		name = "High Value Sound",
		description = "Play a sound when an item in the Ground Items high value tier appears.",
		section = highValueSection,
		position = 1
	)
	default boolean highValueSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highValueSoundId",
		name = "High Value Sound ID",
		description = "Sets the ID for which sound effect should be played instead for high value items. Set to 0 to disable.<br>NOTE: Volume settings only work for sound effects if Sound Effects Volume is muted in-game, otherwise the sound gets played at the in-game setting volume.",
		section = highValueSection,
		position = 2
	)
	default int highValueSoundId() {return 0;}

	@ConfigSection(
			name = "Insane Value",
			description = "Configure sound settings for insane value items.",
			position = 6
	)
	String insaneValueSection = "insaneValueSection";

	@Range(max=100)
	@ConfigItem(
			keyName = "insaneValueVolume",
			name = "Insane Value Volume",
			description = "Sets the sound volume for insane-valued ground items.",
			section = insaneValueSection,
			position = 0
	)
	@Units(Units.PERCENT)
	default int insaneValueVolume()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "insaneValueSound",
		name = "Insane Value Sound",
		description = "Play a sound when an item in the Ground Items insane value tier appears.",
		section = insaneValueSection,
		position = 1
	)
	default boolean insaneValueSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "insaneValueSoundId",
		name = "Insane Value Sound ID",
		description = "Sets the ID for which sound effect should be played instead for insane value items. Set to 0 to disable.<br>NOTE: Volume settings only work for sound effects if Sound Effects Volume is muted in-game, otherwise the sound gets played at the in-game setting volume.",
		section = insaneValueSection,
		position = 2
	)
	default int insaneValueSoundId() {return 0;}
}
