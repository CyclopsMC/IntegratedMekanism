package org.cyclops.integratedmekanism.modcompat.integratedstorage.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.cyclops.cyclopscore.init.ModBase;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.battery.MekanismBatteryTypes;
import org.cyclops.integratedstorage.IntegratedStorage;
import org.cyclops.integratedstorage.api.battery.client.IBatteryTypeClientRegistry;
import org.cyclops.integratedstorage.block.BlockIngredientBatteryConfig;
import org.cyclops.integratedstorage.client.render.blockentity.ItemStackBlockEntityIngredientBatteryRender;

/**
 * Client handlers of the chemical battery.
 * @author rubensworks
 */
public final class ChemicalBatteryTypeClients {

    private ChemicalBatteryTypeClients() {
    }

    public static void register(ModBase<?> mod) {
        IntegratedStorage._instance.getRegistryManager().getRegistry(IBatteryTypeClientRegistry.class)
                .register(MekanismBatteryTypes.CHEMICAL, new ChemicalBatteryTypeClient());
        mod.getModEventBus().addListener((RegisterClientExtensionsEvent event) -> registerItemRenderers(mod, event));
    }

    // The item models render through the battery renderer, which draws the contents
    private static void registerItemRenderers(ModBase<?> mod, RegisterClientExtensionsEvent event) {
        IClientItemExtensions extensions = new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new ItemStackBlockEntityIngredientBatteryRender();
                }
                return renderer;
            }
        };
        event.registerItem(extensions,
                BuiltInRegistries.ITEM.get(BlockIngredientBatteryConfig.getId(mod, MekanismBatteryTypes.CHEMICAL, false)),
                BuiltInRegistries.ITEM.get(BlockIngredientBatteryConfig.getId(mod, MekanismBatteryTypes.CHEMICAL, true)));
    }

}
