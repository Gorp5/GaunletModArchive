package com.gorp.mg.util;

import com.gorp.mg.blocks.gat.GATScreen;
import com.gorp.mg.blocks.spellTable.SpellTableScreen;
import com.gorp.mg.entity.render.MagicRenderer;
import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.init.RegistryHandler;


import net.minecraft.client.gui.ScreenManager;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ModularGauntlets.MOD_ID, bus = Bus.MOD, value = Dist.CLIENT)
public class ClientEventBusSubscriber {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        ScreenManager.registerFactory(RegistryHandler.GAT_BLOCK_CONTAINER.get(), GATScreen::new);
        ScreenManager.registerFactory(RegistryHandler.SPELL_TABLE_CONTAINER.get(), SpellTableScreen::new);

        RenderingRegistry.registerEntityRenderingHandler(RegistryHandler.MAGICPROJECTILE.get(), MagicRenderer::new);
    }
}