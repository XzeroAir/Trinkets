package xzeroair.trinkets.util.compat.lycanitesmobs;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

public class LycanitesSplitAttack {

    private static final ThreadLocal<LycanitesSplitAttack> CURRENT = new ThreadLocal<>();

    private final Entity target;
    private final Entity attacker;
    private final Entity projectile;
    private final float damage;
    private final Map<Object, Boolean> decisions = new IdentityHashMap<>();

    private LycanitesSplitAttack(Entity target, Entity attacker, Entity projectile, float damage) {
        this.target = target;
        this.attacker = attacker;
        this.projectile = projectile;
        this.damage = damage;
    }

    public static boolean run(Entity target, Entity attacker, Entity projectile, float damage, BooleanSupplier attack) {
        if (!EntityHelper.isServerWorld(target)) {
            return EntityHelper.isClientWorld(target) && attack.getAsBoolean();
        }
        LycanitesSplitAttack previous = CURRENT.get();
        CURRENT.set(new LycanitesSplitAttack(target, attacker, projectile, damage));
        try {
            return attack.getAsBoolean();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static boolean react(Object ability, EntityLivingBase target, DamageSource source, float damage, Function<Float, Boolean> reaction) {
        LycanitesSplitAttack attack = CURRENT.get();
        if (attack == null || attack.target != target || attack.attacker != source.getTrueSource() || attack.projectile != source.getImmediateSource()) {
            return reaction.apply(damage);
        }
        Boolean decision = attack.decisions.get(ability);
        if (decision == null) {
            decision = reaction.apply(attack.damage);
            attack.decisions.put(ability, decision);
        }
        return decision;
    }
}
