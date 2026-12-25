package org.cyclops.integratedmekanism.modcompat.integratedstorage.client;

import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.battery.MekanismBatteryTypes;
import org.cyclops.integratedstorage.IntegratedStorage;
import org.cyclops.integratedstorage.api.battery.client.IBatteryTypeClientRegistry;

/**
 * Client handlers of the chemical battery.
 * The item models render their contents through the battery special model of Integrated Storage.
 * @author rubensworks
 */
public final class ChemicalBatteryTypeClients {

    private ChemicalBatteryTypeClients() {
    }

    public static void register(ModBaseNeoForge<?> mod) {
        IntegratedStorage._instance.getRegistryManager().getRegistry(IBatteryTypeClientRegistry.class)
                .register(MekanismBatteryTypes.CHEMICAL, new ChemicalBatteryTypeClient());
    }

}
