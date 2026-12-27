package velrondevs.botania.client.core.handler;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

import velrondevs.botania.registry.BotaniaSounds;
import velrondevs.botania.xplat.BotaniaConfig;

import java.util.Random;

public final class AmbientMusicHandler {
	private static final float CHANCE = 0.15F;
	private static final Random RANDOM = new Random();
	private static final Music AMBIENT = new Music(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BotaniaSounds.ambientMusic), 12000, 24000, false);

	public static void onSelectMusic(SelectMusicEvent event) {
		// the Gaia Guardian fight music takes the place of any other music while the player is in the arena
		if (GaiaFightMusicHandler.onSelectMusic(event)) {
			return;
		}
		if (BotaniaConfig.client() == null || !BotaniaConfig.client().ambientMusicEnabled()) {
			return;
		}
		Music original = event.getOriginalMusic();
		if (original == null || !original.sound().value().location().equals(Musics.GAME.sound().value().location())) {
			return;
		}
		SoundInstance playing = event.getPlayingMusic();
		if (playing != null) {
			if (playing.getIdentifier().equals(BotaniaSounds.ambientMusic.location())) {
				event.setMusic(AMBIENT);
			}
			return;
		}
		if (RANDOM.nextFloat() < CHANCE) {
			event.setMusic(AMBIENT);
		}
	}

	private AmbientMusicHandler() {}
}
