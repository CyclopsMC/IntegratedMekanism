package org.cyclops.integratedmekanism.core;

import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.MekanismClient;
import net.minecraft.IdentifierException;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.cyclops.cyclopscore.helper.IModHelpers;

import java.util.stream.Stream;

/**
 * @author rubensworks
 */
public class ChemicalHelpers {

    public static final int BUCKET_VOLUME = FluidInstance.BUCKET_VOLUME;

    // Chemicals are a datapack registry, so they can only be resolved once a server or client level exists.
    public static RegistryAccess getRegistryAccess() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.getDist().isClient()) {
            Level level = MekanismClient.tryGetClientWorld();
            if (level != null) {
                return level.registryAccess();
            }
        }
        throw new IllegalStateException("Tried to access the chemical registry while no level is loaded");
    }

    public static Registry<Chemical> getStackRegistry() {
        return getRegistryAccess().lookupOrThrow(MekanismRegistries.Keys.CHEMICAL);
    }

    public static Holder<Chemical> getChemical(ResourceKey<Chemical> key) {
        return getStackRegistry().getOrThrow(key);
    }

    public static Identifier getId(ChemicalStack chemicalStack) {
        return chemicalStack.isEmpty() ? ChemicalIds.EMPTY.identifier() : chemicalStack.typeHolder().unwrapKey().orElseThrow().identifier();
    }

    public static MutableComponent getDisplayName(ChemicalStack chemicalStack) {
        return Component.translatable(chemicalStack.getTranslationKey());
    }

    public static ChemicalStack getStack(ResourceHandler<ChemicalResource> handler, int index) {
        return handler.getResource(index).toStack(handler.getAmountAsInt(index));
    }

    public static int castAmount(long amount) {
        return IModHelpers.get().getBaseHelpers().castSafe(amount);
    }

    public static boolean areChemicalStackEqual(ChemicalStack stackA, ChemicalStack stackB,
                                                boolean checkChemical, boolean checkAmount) {
        if (stackA == null && stackB == null) return true;
        if (stackA != null && stackB != null) {
            if (checkAmount && stackA.amount() != stackB.amount()) return false;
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
        if (prototype == null || prototype.amount() != count) {
            if (prototype == null || prototype.isEmpty()) {
                return count == 0 ? null : new ChemicalStack(getChemical(ChemicalIds.HYDROGEN), castAmount(count));
            } else {
                prototype = prototype.copy();
                prototype.setAmount(castAmount(count));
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
    public static Stream<ChemicalStack> getChemicalTagValues(String name) throws IdentifierException {
        return getStackRegistry()
                .get(TagKey.create(MekanismRegistries.Keys.CHEMICAL, Identifier.parse(name)))
                .stream()
                .flatMap(chemicals -> chemicals.stream().map(chemical -> new ChemicalStack(chemical, BUCKET_VOLUME)));
    }

}
