package com.gorp.mg.init;

import com.gorp.mg.client.model.GauntletModel;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

public class ClientStartUp {

    private static final Logger LOGGER = LogManager.getLogger();

    // Called after all the other baked block models have been added to the modelRegistry
    // Allows us to manipulate the modelRegistry before BlockModelShapes caches them.
    @SubscribeEvent
    public static void onModelBakeEvent(ModelBakeEvent event)
    {
        // Find the existing model for ChessBoard - it will have been added automatically by vanilla due to our registration of
        //   of the item in StartupCommon.
        // Replace the mapping with our custom ChessboardModel.

        ModelResourceLocation itemModelResourceLocation = GauntletModel.modelResourceLocation;
        IBakedModel existingModel = event.getModelRegistry().get(itemModelResourceLocation);
        if (existingModel == null) {
            LOGGER.warn("Did not find the expected vanilla baked model for ChessboardModel in registry");
        } else if (existingModel instanceof GauntletModel) {
            LOGGER.warn("Tried to replace ChessboardModel twice");
        } else {
            GauntletModel customModel = new GauntletModel(existingModel);
            event.getModelRegistry().put(itemModelResourceLocation, customModel);
        }
    }
}

