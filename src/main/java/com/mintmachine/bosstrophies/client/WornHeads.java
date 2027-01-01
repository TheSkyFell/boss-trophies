package com.mintmachine.bosstrophies.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.mintmachine.bosstrophies.BossTrophiesMod;
import com.mintmachine.bosstrophies.TrophyContent;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Leaves out the head of someone who wears a boss's, so that their face doesn't look out of it. */
public final class WornHeads {
    private WornHeads() {}

    /** For each model being drawn: the parts to show again after it. */
    private static final Deque<List<ModelPart>> HIDDEN = new ArrayDeque<>();

    static void register(IEventBus game) {
        // Last, so that nobody calls off the drawing once the head is hidden.
        game.addListener(EventPriority.LOWEST, WornHeads::beforeDrawing);
        game.addListener(WornHeads::afterDrawing);
    }

    private static void beforeDrawing(RenderLivingEvent.Pre<?, ?> event) {
        List<ModelPart> parts = List.of();
        if (coversHead(event.getEntity())) {
            parts = headParts(event.getRenderer().getModel()).stream().filter(part -> part.visible).toList();
            parts.forEach(part -> part.visible = false);
        }
        HIDDEN.push(parts);
    }

    private static void afterDrawing(RenderLivingEvent.Post<?, ?> event) {
        if (!HIDDEN.isEmpty()) {
            HIDDEN.pop().forEach(part -> part.visible = true);
        }
    }

    private static List<ModelPart> headParts(EntityModel<?> model) {
        if (model instanceof HumanoidModel<?> person) {
            return List.of(person.head, person.hat);
        }
        return model instanceof HeadedModel headed ? List.of(headed.getHead()) : List.of();
    }

    /** Whether a boss's head is shown over this one's own. */
    private static boolean coversHead(LivingEntity wearer) {
        return covers(wearer.getItemBySlot(EquipmentSlot.HEAD)) || coversHelmet(wearer);
    }

    /** Whether a boss's head is shown over the helmet: one in an Accessories slot. */
    public static boolean coversHelmet(LivingEntity wearer) {
        return wearer instanceof Player && ModList.get().isLoaded(BossTrophiesMod.ACCESSORIES)
                && WornTrophy.shown(wearer).anyMatch(WornHeads::covers);
    }

    private static boolean covers(ItemStack stack) {
        if (!stack.is(TrophyContent.BOSS_TROPHY_ITEM)) {
            return false;
        }
        HeadMesh head = BossHeads.INSTANCE.get(stack.get(TrophyContent.TROPHY_OF.get()));
        return !head.isEmpty() && head.definition().covers();
    }
}
