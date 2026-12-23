package net.daveyx0.primitivemobs.item;

import net.daveyx0.primitivemobs.entity.item.PrimitiveThrowableEggEntity;
import net.daveyx0.primitivemobs.entity.item.SpiderEggEntity;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.util.PMClientHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

public class PrimitiveEggItem extends Item implements ProjectileItem {
    private final Supplier<? extends EntityType<?>> spawnEntity;
    private final int spawnChance;
    private final boolean foil;
    private final boolean spiderEgg;
    private final String tooltipKey;

    public PrimitiveEggItem(Properties properties, Supplier<? extends EntityType<?>> spawnEntity,
                            int spawnChance, boolean foil, boolean spiderEgg, String tooltipKey) {
        super(properties.stacksTo(16));
        this.spawnEntity = spawnEntity;
        this.spawnChance = Math.max(1, spawnChance);
        this.foil = foil;
        this.spiderEgg = spiderEgg;
        this.tooltipKey = tooltipKey;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return foil || super.isFoil(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EGG_THROW, SoundSource.PLAYERS, 0.5F,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

        if (!level.isClientSide) {
            PrimitiveThrowableEggEntity projectile = spiderEgg
                    ? new SpiderEggEntity(level, player)
                    : PrimitiveThrowableEggEntity.createForShooter(level, player, spawnEntity.get(), spawnChance, this);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(projectile);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        if (spiderEgg) {
            return new SpiderEggEntity(level, pos.x(), pos.y(), pos.z());
        }
        return PrimitiveThrowableEggEntity.createAtPosition(level, pos.x(), pos.y(), pos.z(), spawnEntity.get(), spawnChance, this);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (tooltipKey != null) {
            if (PMClientHooks.isShiftDown() || flag.isAdvanced()) {
                tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.YELLOW));
            } else {
                tooltip.add(Component.translatable("tooltip.primitivemobs.hold_shift")
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            }
        }
    }
}
