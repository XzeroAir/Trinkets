package xzeroair.trinkets.traits.abilities.interfaces;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;

import java.util.List;

public interface IAttackAbility extends IAbilityInterface {

    default void targetedByEnemy(EntityLivingBase enemy) {

    }

    /** Defender Attack hook. Return true to cancel the attack. */
    default boolean attacked(EntityLivingBase attacked, DamageSource source, float dmg, boolean cancel) {
        return cancel;
    }

    /** Defender Hurt hook, before armor. Return the adjusted damage, or zero to cancel. */
    default float hurt(EntityLivingBase attacked, DamageSource source, float dmg) {
        return dmg;
    }

    /** Defender Damage hook, after armor. Return the adjusted damage, or zero to cancel. */
    default float damaged(EntityLivingBase attacked, DamageSource source, float dmg) {
        return dmg;
    }

    default boolean died(EntityLivingBase attacked, DamageSource source, boolean cancel) {
        return cancel;
    }

    default boolean died(EntityLivingBase attacked, LivingDeathEvent event, boolean cancel) {
        return this.died(attacked, event.getSource(), cancel);
    }

    /** Attacker Attack hook. Return true to cancel the attack. */
    default boolean attackEntity(EntityLivingBase target, DamageSource source, float dmg, boolean cancel) {
        return cancel;
    }

    /** Attacker Hurt hook, before armor. Return dmg unchanged to leave the hit alone, or zero to cancel. */
    default float hurtEntity(EntityLivingBase target, DamageSource source, float dmg) {
        return dmg;
    }

    /** Attacker Damage hook, after armor. Return dmg unchanged to leave the hit alone, or zero to cancel. */
    default float damageEntity(EntityLivingBase target, DamageSource source, float dmg) {
        return dmg;
    }

    default void killedEntity(EntityLivingBase target, DamageSource source) {
    }

    default int killedEntityExpDrop(EntityLivingBase target, int originalExp, int droppedExp) {
        return droppedExp;
    }

    default void killedEntityItemDrops(EntityLivingBase target, DamageSource source, int lootingLevel, List<EntityItem> drops) {

    }

    default boolean isIndirectDamage(DamageSource source) {
        return DamageTypeConfigParser.parseDamageTypeMatchesType(source, "isIndirect");
    }

}
