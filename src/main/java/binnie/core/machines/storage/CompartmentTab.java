package binnie.core.machines.storage;

import java.io.IOException;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import binnie.core.craftgui.minecraft.EnumColor;
import forestry.api.core.INBTTagable;

class CompartmentTab implements INBTTagable {

    // All the tabs go to the client in one message of at most 32 KB
    private static final int MAX_ICON_TAG = 2048;

    private String name;
    private ItemStack icon;
    private EnumColor color;
    private int id;

    public CompartmentTab(int id) {
        name = "";
        icon = new ItemStack(Items.paper);
        color = EnumColor.White;
        this.id = id;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        name = nbt.getString("name");
        icon = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("icon"));
        if (icon == null) {
            icon = new ItemStack(Items.paper);
        }
        int colorId = nbt.getByte("color");
        color = colorId >= 0 && colorId < EnumColor.VALUES.length ? EnumColor.VALUES[colorId] : EnumColor.White;
        id = nbt.getByte("id");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setString("name", name);
        NBTTagCompound n = new NBTTagCompound();
        icon.writeToNBT(n);
        nbt.setTag("icon", n);
        nbt.setByte("color", (byte) color.ordinal());
        nbt.setByte("id", (byte) id);
    }

    public String getName() {
        return name;
    }

    public ItemStack getIcon() {
        return icon;
    }

    public EnumColor getColor() {
        return color;
    }

    public int getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name == null ? "" : name;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon.copy();
        this.icon.stackSize = 1;
        if (icon.hasTagCompound() && isTooBig(icon.getTagCompound())) {
            this.icon.setTagCompound(null);
        }
    }

    private static boolean isTooBig(NBTTagCompound tag) {
        try {
            return CompressedStreamTools.compress(tag).length > MAX_ICON_TAG;
        } catch (IOException e) {
            return true;
        }
    }

    public void setColor(EnumColor color) {
        this.color = color;
    }
}
