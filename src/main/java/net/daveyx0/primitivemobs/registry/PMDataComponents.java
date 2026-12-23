package net.daveyx0.primitivemobs.registry;

import com.mojang.serialization.Codec;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PMDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, PrimitiveMobs.MOD_ID);

    /**
     * When true, Camouflage Armor dynamically samples blocks underneath the wearer.
     * When false, the armor keeps its current dyed color.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> CAMOUFLAGE_ENABLED =
            DATA_COMPONENTS.registerComponentType("camouflage_enabled", builder ->
                    builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * Registry ID of the block currently sampled by a piece of Camouflage Armor.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> CAMOUFLAGE_BLOCK =
            DATA_COMPONENTS.registerComponentType("camouflage_block", builder ->
                    builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    /**
     * Registry ID of the log block stored inside a Grove Sprite Wonder Sap item.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> LOG_BLOCK =
            DATA_COMPONENTS.registerComponentType("log_block", builder ->
                    builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    private PMDataComponents() {}
}
