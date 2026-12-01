package com.grounditemsounds;

import com.google.inject.Provides;
import com.grounditemsounds.vendor.ItemList;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import javax.inject.Inject;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.api.TileItem;
import static net.runelite.api.TileItem.OWNERSHIP_GROUP;
import static net.runelite.api.TileItem.OWNERSHIP_OTHER;
import static net.runelite.api.TileItem.OWNERSHIP_SELF;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.audio.AudioPlayer;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.grounditems.GroundItemsConfig;
import net.runelite.client.plugins.grounditems.config.OwnershipFilterMode;
import net.runelite.client.util.Filepath;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Ground Item Sounds",
	description = "Plays sounds for ground items based on your Ground Items settings.",
	internalName = "ground-item-sounds",
	legacyDataDirectory = "ground-item-sounds",
	tags = {"sound", "sounds", "ground", "item", "sfx", "audio", "drop", "loot", "notification"}
)
public class GroundItemSoundsPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private GroundItemSoundsConfig config;

	@Provides
	GroundItemSoundsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(GroundItemSoundsConfig.class);
	}

	@Inject
	private ConfigManager configManager;

	private GroundItemsConfig groundItemsConfig;

	@Inject
	private ItemManager itemManager;

	private final AudioPlayer audioPlayer = new AudioPlayer();
	private static final String HIGHLIGHTED_SOUND_FILE = "highlighted_sound.wav";
	private static final String LOW_SOUND_FILE = "low_sound.wav";
	private static final String MEDIUM_SOUND_FILE = "medium_sound.wav";
	private static final String HIGH_SOUND_FILE = "high_sound.wav";
	private static final String INSANE_SOUND_FILE = "insane_sound.wav";
	private static final String[] SOUND_FILES = new String[]{
		HIGHLIGHTED_SOUND_FILE,
		LOW_SOUND_FILE,
		MEDIUM_SOUND_FILE,
		HIGH_SOUND_FILE,
		INSANE_SOUND_FILE
	};
	private Filepath soundsDirectory;
	private ItemList highlightedItems = new ItemList(Collections.emptyList());
	private ItemList hiddenItems = new ItemList(Collections.emptyList());
	private enum ItemType
	{
		HIGHLIGHTED,
		HIDDEN,
		OTHER
	}

	@Override
	protected void startUp() throws IOException
	{
		groundItemsConfig = configManager.getConfig(GroundItemsConfig.class);
		soundsDirectory = getPluginDirectory();
		initSoundFiles();
		updateItemLists();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged configChanged)
	{
		if (configChanged.getGroup().equals(GroundItemsConfig.GROUP)
			&& (configChanged.getKey().equals("highlightedItems") || configChanged.getKey().equals("hiddenItems")))
		{
			updateItemLists();
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned itemSpawned)
	{
		final TileItem item = itemSpawned.getItem();
		final int id = item.getId();
		final ItemComposition itemComposition = itemManager.getItemComposition(id);
		final String name = itemComposition.getName();
		final int quantity = item.getQuantity();

		if (config.useOwnershipFilter() && !shouldPlaySound(groundItemsConfig.ownershipFilterMode(), item.getOwnership(), client.getVarbitValue(VarbitID.IRONMAN)))
		{
			return;
		}

		final ItemType itemType = getItemType(name, quantity);
		if (itemType == ItemType.HIGHLIGHTED && config.highlightSound())
		{
			playSound(HIGHLIGHTED_SOUND_FILE, config.highlightVolume(), config.highlightSoundId());
			return;
		}

		if (itemType == ItemType.HIDDEN)
		{
			return;
		}

		final long gePrice = itemManager.getItemPrice(id) * quantity;
		final long haPrice = (long) itemComposition.getHaPrice() * quantity;
		final long value = getValueByMode(gePrice, haPrice);

		if (config.lowValueSound() && value >= groundItemsConfig.lowValuePrice() && value < groundItemsConfig.mediumValuePrice())
		{
			playSound(LOW_SOUND_FILE, config.lowValueVolume(), config.lowValueSoundId());
		}
		if (config.mediumValueSound() && value >= groundItemsConfig.mediumValuePrice() && value < groundItemsConfig.highValuePrice())
		{
			playSound(MEDIUM_SOUND_FILE, config.mediumValueVolume(), config.mediumValueSoundId());
		}
		if (config.highValueSound() && value >= groundItemsConfig.highValuePrice() && value < groundItemsConfig.insaneValuePrice())
		{
			playSound(HIGH_SOUND_FILE, config.highValueVolume(), config.highValueSoundId());
		}
		if (config.insaneValueSound() && value >= groundItemsConfig.insaneValuePrice())
		{
			playSound(INSANE_SOUND_FILE, config.insaneValueVolume(), config.insaneValueSoundId());
		}
	}

	private void playSound(String fileName, int volume, int soundId)
	{
		if (soundId != 0)
		{
			client.playSoundEffect(soundId, volume);
		} else
		{
			try
			{
				audioPlayer.play(soundsDirectory.joinSegment(fileName), linearTodB(volume));
			}
			catch (LineUnavailableException | UnsupportedAudioFileException | IOException e)
			{
				log.warn("Sound file error", e);
			}
		}
	}

	private boolean shouldPlaySound(OwnershipFilterMode filterMode, int ownership, int accountType)
	{
		switch (filterMode)
		{
			case DROPS:
				return ownership == OWNERSHIP_SELF || ownership == OWNERSHIP_GROUP;
			case TAKEABLE:
				return ownership != OWNERSHIP_OTHER || accountType == 0; // Mains can always take items
			default:
				return true;
		}
	}

	// converts linear power ratio to dB (e.g. 50% -> -3.01dB)
	private float linearTodB(int volume)
	{
		float vol = volume/100.0f;
		vol *= config.masterVolume()/100.0f;
		return 20.0f * (float) Math.log10(vol);
	}

	private void initSoundFiles() throws IOException
	{
		soundsDirectory.createDirectories();

		for (String fileName : SOUND_FILES)
		{
			Filepath soundFile = soundsDirectory.joinSegment(fileName);
			if (soundFile.exists())
			{
				continue;
			}

			try (InputStream defaultSound = GroundItemSoundsPlugin.class.getResourceAsStream("/" + fileName))
			{
				soundFile.write(defaultSound.readAllBytes());
			}
			catch (IOException e)
			{
				log.warn("Unable to create default sound file {}", soundFile, e);
			}
		}
	}

	private long getValueByMode(long gePrice, long haPrice)
	{
		switch (groundItemsConfig.valueCalculationMode())
		{
			case GE:
				return gePrice;
			case HA:
				return haPrice;
			default: // Highest
				return Math.max(gePrice, haPrice);
		}
	}

	private void updateItemLists()
	{
		highlightedItems = new ItemList(Text.fromCSV(groundItemsConfig.getHighlightItems()));
		hiddenItems = new ItemList(Text.fromCSV(groundItemsConfig.getHiddenItems()));
	}

	private ItemType getItemType(String name, int quantity)
	{
		int hl = highlightedItems.matches(name, quantity);
		int hi = hiddenItems.matches(name, quantity);

		if (hl == ItemList.EXACT || hl == ItemList.WILDCARD)
		{
			return ItemType.HIGHLIGHTED;
		}

		if (hi == ItemList.EXACT || hi == ItemList.WILDCARD)
		{
			return ItemType.HIDDEN;
		}

		return ItemType.OTHER;
	}
}
