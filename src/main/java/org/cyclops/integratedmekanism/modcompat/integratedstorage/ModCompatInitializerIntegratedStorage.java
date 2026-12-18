package org.cyclops.integratedmekanism.modcompat.integratedstorage;

import mekanism.api.chemical.ChemicalStack;
import mekanism.common.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.cyclopscore.init.ModBase;
import org.cyclops.cyclopscore.modcompat.ICompatInitializer;
import org.cyclops.integratedmekanism.IntegratedMekanism;
import org.cyclops.integratedmekanism.gametest.GameTestsChemicalBattery;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.battery.BlockChemicalBatteryConfig;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.battery.ChemicalBatteryType;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.battery.MekanismBatteryTypes;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.capability.ChemicalHandlerBattery;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.client.ChemicalBatteryTypeClients;
import org.cyclops.integratedstorage.block.BlockIngredientBattery;
import org.cyclops.integratedstorage.blockentity.BlockEntityIngredientBatteryConfig;
import org.cyclops.integratedstorage.capability.ingredient.IngredientComponentStorageBattery;
import org.cyclops.integratedstorage.command.CommandTestBattery;

/**
 * @author rubensworks
 */
public class ModCompatInitializerIntegratedStorage implements ICompatInitializer {
    @Override
    public void initialize() {

    }

    @Override
    public void initialize(IModBase mod) {
        ModBase<?> modBase = (ModBase<?>) mod;

        // These configs only register during RegisterEvent, so adding them after config loading is fine
        BlockChemicalBatteryConfig batteryConfig = new BlockChemicalBatteryConfig(modBase, false);
        modBase.getConfigHandler().addConfigurable(batteryConfig);
        modBase.getConfigHandler().addConfigurable(new BlockChemicalBatteryConfig(modBase, true));
        modBase.getConfigHandler().addConfigurable(new BlockEntityIngredientBatteryConfig(modBase, MekanismBatteryTypes.CHEMICAL));

        // Client handlers must be registered before the block entity type, which registers the renderer
        if (mod.getModHelpers().getMinecraftHelpers().isClientSide()) {
            ChemicalBatteryTypeClients.register(modBase);
        }

        CommandTestBattery.registerKind(new CommandTestBattery.Kind<>("chemical", () -> MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK,
                () -> (BlockIngredientBattery) batteryConfig.getInstance(), level -> ChemicalBatteryType.getAllPrototypes()));

        modBase.getModEventBus().addListener(this::registerCapabilities);
        modBase.getModEventBus().addListener((RegisterGameTestsEvent event) -> event.register(GameTestsChemicalBattery.class));
    }

    @SuppressWarnings("unchecked")
    protected void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), BlockEntityIngredientBatteryConfig.getHolder(IntegratedMekanism._instance, MekanismBatteryTypes.CHEMICAL).get(),
                (blockEntity, side) -> {
                    IngredientComponentStorageBattery<?, ?> storage = blockEntity.getIngredientStorage();
                    return storage != null ? new ChemicalHandlerBattery((IngredientComponentStorageBattery<ChemicalStack, Integer>) storage) : null;
                });
    }
}
