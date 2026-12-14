package com.shieldswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;

public class ShieldSwapClient implements ClientModInitializer {
    private static int swappedFrom = -1;
    private static int swappedTo = -1;
    private static int ticksLeft = 0;
    private static boolean toggleWasDown = false;
    private static boolean menuWasDown = false;

    @Override
    public void onInitializeClient() {
        Cfg.load();
        AttackEntityCallback.EVENT.register(ShieldSwapClient::onAttack);
        ClientTickEvents.END_CLIENT_TICK.register(ShieldSwapClient::onTick);
    }

    private static InteractionResult onAttack(Player player, Level level, InteractionHand hand,
                                              Entity entity, @Nullable EntityHitResult hit) {
        Cfg cfg = Cfg.get();
        if (!cfg.enabled || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;

        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() == null && !cfg.allowOnServers) return InteractionResult.PASS;

        if (!(entity instanceof LivingEntity target) || !target.isBlocking()) return InteractionResult.PASS;

        Inventory inv = player.getInventory();
        int current = inv.getSelectedSlot();
        if (isValid(player, inv.getItem(current))) return InteractionResult.PASS;

        for (int i = 0; i < 9; i++) {
            if (i != current && isValid(player, inv.getItem(i))) {
                inv.setSelectedSlot(i);
                swappedFrom = current;
                swappedTo = i;
                ticksLeft = Math.max(1, cfg.restoreDelayTicks);
                break;
            }
        }
        return InteractionResult.PASS;
    }

    /** Only a sword or a mace with Breach >= 4 AND Unbreaking >= 3. */
    private static boolean isValid(Player player, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (!(stack.is(ItemTags.SWORDS) || stack.is(Items.MACE))) return false;
        var enchants = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        int breach = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.BREACH), stack);
        int unbreaking = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.UNBREAKING), stack);
        Cfg cfg = Cfg.get();
        return breach >= cfg.minBreach && unbreaking >= cfg.minUnbreaking;
    }

    private static void onTick(Minecraft mc) {
        if (mc.player == null) return;

        if (ticksLeft > 0 && --ticksLeft == 0) {
            Inventory inv = mc.player.getInventory();
            if (inv.getSelectedSlot() == swappedTo && swappedFrom >= 0) {
                inv.setSelectedSlot(swappedFrom);
            }
            swappedFrom = swappedTo = -1;
        }

        // Own key polling: binds are NOT registered in Minecraft's Controls screen.
        if (mc.screen != null) {
            toggleWasDown = menuWasDown = true; // avoid firing right after closing a screen
            return;
        }
        Cfg cfg = Cfg.get();

        boolean toggleDown = isDown(mc, cfg.toggleKey);
        if (toggleDown && !toggleWasDown) {
            cfg.enabled = !cfg.enabled;
            Cfg.save();
            mc.player.displayClientMessage(
                    Component.literal("Shield Swap: " + (cfg.enabled ? "ON" : "OFF")), true);
        }
        toggleWasDown = toggleDown;

        boolean menuDown = isDown(mc, cfg.menuKey);
        if (menuDown && !menuWasDown) {
            mc.setScreen(new MenuScreen());
        }
        menuWasDown = menuDown;
    }

    private static boolean isDown(Minecraft mc, int code) {
        return code > 0 && InputConstants.isKeyDown(mc.getWindow(), code);
    }
}
