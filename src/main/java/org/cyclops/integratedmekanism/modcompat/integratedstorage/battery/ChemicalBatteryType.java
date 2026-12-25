package org.cyclops.integratedmekanism.modcompat.integratedstorage.battery;

import com.mojang.serialization.Codec;
import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.ChemicalResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.integratedmekanism.GeneralConfig;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedmekanism.core.CapabilityHelpers;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedstorage.api.battery.IBatteryType;
import org.cyclops.integratedstorage.core.store.IStoreCapacityPolicy;

import java.util.List;
import java.util.Locale;

/**
 * Batteries that store Mekanism chemicals, in mB.
 * @author rubensworks
 */
public class ChemicalBatteryType implements IBatteryType<ChemicalStack, Integer> {

    private static final Identifier ID = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "chemical");

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public IngredientComponent<ChemicalStack, Integer> getIngredientComponent() {
        return MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK;
    }

    @Override
    public long getBaseCapacity() {
        return GeneralConfig.chemicalBatteryCapacity;
    }

    @Override
    public IStoreCapacityPolicy<ChemicalStack> getCapacityPolicy() {
        return IStoreCapacityPolicy.ofTypeOverhead(Math.max(0, GeneralConfig.chemicalBatteryTypeOverhead));
    }

    @Override
    public Component formatQuantity(long quantity) {
        return Component.translatable("general.integratedmekanism.chemical_amount", String.format(Locale.ROOT, "%,d", quantity));
    }

    @Override
    public Codec<ChemicalStack> getPrototypeCodec() {
        return ChemicalStack.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ChemicalStack> getPrototypeStreamCodec() {
        return ChemicalStack.STREAM_CODEC;
    }

    @Override
    public boolean canStore(ChemicalStack instance) {
        return !instance.isEmpty();
    }

    @Override
    public ChemicalStack getPrototype(ItemStack itemStack) {
        ResourceHandler<ChemicalResource> handler = CapabilityHelpers.getChemicalHandler(itemStack).orElse(null);
        if (handler != null) {
            for (int tank = 0; tank < handler.size(); tank++) {
                ChemicalStack chemicalStack = ChemicalHelpers.getStack(handler, tank);
                if (!chemicalStack.isEmpty()) {
                    return chemicalStack.copyWithAmount(1);
                }
            }
        }
        return ChemicalStack.EMPTY;
    }

    @Override
    public Component getName(ChemicalStack prototype) {
        return ChemicalHelpers.getDisplayName(prototype);
    }

    /**
     * @return One of each chemical, in registry order.
     */
    @Override
    public List<ChemicalStack> getKnownPrototypes(Level level) {
        return level.registryAccess().lookupOrThrow(MekanismRegistries.Keys.CHEMICAL).listElements()
                .filter(chemical -> !chemical.is(ChemicalIds.EMPTY))
                .map(chemical -> new ChemicalStack(chemical, 1))
                .toList();
    }

}
