package dev.guogaology.mining;

import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import java.util.function.Consumer;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Compact, read-only item tooltip; the enhancement station retains quantitative previews. */
public final class EquipmentTooltips {
    private EquipmentTooltips() {}

    public static void append(ItemStack stack,int tier,int kind,Consumer<Text> out) {
        var installed=stack.getOrDefault(MiningContent.CORES,List.<ItemStack>of()).stream().filter(core->!core.isEmpty()).toList();
        // Profile reads may normalize legacy Absence components: restrict that to an owned copy.
        var view=stack.copy();
        var traits=EquipmentTooltipRules.traitKeys(kind,GearData.profile(view),GearData.silkTouch(view),GearData.socketTotems(view)>0);
        if(!traits.isEmpty()) {
            Text summary=Text.translatable(traits.getFirst());
            for(int i=1;i<traits.size();i++)summary=Text.translatable("mining.guogaology.tooltip.trait_pair",summary,Text.translatable(traits.get(i)));
            out.accept(Text.translatable("mining.guogaology.tooltip.traits",summary).formatted(Formatting.GRAY));
        }
        out.accept(Text.translatable("mining.guogaology.tooltip.slots",installed.size(),EquipmentRules.slots(tier,kind)).formatted(Formatting.GRAY));
        for(int i=0;i<installed.size();i+=2) {
            var first=entry(installed.get(i));
            out.accept(i+1<installed.size()?Text.translatable("mining.guogaology.tooltip.core_pair",first,entry(installed.get(i+1))):first);
        }
    }

    private static final String STAT = "mining.guogaology.tooltip.stat.";

    private static Text value(String text) {
        return Text.literal(text).formatted(Formatting.AQUA);
    }

    private static Text row(String label, Text number) {
        return Text.translatable(STAT + label, number).formatted(Formatting.GRAY);
    }

    private static int enchantment(ItemStack stack, RegistryKey<Enchantment> key) {
        for (var entry : stack.getEnchantments().getEnchantmentEntries()) {
            if (entry.getKey().matchesKey(key)) return entry.getIntValue();
        }
        return 0;
    }

    /** The caller passes the viewer's current realm, including for unequipped items in a chest. */
    public static void appendStats(ItemStack stack, boolean deep, Consumer<Text> out) {
        var spec = MiningContent.GEAR.get(stack.getItem());
        if (spec == null) return;
        var gear = GearData.gear(stack.copy(), spec.kind());
        int kind = gear.kind();
        if (kind < 2 || kind == EquipmentRules.BOW || kind == EquipmentRules.MANUSCRIPT) {
            boolean bow = kind == EquipmentRules.BOW, book = kind == EquipmentRules.MANUSCRIPT;
            int level = enchantment(stack, bow ? Enchantments.POWER : Enchantments.SHARPNESS);
            double outer = EquipmentTooltipRules.attack(gear, false, level);
            double inner = EquipmentTooltipRules.attack(gear, true, level);
            String prefix = book ? (deep ? "×" : "+") : "";
            var damage = value(prefix + EquipmentTooltipRules.number(deep ? inner : outer));
            if (book || Double.compare(outer,inner) != 0)
                damage = Text.translatable(STAT + (deep ? "inner" : "outer"), damage);
            out.accept(row(book ? "attack_bonus" : "attack", damage));
            if (!book) out.accept(row("attack_speed",
                    value(EquipmentTooltipRules.number(bow ? 1 : EquipmentRules.meleeAttackSpeed(kind)))));
        }
        if (kind >= 2 && kind <= 5) {
            out.accept(Text.translatable(STAT + "armor",
                    value(EquipmentTooltipRules.number(EquipmentRules.nativeArmor(gear.tier(), kind))),
                    value(EquipmentTooltipRules.number(EquipmentRules.nativeToughness(gear.tier(), kind))))
                    .formatted(Formatting.GRAY));
        }
        if (stack.isDamageable()) {
            int max = stack.getMaxDamage();
            var remaining = value((max - stack.getDamage()) + "/" + max);
            double factor = EquipmentTooltipRules.wearMultiplier(kind, gear.cores(),
                    enchantment(stack, Enchantments.UNBREAKING), stack.isIn(ItemTags.ARMOR_ENCHANTABLE));
            if (factor > 1) remaining = Text.translatable(STAT + "protected_wear", remaining, value(EquipmentTooltipRules.number(factor)));
            out.accept(row("durability", remaining));
        }
    }

    private static Text entry(ItemStack core) {
        int type=GearData.type(core);
        if(type<0)return core.getName().copy();
        int grade=EquipmentRules.displayedCoreGrade(type,GearData.level(core));
        if(grade<=0)return Text.translatable("mining.guogaology.tooltip.ordinal_crystal");
        return Text.translatable("mining.guogaology.tooltip.core_entry",Text.translatable("mining.guogaology.tooltip.core."+type),grade);
    }
}
