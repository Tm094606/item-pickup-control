package com.example.pickupcontrol;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "pickupcontrol", name = "Pickup Control", version = "1.0", acceptableRemoteVersions = "*")
public class PickupControl {

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    // কাছে গেলে অটো-পিকআপ বন্ধ, শুধু শিফট চেপে থাকলে উঠবে
    @SubscribeEvent
    public void onPickup(EntityItemPickupEvent event) {
        if (!event.getEntityPlayer().isSneaking()) {
            event.setCanceled(true);
        }
    }

    // আইটেমের ওপর রাইট ক্লিক করলে উঠবে
    @SubscribeEvent
    public void onRightClick(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        if (!(event.getTarget() instanceof EntityItem)) return;

        event.setCanceled(true);
        if (event.getWorld().isRemote) return;

        EntityPlayer player = event.getEntityPlayer();
        EntityItem entityItem = (EntityItem) event.getTarget();
        ItemStack stack = entityItem.getItem();
        int before = stack.getCount();

        player.inventory.addItemStackToInventory(stack);

        int picked = before - stack.getCount();
        if (picked > 0) {
            player.onItemPickup(entityItem, picked);
        }
        if (stack.isEmpty()) {
            entityItem.setDead();
        }
    }
}
