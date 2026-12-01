package xzeroair.trinkets.util.compat.ddd;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.items.base.AccessoryBase;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;
import yeelp.distinctdamagedescriptions.api.DDDDamageType;
import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;
import yeelp.distinctdamagedescriptions.event.classification.GatherDefensesEvent;
import yeelp.distinctdamagedescriptions.registries.DDDRegistries;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Loaded only by DDDCompat after Forge confirms DDD is installed. */
public class DDDCombatHandler extends EventBaseHandler {

    public static final DDDCombatHandler INSTANCE = new DDDCombatHandler();

    @SubscribeEvent
    public void determineDamage(DetermineDamageEvent event) {
        EntityLivingBase target = event.getDefender();
        if (!EntityHelper.isServerWorld(target) || !DDDCompat.isModEnabled(target)) {
            return;
        }
        Map<String, Float> damage = new LinkedHashMap<>();
        for (DDDDamageType type : DDDRegistries.damageTypes) {
            float amount = event.getDamage(type);
            if (amount != 0F) {
                damage.put(type.getTypeName(), amount);
            }
        }
        float total = 0F;
        for (float amount : damage.values()) {
            total += amount;
        }
        float baseDamage = total;
        if (event.getTrueAttacker() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) event.getTrueAttacker();
            Capabilities.getEntityProperties(attacker, properties -> properties.getRaceHandler()
                    .onDDDAttack(target, event.getSource(), baseDamage, damage));
            this.forEachAccessory(attacker, stack -> ((AccessoryBase) stack.getItem()).onDDDAttack(stack, attacker, target, event.getSource(), baseDamage, damage));
        }
        if (!this.validValues(damage, true)) {
            return;
        }
        DebugHelper.info(() -> "[DDD/Attack] source=" + event.getSource()
                .getDamageType() + " original=" + baseDamage + " damage=" + damage);
        for (DDDDamageType type : DDDRegistries.damageTypes) {
            float amount = damage.getOrDefault(type.getTypeName(), 0F);
            if (amount != event.getDamage(type)) {
                event.setDamage(type, amount);
            }
        }
    }

    @SubscribeEvent
    public void gatherDefenses(GatherDefensesEvent event) {
        EntityLivingBase entity = event.getDefender();
        if (!EntityHelper.isServerWorld(entity) || !DDDCompat.isModEnabled(entity) || event.getSource()
                .isDamageAbsolute() || event.getSource().canHarmInCreative()) {
            return;
        }
        Map<String, Float> resistances = new LinkedHashMap<>();
        Set<String> immunities = new LinkedHashSet<>();
        for (DDDDamageType type : DDDRegistries.damageTypes) {
            float resistance = event.getResistance(type);
            if (resistance != 0F) {
                resistances.put(type.getTypeName(), resistance);
            }
            if (event.hasImmunity(type)) {
                immunities.add(type.getTypeName());
            }
        }
        if (!Trinkets.MOD_COMPAT.FireResistanceTiers && entity.isPotionActive(MobEffects.FIRE_RESISTANCE)) {
            resistances.merge("ddd_fire", 1F, Float::sum);
        }
        Capabilities.getEntityProperties(entity, properties -> properties.getRaceHandler()
                .onDDDDefense(event.getSource(), resistances, immunities));
        this.forEachAccessory(entity, stack -> ((AccessoryBase) stack.getItem()).onDDDDefense(stack, entity, event.getSource(), resistances, immunities));
        if (!this.validValues(resistances, false)) {
            return;
        }
        for (String type : immunities) {
            if (type == null || DDDRegistries.damageTypes.get(type) == null) {
                return;
            }
        }
        DebugHelper.info(() -> "[DDD/Defense] source=" + event.getSource()
                .getDamageType() + " resistances=" + resistances + " immunities=" + immunities);
        for (DDDDamageType type : DDDRegistries.damageTypes) {
            float resistance = resistances.getOrDefault(type.getTypeName(), 0F);
            if (resistance != event.getResistance(type)) {
                event.setResistance(type, resistance);
            }
            boolean immune = immunities.contains(type.getTypeName());
            if (immune && !event.hasImmunity(type)) {
                event.addImmunity(type);
            } else if (!immune && event.hasImmunity(type)) {
                event.removeImmunity(type);
            }
        }
    }

    /** Invalid contributions leave the original DDD event unchanged. */
    protected boolean validValues(Map<String, Float> values, boolean damage) {
        for (Map.Entry<String, Float> entry : values.entrySet()) {
            Float value = entry.getValue();
            if (entry.getKey() == null || DDDRegistries.damageTypes.get(entry.getKey()) == null || value == null || !Float.isFinite(value) || (damage && value < 0F)) {
                return false;
            }
        }
        return true;
    }

    /** Same container gates and slot order as the native damage contributor collection. */
    protected void forEachAccessory(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        TrinketHelper.forEachAccessory(entity, (stack, item) -> {
            if (item instanceof AccessoryBase) {
                consumer.accept(stack);
            }
        });
    }
}
