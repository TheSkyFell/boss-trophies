package com.mintmachine.bosstrophies;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;

/** A boss trophy item, named after its boss ("Ignis Trophy"). It can be worn like a helmet. */
public class BossTrophyItem extends BlockItem {
    public BossTrophyItem(Block block, Properties props) {
        super(block, props);
    }

    /** A trophy of this boss. */
    public static ItemStack of(EntityType<?> type) {
        ItemStack stack = new ItemStack(TrophyContent.BOSS_TROPHY_ITEM.get());
        stack.set(TrophyContent.TROPHY_OF.get(), BuiltInRegistries.ENTITY_TYPE.getKey(type));
        return stack;
    }

    @Nullable
    public static EntityType<?> bossOf(ItemStack stack) {
        ResourceLocation id = stack.get(TrophyContent.TROPHY_OF.get());
        return id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    /**
     * Used in the air, it goes on the player's head if nothing is worn there. With Accessories it goes in the hat slot
     * instead, and that mod sees to it.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (ModList.get().isLoaded(BossTrophiesMod.ACCESSORIES)
                || !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide()) {
            player.setItemSlot(EquipmentSlot.HEAD, stack.copyWithCount(1));
            stack.consume(1, player);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public Component getName(ItemStack stack) {
        EntityType<?> type = bossOf(stack);
        return type == null ? super.getName(stack)
                : Component.translatable("item.boss_trophies.boss_trophy.named", type.getDescription());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ResourceLocation id = stack.get(TrophyContent.TROPHY_OF.get());
        if (id != null && bossOf(stack) == null) {
            lines.add(Component.translatable("item.boss_trophies.boss_trophy.missing", id.toString())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
