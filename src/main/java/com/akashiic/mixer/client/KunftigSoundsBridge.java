package com.akashiic.mixer.client;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.akashic.kunftig.client.sound.api.KunftigSounds;
import com.akashiic.mixer.AkashicMixer;

import cpw.mods.fml.common.Loader;

/** Optional Kunftig: its {@code KunftigSounds}, when a version that has it is installed. Client thread. */
final class KunftigSoundsBridge {

    private static final boolean PRESENT = find();

    private KunftigSoundsBridge() {}

    /** Plays the sound on the entity through Kunftig; false when the mixer has to play it itself. */
    static boolean play(ResourceLocation sound, Entity entity, float volume, float pitch) {
        return PRESENT && Calls.play(sound, entity, volume, pitch);
    }

    private static boolean find() {
        if (!Loader.isModLoaded("kunftig")) return false;
        try {
            Class.forName(
                "com.akashic.kunftig.client.sound.api.KunftigSounds",
                false,
                KunftigSoundsBridge.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return false; // a Kunftig from before its entity sounds
        }
        AkashicMixer.LOG.info("AkashicMixer: entity sounds are played by Kunftig");
        return true;
    }

    /** Loaded only when Kunftig is there. */
    private static final class Calls {

        static boolean play(ResourceLocation sound, Entity entity, float volume, float pitch) {
            return KunftigSounds.play(sound, entity, volume, pitch);
        }
    }
}
