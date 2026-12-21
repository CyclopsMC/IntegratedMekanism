package org.cyclops.integratedmekanism.modcompat.integratedstorage;

import org.cyclops.cyclopscore.modcompat.ICompatInitializer;
import org.cyclops.cyclopscore.modcompat.IModCompat;
import org.cyclops.integratedmekanism.Reference;

/**
 * @author rubensworks
 */
public class ModCompatIntegratedStorage implements IModCompat {
    @Override
    public String getId() {
        return Reference.MOD_INTEGRATEDSTORAGE;
    }

    @Override
    public boolean isEnabledDefault() {
        return true;
    }

    @Override
    public String getComment() {
        return "Batteries for Mekanism chemicals";
    }

    @Override
    public ICompatInitializer createInitializer() {
        return new ModCompatInitializerIntegratedStorage();
    }
}
