package net.daveyx0.primitivemobs.item;

import net.daveyx0.primitivemobs.entity.monster.BabySpiderEntity;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SpiderEggShellItem extends Item {
    public SpiderEggShellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof BabySpiderEntity spider && spider.isAlive() && spider.getGrowthLevel() == 0) {
            if (!player.level().isClientSide) {
                ItemEntity egg = new ItemEntity(spider.level(), spider.getX(), spider.getY() + 0.5D, spider.getZ(),
                        new ItemStack(PMRegistry.SPIDER_EGG.get()));
                egg.setDefaultPickUpDelay();
                spider.level().addFreshEntity(egg);
                stack.consume(1, player);
                spider.discard();
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.primitivemobs.spider_eggshell").withStyle(ChatFormatting.GRAY));
    }
}
