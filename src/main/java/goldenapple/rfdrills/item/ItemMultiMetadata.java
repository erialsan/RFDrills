package goldenapple.rfdrills.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import goldenapple.rfdrills.RFDrills;
import goldenapple.rfdrills.reference.Reference;

public class ItemMultiMetadata extends Item {

    public static final class SubItemSpec {

        public final String name;
        public final EnumRarity rarity;
        public final boolean hasEffect;
        public final String[] tooltipKeys;

        public SubItemSpec(String name, EnumRarity rarity, boolean hasEffect, String... tooltipKeys) {
            this.name = name;
            this.rarity = rarity;
            this.hasEffect = hasEffect;
            this.tooltipKeys = tooltipKeys;
        }
    }

    private final SubItemSpec[] specs;
    private final IIcon[] icons;
    private final String defaultName;

    public ItemMultiMetadata(String defaultName, SubItemSpec... specs) {
        this.specs = specs;
        this.icons = new IIcon[specs.length];
        this.defaultName = defaultName;
        this.setCreativeTab(RFDrills.RFDrillsTab);
        this.setHasSubtypes(true);
    }

    private SubItemSpec specFor(int meta) {
        return meta >= 0 && meta < specs.length ? specs[meta] : null;
    }

    @Override
    public EnumRarity getRarity(ItemStack itemStack) {
        SubItemSpec spec = specFor(itemStack.getItemDamage());
        return spec != null ? spec.rarity : EnumRarity.common;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack itemStack, EntityPlayer player, List list, boolean advanced) {
        SubItemSpec spec = specFor(itemStack.getItemDamage());
        if (spec == null) return;
        for (String key : spec.tooltipKeys) {
            list.add(StatCollector.translateToLocal(key));
        }
    }

    @Override
    public boolean hasEffect(ItemStack itemStack, int pass) {
        SubItemSpec spec = specFor(itemStack.getItemDamage());
        return spec != null && spec.hasEffect;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs creativeTab, List list) {
        for (int i = 0; i < specs.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public int getMetadata(int meta) {
        return meta >= 0 && meta < specs.length ? meta : 0;
    }

    @Override
    public IIcon getIconFromDamage(int meta) {
        return meta >= 0 && meta < icons.length ? icons[meta] : icons[0];
    }

    @Override
    public void registerIcons(IIconRegister register) {
        for (int i = 0; i < specs.length; i++) {
            icons[i] = register.registerIcon(Reference.MOD_ID + ":" + specs[i].name);
        }
    }

    @Override
    public String getUnlocalizedName() {
        return "item." + Reference.MOD_ID + ":" + defaultName;
    }

    @Override
    public String getUnlocalizedName(ItemStack itemStack) {
        SubItemSpec spec = specFor(itemStack.getItemDamage());
        return spec != null ? "item." + Reference.MOD_ID + ":" + spec.name : getUnlocalizedName();
    }
}
