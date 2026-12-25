package org.cyclops.integratedmekanism;

import org.cyclops.cyclopscore.config.ConfigurablePropertyCommon;
import org.cyclops.cyclopscore.config.ModConfigLocation;
import org.cyclops.cyclopscore.config.extendedconfig.DummyConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;

/**
 * A config with general options for this mod.
 * @author rubensworks
 *
 */
public class GeneralConfig extends DummyConfigCommon<IModBase> {

    @ConfigurablePropertyCommon(category = "general", comment = "If radioactive chemicals can be transferred across the network.", configLocation = ModConfigLocation.SYNCED, isCommandable = true)
    public static boolean transferRadioactiveChemicals = true;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the chemical reader.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int chemicalReaderBaseConsumption = 1;
    @ConfigurablePropertyCommon(category = "core", comment = "The maximum network chemical transfer rate.", isCommandable = true, minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static long chemicalRateLimit = Long.MAX_VALUE;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the chemical interface.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int interfaceChemicalBaseConsumption = 0;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the QIO interface.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int interfaceQIOBaseConsumption = 32;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the chemical exporter.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int exporterChemicalBaseConsumption = 1;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the chemical importer.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int importerChemicalBaseConsumption = 1;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the world chemical exporter when it has a variable.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int exporterWorldChemicalBaseConsumptionEnabled = 32;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the world chemical exporter when it does not have a variable.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int exporterWorldChemicalBaseConsumptionDisabled = 1;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the world chemical importer when it has a variable.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int importerWorldChemicalBaseConsumptionEnabled = 32;
    @ConfigurablePropertyCommon(category = "general", comment = "The base energy usage for the world chemical importer when it does not have a variable.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static int importerWorldChemicalBaseConsumptionDisabled = 1;
    @ConfigurablePropertyCommon(category = "general", comment = "The capacity (in mB) of a new chemical battery, if Integrated Storage is installed.", minimalValue = 0, configLocation = ModConfigLocation.SYNCED)
    public static long chemicalBatteryCapacity = 256000;
    @ConfigurablePropertyCommon(category = "general", comment = "The capacity (in mB) that each distinct chemical type takes up in chemical batteries, on top of chemical amount.", minimalValue = 0, requiresWorldRestart = true, configLocation = ModConfigLocation.SYNCED)
    public static long chemicalBatteryTypeOverhead = 0;
    @ConfigurablePropertyCommon(category = "machine", comment = "The number that should be selected when clicking on a chemical in the storage terminal.", isCommandable = true)
    public static int guiStorageChemicalInitialQuantity = 100000;
    @ConfigurablePropertyCommon(category = "machine", comment = "The number that should be removed when right-clicking when a chemical is selected in the storage terminal.", isCommandable = true)
    public static int guiStorageChemicalIncrementalQuantity = 1000;

    public GeneralConfig() {
        super(IntegratedMekanism._instance, "general");
    }

}
