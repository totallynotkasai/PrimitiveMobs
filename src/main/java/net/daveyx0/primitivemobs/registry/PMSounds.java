package net.daveyx0.primitivemobs.registry;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PMSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, PrimitiveMobs.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BRAIN_SLIME_CHARGE = register("entity.brainslime.slimecharge");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_SPIDER_SCREECH = register("entity.motherspider.spiderscreech");

    public static final DeferredHolder<SoundEvent, SoundEvent> GROVE_SPRITE_ANGRY = register("entity.grovesprite.angry");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROVE_SPRITE_DEATH = register("entity.grovesprite.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROVE_SPRITE_FRIEND = register("entity.grovesprite.friend");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROVE_SPRITE_HURT = register("entity.grovesprite.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROVE_SPRITE_IDLE = register("entity.grovesprite.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROVE_SPRITE_THANKS = register("entity.grovesprite.thanks");

    public static final DeferredHolder<SoundEvent, SoundEvent> TROLLAGER_IDLE = register("entity.trollager.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROLLAGER_HIT = register("entity.trollager.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROLLAGER_DEATH = register("entity.trollager.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROLLAGER_ATTACK = register("entity.trollager.attack");

    public static final DeferredHolder<SoundEvent, SoundEvent> HARPY_IDLE = register("entity.harpy.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> HARPY_HURT = register("entity.harpy.hurt");

    public static final DeferredHolder<SoundEvent, SoundEvent> FLAME_SPEWER_IDLE = register("entity.flamespewer.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> VOID_EYE_IDLE = register("entity.voideye.idle");

    public static final DeferredHolder<SoundEvent, SoundEvent> SQUISH = register("block.squish");

    private PMSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> register(String id) {
        return SOUND_EVENTS.register(id, () -> SoundEvent.createVariableRangeEvent(PrimitiveMobs.rl(id)));
    }
}
