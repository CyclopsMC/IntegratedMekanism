package org.cyclops.integratedmekanism.core;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.registries.MekanismChemicals;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.cyclops.cyclopscore.helper.FluidHelpers;

import java.util.stream.Stream;

/**
 * @author rubensworks
 */
public class ChemicalHelpers {

    public static final long BUCKET_VOLUME = FluidHelpers.BUCKET_VOLUME;

    public static DefaultedRegistry<Chemical> getStackRegistry() {
        return MekanismAPI.CHEMICAL_REGISTRY;
    }

    public static boolean areChemicalStackEqual(ChemicalStack stackA, ChemicalStack stackB,
                                                boolean checkChemical, boolean checkAmount) {
        if (stackA == null && stackB == null) return true;
        if (stackA != null && stackB != null) {
            if (checkAmount && stackA.getAmount() != stackB.getAmount()) return false;
            if (checkChemical && stackA.getChemical() != stackB.getChemical()) return false;
            return true;
        }
        return false;
    }

    /**
     * Helper function to get a copy of the given chemical stack with the given amount.
     * @param prototype A prototype chemical stack.
     * @param count A new amount.
     * @return A copy of the given chemical stack with the given count.
     */
    public static ChemicalStack prototypeWithCount(ChemicalStack prototype, long count) {
        if (prototype == null || prototype.getAmount() != count) {
            if (prototype == null || prototype.isEmpty()) {
                return count == 0 ? null : new ChemicalStack(MekanismChemicals.HYDROGEN, count);
            } else {
                prototype = prototype.copy();
                prototype.setAmount(count);
            }
        }
        return prototype;
    }

    /**
     * Retrieves a Stream of chemicals that are registered to this tag name.
     *
     * @param name The tag name
     * @return A Stream containing chemicals registered for this tag
     */
    public static Stream<ChemicalStack> getChemicalTagValues(String name) throws ResourceLocationException {
        return MekanismAPI.CHEMICAL_REGISTRY
                .getTag(TagKey.create(MekanismAPI.CHEMICAL_REGISTRY_NAME, ResourceLocation.parse(name)))
                .stream()
                .flatMap(chemicals -> chemicals.stream().map(chemical -> new ChemicalStack(chemical, BUCKET_VOLUME)));
    }

}
