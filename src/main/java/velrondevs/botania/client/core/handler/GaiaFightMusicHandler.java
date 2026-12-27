package velrondevs.botania.client.core.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.Music;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

import velrondevs.botania.common.entity.GaiaGuardianEntity;
import velrondevs.botania.registry.BotaniaSounds;

/**
 * Plays the Gaia Guardian fight music as the situational music of the client while the local player is inside of the
 * arena of an active fight. It replaces whatever music was playing (including the ambient music) and stops when the
 * fight ends or the player leaves the arena.
 */
public final class GaiaFightMusicHandler {
	private static final Music GAIA_1 = new Music(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BotaniaSounds.gaiaMusic1), 0, 0, true);
	private static final Music GAIA_2 = new Music(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BotaniaSounds.gaiaMusic2), 0, 0, true);

	/**
	 * @return true if the music of this event was decided by the fight (and so nothing else should change it)
	 */
	public static boolean onSelectMusic(SelectMusicEvent event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}

		Boolean hardMode = GaiaGuardianEntity.isGaiaFightHardMode(player);
		if (hardMode != null) {
			event.overrideMusic(hardMode ? GAIA_2 : GAIA_1);
			return true;
		}

		// the fight is over (or the player left): stop the fight music right away instead of letting it finish
		SoundInstance playing = event.getPlayingMusic();
		if (playing != null && (playing.getLocation().equals(BotaniaSounds.gaiaMusic1.getLocation())
				|| playing.getLocation().equals(BotaniaSounds.gaiaMusic2.getLocation()))) {
			Minecraft.getInstance().getMusicManager().stopPlaying();
		}
		return false;
	}

	private GaiaFightMusicHandler() {}
}
