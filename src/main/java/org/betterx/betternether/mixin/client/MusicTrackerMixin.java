package org.betterx.betternether.mixin.client;

import org.betterx.betternether.client.ClientOptions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicTrackerMixin {
    @Unique private static final float bn_FADE_STEP = 0.01F;

    @Shadow @Final private Minecraft minecraft;
    @Shadow private SoundInstance currentMusic;

    @Unique private SoundInstance bn_fadingMusic;
    @Unique private float bn_gain = 1.0F;

    @Unique
    private boolean bn_blendingEnabled(Music music) {
        return music != Musics.MENU && music != Musics.CREDITS && music != Musics.END_BOSS
                && minecraft.player != null && minecraft.level != null
                && minecraft.level.dimension() == Level.NETHER && ClientOptions.blendBiomeMusic();
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), ordinal = 0)
    private Music bn_blendBiomeTransition(Music target) {
        if (!bn_blendingEnabled(target)) {
            if (bn_fadingMusic != null && bn_fadingMusic == currentMusic) {
                bn_setGain(1.0F);
            }
            bn_fadingMusic = null;
            return target;
        }

        if (!(currentMusic instanceof AbstractSoundInstanceAccessor)
                || !minecraft.getSoundManager().isActive(currentMusic)) {
            bn_fadingMusic = null;
            return target;
        }

        if (bn_fadingMusic != currentMusic) {
            bn_fadingMusic = currentMusic;
            bn_gain = 1.0F;
        }

        boolean replacing = target.replaceCurrentMusic()
                && !target.getEvent().value().getLocation().equals(currentMusic.getLocation());
        if (replacing) {
            if (bn_gain > bn_FADE_STEP) {
                bn_setGain(Math.max(bn_FADE_STEP, bn_gain - bn_FADE_STEP));
                return new Music(target.getEvent(), target.getMinDelay(), target.getMaxDelay(), false);
            }
        } else if (bn_gain < 1.0F) {
            bn_setGain(Math.min(1.0F, bn_gain + bn_FADE_STEP));
        }
        return target;
    }

    @Inject(method = "startPlaying", at = @At("TAIL"))
    private void bn_beginFadeIn(Music music, CallbackInfo ci) {
        if (bn_blendingEnabled(music)
                && currentMusic instanceof AbstractSoundInstanceAccessor) {
            bn_fadingMusic = currentMusic;
            // A zero gain stops the sound channel in Minecraft 1.20.1.
            bn_setGain(bn_FADE_STEP);
        }
    }

    @Unique
    private void bn_setGain(float gain) {
        bn_gain = gain;
        if (bn_fadingMusic instanceof AbstractSoundInstanceAccessor accessor) {
            accessor.setVolume(gain);
            minecraft.getSoundManager().updateSourceVolume(
                    bn_fadingMusic.getSource(),
                    minecraft.options.getSoundSourceVolume(bn_fadingMusic.getSource())
            );
        }
    }
}
