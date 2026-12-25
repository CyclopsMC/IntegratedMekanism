package org.cyclops.integratedmekanism.logicprogrammer;

import org.cyclops.integrateddynamics.api.client.gui.subgui.ISubGuiBox;
import org.cyclops.integrateddynamics.api.logicprogrammer.ILogicProgrammerElementClient;
import org.cyclops.integrateddynamics.client.gui.container.ContainerScreenLogicProgrammerBase;
import org.cyclops.integrateddynamics.core.logicprogrammer.client.ValueTypeStringLPElementRenderPattern;
import org.cyclops.integrateddynamics.inventory.container.ContainerLogicProgrammerBase;

/**
 * Client-side logic of {@link ValueTypeRecipeChemicalLPElement}.
 * @author rubensworks
 */
public class ValueTypeRecipeChemicalLPElementClient implements ILogicProgrammerElementClient<ISubGuiBox, ContainerScreenLogicProgrammerBase, ContainerLogicProgrammerBase> {

    private final ValueTypeRecipeChemicalLPElement element;
    public ValueTypeRecipeChemicalLPElementMasterSubGui lastGui;

    public ValueTypeRecipeChemicalLPElementClient(ValueTypeRecipeChemicalLPElement element) {
        this.element = element;
    }

    public void refreshPropertiesGui(int slot) {
        if (this.lastGui != null && this.lastGui.isPropertySubGuiActive(slot)) {
            this.lastGui.propertiesSubGuis.get(slot).loadStateToGui();
        }
    }

    public void refreshAmountBoxes() {
        if (this.lastGui != null && !this.lastGui.subGuiRecipe.getInputFluidAmounts().isEmpty()) {
            for (int i = 0; i < ValueTypeRecipeChemicalLPElement.SLOTS_PER_TYPE; i++) {
                this.lastGui.subGuiRecipe.getInputFluidAmounts().get(i).setValue(element.getInputFluids().get(i).getRight());
                this.lastGui.subGuiRecipe.getInputChemicalAmounts().get(i).setValue(element.getInputChemicals().get(i).getRight());
                this.lastGui.subGuiRecipe.getOutputFluidAmounts().get(i).setValue(element.getOutputFluids().get(i).getRight());
                this.lastGui.subGuiRecipe.getOutputChemicalAmounts().get(i).setValue(element.getOutputChemicals().get(i).getRight());
            }
        }
    }

    public void setPropertySubGui(int slotId) {
        lastGui.setPropertySubGui(slotId);
    }

    @Override
    public boolean isFocused(ISubGuiBox subGui) {
        if (subGui instanceof ValueTypeStringLPElementRenderPattern) {
            return ((ValueTypeStringLPElementRenderPattern) subGui).getTextField().isFocused();
        }
        return false;
    }

    @Override
    public void setFocused(ISubGuiBox subGui, boolean focused) {
        if (subGui instanceof ValueTypeStringLPElementRenderPattern) {
            ((ValueTypeStringLPElementRenderPattern) subGui).getTextField().setFocused(focused);
        }
    }

    @Override
    public void setValueInGui(ISubGuiBox subGui) {
        ValueTypeRecipeChemicalLPElementRecipeSubGui gui = ((ValueTypeRecipeChemicalLPElementMasterSubGui) subGui).getSubGuiRecipe();
        element.setValueInContainer(gui.getContainer());
        if (gui.getInputFluidAmounts() != null) {
            for (int i = 0; i < ValueTypeRecipeChemicalLPElement.SLOTS_PER_TYPE; i++) {
                gui.getInputFluidAmounts().get(i).setValue(element.getInputFluids().get(i).getRight());
                gui.getInputChemicalAmounts().get(i).setValue(element.getInputChemicals().get(i).getRight());
                gui.getOutputFluidAmounts().get(i).setValue(element.getOutputFluids().get(i).getRight());
                gui.getOutputChemicalAmounts().get(i).setValue(element.getOutputChemicals().get(i).getRight());
            }
        }
    }

    @Override
    public ISubGuiBox createSubGui(int baseX, int baseY, int maxWidth, int maxHeight,
                                   ContainerScreenLogicProgrammerBase gui, ContainerLogicProgrammerBase container) {
        return lastGui = new ValueTypeRecipeChemicalLPElementMasterSubGui(element, baseX, baseY, maxWidth, maxHeight, gui, container);
    }
}
