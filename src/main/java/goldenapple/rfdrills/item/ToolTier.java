package goldenapple.rfdrills.item;

import java.util.Locale;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.EnumHelper;

public enum ToolTier {

    DRILL1("drill_tier1", "config.drill_tier1", 20000, 80, 80, EnumRarity.common, true, false, 2, 6.0F, 2.0F, 0, true,
        true),
    DRILL2("drill_tier2", "config.drill_tier2", 100000, 200, 400, EnumRarity.common, false, false, 3, 8.0F, 3.0F, 0,
        true, true),
    DRILL3("drill_tier3", "config.drill_tier3", 1000000, 800, 1500, EnumRarity.uncommon, false, true, 3, 10.0F, 4.0F,
        10, true, true),
    DRILL4("drill_tier4", "config.drill_tier4", 5000000, 1500, 5000, EnumRarity.rare, false, true, 4, 12.0F, 5.0F, 15,
        true, true),

    CHAINSAW1("chainsaw_tier1", "config.chainsaw_tier1", 20000, 80, 80, EnumRarity.common, true, false, 2, 6.0F, 3.0F,
        0, true, true),
    CHAINSAW2("chainsaw_tier2", "config.chainsaw_tier2", 100000, 200, 400, EnumRarity.common, false, false, 3, 7.0F,
        4.0F, 0, true, true),
    CHAINSAW3("chainsaw_tier3", "config.chainsaw_tier3", 1000000, 800, 1500, EnumRarity.uncommon, false, true, 3, 10.0F,
        5.0F, 10, true, true),
    CHAINSAW4("chainsaw_tier4", "config.chainsaw_tier4", 5000000, 1500, 5000, EnumRarity.rare, false, true, 4, 12.0F,
        6.0F, 15, true, true),

    FLUX_CRUSHER("fluxcrusher", "config.flux_crusher", 25000000, 5000, 10000, EnumRarity.epic, false, true, 5, 15.0F,
        8.0F, 20, true, true),
    SOUL_CRUSHER("soulcrusher", "config.soul_crusher", 200000, 400, 400, EnumRarity.epic, false, true, 5, 12.0F, 8.0F,
        20, false, false),
    HOE("hoe", "config.hoe", 20000, 80, 80, EnumRarity.common, true, false, 2, 6.0F, 2.0F, 0, true, false);

    public final String configCategory;
    public final String configLangKey;
    public final EnumRarity rarity;

    private final int defaultMaxEnergy;
    private final int defaultEnergyPerBlock;
    private final int defaultRechargeRate;
    private final boolean defaultCanBreak;
    private final boolean defaultHasModes;
    private final int defaultMiningLevel;
    private final float defaultEfficiency;
    private final float defaultDamage;
    private final int defaultEnchantability;
    private final boolean configurableEnergy;
    private final boolean configurableModes;

    public Item.ToolMaterial material;
    public int maxEnergy;
    public int rechargeRate;
    public int energyPerBlock;
    public boolean canBreak;
    public boolean hasModes;

    ToolTier(String configCategory, String configLangKey, int maxEnergy, int energyPerBlock, int rechargeRate,
        EnumRarity rarity, boolean canBreak, boolean hasModes, int miningLevel, float efficiency, float damage,
        int enchantability, boolean configurableEnergy, boolean configurableModes) {
        this.configCategory = configCategory;
        this.configLangKey = configLangKey;
        this.rarity = rarity;
        this.defaultMaxEnergy = maxEnergy;
        this.defaultEnergyPerBlock = energyPerBlock;
        this.defaultRechargeRate = rechargeRate;
        this.defaultCanBreak = canBreak;
        this.defaultHasModes = hasModes;
        this.defaultMiningLevel = miningLevel;
        this.defaultEfficiency = efficiency;
        this.defaultDamage = damage;
        this.defaultEnchantability = enchantability;
        this.configurableEnergy = configurableEnergy;
        this.configurableModes = configurableModes;
        this.maxEnergy = maxEnergy;
        this.energyPerBlock = energyPerBlock;
        this.rechargeRate = rechargeRate;
        this.canBreak = canBreak;
        this.hasModes = hasModes;
    }

    public void loadFromConfig(Configuration config) {
        if (configurableEnergy) {
            maxEnergy = config.get(configCategory, "Maximum Energy", defaultMaxEnergy)
                .setLanguageKey("config.maxEnergy")
                .setRequiresMcRestart(true)
                .getInt();
            energyPerBlock = config.get(configCategory, "Energy Per Block", defaultEnergyPerBlock)
                .setLanguageKey("config.energyPerBlock")
                .setRequiresMcRestart(true)
                .getInt();
            rechargeRate = config.get(configCategory, "Recharge Rate", defaultRechargeRate)
                .setLanguageKey("config.rechargeRate")
                .setRequiresMcRestart(true)
                .getInt();
        } else {
            maxEnergy = defaultMaxEnergy;
            energyPerBlock = defaultEnergyPerBlock;
            rechargeRate = defaultRechargeRate;
        }

        canBreak = config.get(configCategory, "Can Break", defaultCanBreak)
            .setLanguageKey("config.canBreak")
            .setRequiresMcRestart(true)
            .getBoolean();

        if (configurableModes) {
            hasModes = config.get(configCategory, "Has Modes", defaultHasModes)
                .setLanguageKey("config.hasModes")
                .setRequiresMcRestart(true)
                .getBoolean();
        } else {
            hasModes = defaultHasModes;
        }

        int miningLevel = config.get(configCategory, "Mining Level", defaultMiningLevel)
            .setLanguageKey("config.miningLevel")
            .setRequiresMcRestart(true)
            .getInt();
        float efficiency = (float) config.get(configCategory, "Efficiency", defaultEfficiency)
            .setLanguageKey("config.efficiency")
            .setRequiresMcRestart(true)
            .getDouble();
        float damage = (float) config.get(configCategory, "Damage", defaultDamage)
            .setLanguageKey("config.damage")
            .setRequiresMcRestart(true)
            .getDouble();
        int enchant = config.get(configCategory, "Enchantability", defaultEnchantability)
            .setLanguageKey("config.enchant")
            .setRequiresMcRestart(true)
            .getInt();

        if (material == null) {
            material = EnumHelper.addToolMaterial(
                "rfdrills:" + configCategory.toUpperCase(Locale.ROOT),
                miningLevel,
                9000,
                efficiency,
                damage,
                enchant);
        }
    }
}
