package binnie.core.machines.storage;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import binnie.core.craftgui.minecraft.EnumColor;
import binnie.core.machines.IMachine;
import binnie.core.machines.inventory.ComponentInventorySlots;
import binnie.core.machines.network.INetwork;
import cpw.mods.fml.relauncher.Side;

class ComponentCompartmentInventory extends ComponentInventorySlots implements INetwork.GuiNBT {

    private final int numberOfTabs;
    private final int slotsPerPage;
    private final Map<Integer, CompartmentTab> tabs;
    private NBTTagCompound cachedGuiNBT;

    public ComponentCompartmentInventory(IMachine machine, int sections) {
        this(machine, sections, 4);
    }

    public ComponentCompartmentInventory(IMachine machine, int tabs, int pageSize) {
        super(machine);
        this.tabs = new HashMap<>();
        numberOfTabs = tabs;
        slotsPerPage = pageSize;
        for (int i = 0; i < numberOfTabs * slotsPerPage; ++i) {
            addSlot(i, "compartment");
        }
    }

    public int getPageSize() {
        return slotsPerPage;
    }

    public int getTabNumber() {
        return numberOfTabs;
    }

    public int[] getSlotsForTab(int currentTab) {
        int[] slots = new int[slotsPerPage];
        for (int i = 0; i < slotsPerPage; ++i) {
            slots[i] = i + currentTab * slotsPerPage;
        }
        return slots;
    }

    public CompartmentTab getTab(int i) {
        if (!tabs.containsKey(i)) {
            tabs.put(i, new CompartmentTab(i));
            cachedGuiNBT = null;
        }
        return tabs.get(i);
    }

    @Override
    public void sendGuiNBT(Map<String, NBTTagCompound> nbts) {
        if (cachedGuiNBT == null) {
            NBTTagList list = new NBTTagList();
            for (int i = 0; i < numberOfTabs; ++i) {
                NBTTagCompound tabNBT = new NBTTagCompound();
                getTab(i).writeToNBT(tabNBT);
                list.appendTag(tabNBT);
            }
            cachedGuiNBT = new NBTTagCompound();
            cachedGuiNBT.setTag("tabs", list);
        }
        nbts.put("comp-tabs", cachedGuiNBT);
    }

    @Override
    public void receiveGuiNBT(Side side, EntityPlayer player, String name, NBTTagCompound nbt) {
        if (side == Side.CLIENT && name.equals("comp-tabs")) {
            NBTTagList tags = nbt.getTagList("tabs", 10);
            for (int i = 0; i < tags.tagCount(); ++i) {
                NBTTagCompound tag = tags.getCompoundTagAt(i);
                CompartmentTab tab = new CompartmentTab(0);
                tab.readFromNBT(tag);
                tabs.put(tab.getId(), tab);
            }
            cachedGuiNBT = null;
        }
        if (side == Side.SERVER) {
            changeTab(player, name, nbt);
        }
    }

    private void changeTab(EntityPlayer player, String name, NBTTagCompound nbt) {
        int id = nbt.getByte("id");
        if (id < 0 || id >= numberOfTabs) {
            return;
        }
        CompartmentTab tab = getTab(id);
        switch (name) {
            case "comp-tab-name" -> {
                String tabName = nbt.getString("name");
                // Same limit as the text box
                tab.setName(tabName.substring(0, Math.min(tabName.length(), 32)));
            }
            case "comp-tab-icon" -> {
                ItemStack held = player.inventory.getItemStack();
                if (held == null) {
                    return;
                }
                tab.setIcon(held);
            }
            case "comp-tab-color" -> {
                int color = nbt.getByte("color");
                if (color < 0 || color >= EnumColor.VALUES.length) {
                    return;
                }
                tab.setColor(EnumColor.VALUES[color]);
            }
            default -> {
                return;
            }
        }
        cachedGuiNBT = null;
        getMachine().getTileEntity().markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        NBTTagList tags = nbt.getTagList("tabs", 10);
        for (int i = 0; i < tags.tagCount(); ++i) {
            NBTTagCompound tag = tags.getCompoundTagAt(i);
            CompartmentTab tab = new CompartmentTab(0);
            tab.readFromNBT(tag);
            tabs.put(tab.getId(), tab);
        }
        cachedGuiNBT = null;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < numberOfTabs; ++i) {
            NBTTagCompound nbt2 = new NBTTagCompound();
            getTab(i).writeToNBT(nbt2);
            list.appendTag(nbt2);
        }
        nbt.setTag("tabs", list);
    }
}
