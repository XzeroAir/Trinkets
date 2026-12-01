package xzeroair.trinkets.events;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.entity.EntitySummonWrapper;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.*;
import xzeroair.trinkets.util.damage.DamageEquipment;
import xzeroair.trinkets.util.helpers.*;
import xzeroair.trinkets.util.rules.RuleActionEvents;

import java.util.Map;
import java.util.Map.Entry;

public class CombatHandler extends EventBaseHandler {

    public static final CombatHandler instance = new CombatHandler();
    protected RuleActionEvents sourceActions = new RuleActionEvents();

    @SubscribeEvent
    public void onArrowSpawn(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityArrow) || this.isEventCanceled(event)) {
            return;
        }
        EntityArrow arrow = (EntityArrow) event.getEntity();
        if (arrow.shootingEntity instanceof EntityLivingBase) {
            Capabilities.getEntityProperties(arrow.shootingEntity, prop -> {
                for (Entry<String, AbilityHolder> entry : prop.getAbilityHandler().getActiveAbilities().entrySet()) {
                    try {
                        IAbilityInterface ability = entry.getValue().getAbility();
                        if (ability instanceof IBowAbility) {
                            ((IBowAbility) ability).arrowSpawned(arrow);
                        }
                    } catch (Exception e) {
                        Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", entry.getKey());
                        e.printStackTrace();
                    }
                }
            });
        }
    }

    @SubscribeEvent
    public void onArrowImpact(ProjectileImpactEvent.Arrow event) {
        if (event.getArrow().shootingEntity instanceof EntityLivingBase) {
            Capabilities.getEntityProperties(event.getArrow().shootingEntity, prop -> {
                Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                    String key = entry.getKey();
                    AbilityHolder value = entry.getValue();
                    if (this.isEventCanceled(event)) {
                        break;
                    }
                    try {
                        IAbilityInterface ability = value.getAbility();
                        if ((ability instanceof IBowAbility)) {
                            ((IBowAbility) ability).arrowImpact(event);
                        }
                    } catch (Exception e) {
                        Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                        e.printStackTrace();
                    }
                }
            });
        }
    }

    @SubscribeEvent
    public void onAttackTarget(LivingSetAttackTargetEvent event) {
        EntityLivingBase enemy = event.getEntityLiving();
        Capabilities.getEntityProperties(event.getTarget(), prop -> {
            prop.getRaceHandler().targetedByEnemy(enemy);
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                if (enemy instanceof EntityLiving) {
                    if (((EntityLiving) enemy).getAttackTarget() == null) {
                        break;
                    }
                }
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IAttackAbility)) {
                        ((IAttackAbility) ability).targetedByEnemy(enemy);
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
        });
        final EntityLivingBase target = event.getTarget();
        TrinketHelper.forEachAccessory(target, (stack, item) -> item.eventSetAttackTarget(stack, target, event.getEntityLiving()));
    }

    // Attack event, before damage is calculated.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingAttack(LivingAttackEvent event) {
        if (!EntityHelper.isServerWorld(event.getEntityLiving())) {
            return;
        }
        final DamageSource source = event.getSource();
        final EntityLivingBase attacked = event.getEntityLiving();

        DebugHelper.info(() -> "[Damage/AttackEvent] side=" + (EntityHelper.isClientWorld(attacked) ? "client" : EntityHelper.isServerWorld(attacked) ? "server" : "missing") + " target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " source=" + source.getDamageType() + " sourceInstance=" + System.identityHashCode(source) + " incoming=" + event.getAmount() + " bypassCreative=" + source.canHarmInCreative());
        if (source.canHarmInCreative() || source.isDamageAbsolute()) {
            Capabilities.getEntityProperties(attacked, prop -> {
                if (DamageModifierEventHandler.applyAttackRules(prop, event)) {
                    this.cancelEvent(event);
                } else if (!source.canHarmInCreative() && !this.isEventCanceled(event)
                        && DamageModifierEventHandler.applyAttackAbilities(prop, attacked, source, event.getAmount())) {
                    // Absolute damage bypasses mitigation, not attack prevention.
                    this.cancelEvent(event);
                }
            });
            if (Capabilities.getEntityProperties(attacked) == null && DamageEquipment.resolve(attacked, 0, source, event.getAmount())
                    .cancelsAttack()) {
                this.cancelEvent(event);
            }
            return;
        }
        final float damage = event.getAmount();
        if (source.getTrueSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) source.getTrueSource();
            Capabilities.getEntityProperties(attacker, prop -> {
                boolean isCanceled = !prop.getRaceHandler().attackedEntity(attacked, source, damage);
                if (!isCanceled) {
                    Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                    for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                        String key = entry.getKey();
                        AbilityHolder value = entry.getValue();
                        try {
                            IAbilityInterface ability = value.getAbility();
                            if ((ability instanceof IAttackAbility)) {
                                isCanceled = ((IAttackAbility) ability).attackEntity(attacked, source, damage, isCanceled);
                                if (isCanceled) {
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                            e.printStackTrace();
                        }
                    }
                }
                if (isCanceled) {
                    this.cancelEvent(event);
                }
            });
        }

        if (!this.isEventCanceled(event)) {
            if (Capabilities.getEntityProperties(attacked) == null && DamageEquipment.resolve(attacked, 0, source, damage)
                    .cancelsAttack()) {
                this.cancelEvent(event);
            }
            Capabilities.getEntityProperties(attacked, prop -> {
                boolean isCanceled = DamageModifierEventHandler.applyAttackRules(prop, event);
                if (!isCanceled) {
                    isCanceled = DamageModifierEventHandler.applyAttackAbilities(prop, attacked, source, damage);
                }
                if (isCanceled) {
                    this.cancelEvent(event);
                }
            });
        }
        DebugHelper.info(() -> "[Damage/AttackEventResult] target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " sourceInstance=" + System.identityHashCode(source) + " side=" + (EntityHelper.isClientWorld(attacked) ? "client" : EntityHelper.isServerWorld(attacked) ? "server" : "missing") + " canceled=" + this.isEventCanceled(event));
    }

    // Hurt event, before armor reduces the damage.
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        this.applyHurt(event);
        if (this.isEventCanceled(event)) {
            return;
        }
        final EntityLivingBase attacked = event.getEntityLiving();
        TrinketHelper.forEachAccessory(attacked, (stack, item) -> {
            event.setAmount(DamageModifierEventHandler.applyAccessoryDamage(stack, item, attacked, event.getSource(), event.getAmount(), 1));
            item.eventLivingHurtAttacked(stack, attacked, event);
        });
        if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
            final EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
            TrinketHelper.forEachAccessory(attacker, (stack, item) -> item.eventLivingHurtAttacker(stack, attacker, event));
        }

    }

    protected void applyHurt(LivingHurtEvent event) {
        if (!EntityHelper.isServerWorld(event.getEntityLiving())) {
            return;
        }
        final DamageSource source = event.getSource();
        float damage = event.getAmount();
        if (damage == 0) {
            return;
        }
        if (source.canHarmInCreative() || source.isDamageAbsolute()) {
            float result = Capabilities.getEntityProperties(event.getEntityLiving(), damage, (prop, value) -> DamageModifierEventHandler.applyHurtRules(prop, source, value));
            if (Capabilities.getEntityProperties(event.getEntityLiving()) == null) {
                result = DamageEquipment.resolve(event.getEntityLiving(), 1, source, damage).damageAmount(damage);
            }
            event.setAmount(result);
            if (result <= 0F) {
                this.cancelEvent(event);
            }
            return;
        }
        final EntityLivingBase attacked = event.getEntityLiving();

        DebugHelper.info(() -> "[Damage/HurtEvent] side=" + (EntityHelper.isClientWorld(attacked) ? "client" : EntityHelper.isServerWorld(attacked) ? "server" : "missing") + " target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " source=" + source.getDamageType() + " sourceInstance=" + System.identityHashCode(source) + " incoming=" + event.getAmount());

        if (source.getTrueSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) source.getTrueSource();
            damage = Capabilities.getEntityProperties(attacker, damage, (prop, dmg) -> {
                dmg = prop.getRaceHandler().hurtEntity(attacked, source, dmg);
                if (dmg > 0) {
                    Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                    for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                        String key = entry.getKey();
                        AbilityHolder value = entry.getValue();
                        try {
                            IAbilityInterface ability = value.getAbility();
                            if ((ability instanceof IAttackAbility)) {
                                dmg = ((IAttackAbility) ability).hurtEntity(attacked, source, dmg);
                                if (dmg <= 0) {
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                            e.printStackTrace();
                        }
                    }
                }
                return dmg;
            });
        }

        if (damage > 0) {
            if (Capabilities.getEntityProperties(attacked) == null) {
                damage = DamageEquipment.resolve(attacked, 1, source, damage).damageAmount(damage);
            }
            damage = Capabilities.getEntityProperties(attacked, damage, (prop, dmg) -> {
                if (dmg > 0) {
                    dmg = DamageModifierEventHandler.applyHurtRules(prop, source, dmg);
                }
                if (dmg > 0) {
                    dmg = DamageModifierEventHandler.applyHurtAbilities(prop, attacked, source, dmg);
                }
                return dmg;
            });
        }
        if (damage <= 0) {
            event.setAmount(0);
            this.cancelEvent(event);
        } else {
            event.setAmount(damage);
        }
        DebugHelper.info(() -> "[Damage/HurtEventResult] target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " sourceInstance=" + System.identityHashCode(source) + " side=" + (EntityHelper.isClientWorld(attacked) ? "client" : EntityHelper.isServerWorld(attacked) ? "server" : "missing") + " amount=" + event.getAmount() + " canceled=" + this.isEventCanceled(event));
    }

    @SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
    public void onAttackActions(LivingAttackEvent event) {
        if (EntityHelper.isServerWorld(event.getEntityLiving()) && event.getEntityLiving().getServer() != null) {
            this.sourceActions.attack(event, event.getEntityLiving().getServer().getTickCounter());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
    public void onHurtActions(LivingHurtEvent event) {
        if (EntityHelper.isServerWorld(event.getEntityLiving()) && event.getEntityLiving().getServer() != null) {
            this.sourceActions.hurt(event, event.getEntityLiving().getServer().getTickCounter());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
    public void onDamageActions(LivingDamageEvent event) {
        if (EntityHelper.isServerWorld(event.getEntityLiving()) && event.getEntityLiving().getServer() != null) {
            this.sourceActions.damage(event, event.getEntityLiving().getServer().getTickCounter());
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && FMLCommonHandler.instance().getMinecraftServerInstance() != null) {
            this.sourceActions.tick(FMLCommonHandler.instance().getMinecraftServerInstance().getTickCounter());
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (EntityHelper.isServerWorld(event.getWorld())) {
            this.sourceActions.unload(event.getWorld());
        }
    }

    // Damage event, after armor and other reductions.
    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        this.applyDamage(event);
        if (this.isEventCanceled(event)) {
            return;
        }
        final EntityLivingBase attacked = event.getEntityLiving();
        TrinketHelper.forEachAccessory(attacked, (stack, item) -> {
            event.setAmount(DamageModifierEventHandler.applyAccessoryDamage(stack, item, attacked, event.getSource(), event.getAmount(), 2));
            item.eventLivingDamageAttacked(stack, attacked, event);
        });
        if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
            final EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
            TrinketHelper.forEachAccessory(attacker, (stack, item) -> item.eventLivingDamageAttacker(stack, attacker, event));
        }

    }

    protected void applyDamage(LivingDamageEvent event) {
        if (!EntityHelper.isServerWorld(event.getEntityLiving())) {
            return;
        }
        final DamageSource source = event.getSource();
        float damage = event.getAmount();
        if (source.canHarmInCreative() || source.isDamageAbsolute()) {
            float result = Capabilities.getEntityProperties(event.getEntityLiving(), damage, (prop, value) -> DamageModifierEventHandler.applyDamageRules(prop, source, value));
            if (Capabilities.getEntityProperties(event.getEntityLiving()) == null) {
                result = DamageEquipment.resolve(event.getEntityLiving(), 2, source, damage).damageAmount(damage);
            }
            event.setAmount(result);
            if (result <= 0F) {
                this.cancelEvent(event);
            }
            return;
        }
        final EntityLivingBase attacked = event.getEntityLiving();
        DebugHelper.info(() -> "[Damage/DamageEvent] side=" + (EntityHelper.isClientWorld(attacked) ? "client" : EntityHelper.isServerWorld(attacked) ? "server" : "missing") + " target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " source=" + source.getDamageType() + " sourceInstance=" + System.identityHashCode(source) + " incoming=" + event.getAmount());

        if (damage > 0F && source.getTrueSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) source.getTrueSource();
            damage = Capabilities.getEntityProperties(attacker, damage, (prop, dmg) -> {
                dmg = prop.getRaceHandler().damagedEntity(attacked, source, dmg);
                if (dmg > 0) {
                    Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                    for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                        String key = entry.getKey();
                        AbilityHolder value = entry.getValue();
                        try {
                            IAbilityInterface ability = value.getAbility();
                            if ((ability instanceof IAttackAbility)) {
                                dmg = ((IAttackAbility) ability).damageEntity(attacked, source, dmg);
                                if (dmg <= 0) {
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                            e.printStackTrace();
                        }
                    }
                }
                return dmg;
            });
        }

        if (damage >= 0) {
            damage = Capabilities.getEntityProperties(attacked, damage, (prop, dmg) -> {
                dmg = DamageModifierEventHandler.applyDamageRules(prop, source, dmg);
                if (dmg > 0) {
                    dmg = DamageModifierEventHandler.applyDamagedAbilities(prop, attacked, source, dmg);
                }
                return dmg;
            });
        }
        if (damage <= 0) {
            event.setAmount(0);
            this.cancelEvent(event);
        } else {
            event.setAmount(damage);
        }
        DebugHelper.info(() -> "[Damage/DamageEventResult] target=" + attacked.getEntityId() + " tick=" + attacked.ticksExisted + " sourceInstance=" + System.identityHashCode(source) + " side=" + (EntityHelper.isClientWorld(attacked) ? "client" : EntityHelper.isServerWorld(attacked) ? "server" : "missing") + " amount=" + event.getAmount() + " canceled=" + this.isEventCanceled(event));
    }

    @SubscribeEvent
    public void onLivingHeal(LivingHealEvent event) {
        final EntityLivingBase entity = event.getEntityLiving();
        Capabilities.getEntityProperties(entity, prop -> {
            final float amount = event.getAmount();
            float finalAmount = amount;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IHealAbility)) {
                        finalAmount = ((IHealAbility) ability).onHeal(entity, finalAmount);
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            finalAmount = prop.getRaceHandler().onHeal(finalAmount);
            if (amount != finalAmount) {
                if (finalAmount > 0) {
                    event.setAmount(finalAmount);
                } else if (!this.isEventCanceled(event)) {
                    this.cancelEvent(event);
                }
            }
        });
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        final DamageSource source = event.getSource();
        final EntityLivingBase attacked = event.getEntityLiving();
        final World world = attacked.getEntityWorld();
        if (world == null || ((attacked instanceof EntityPlayer) && EntityHelper.isClientWorld(world))) {
            return;
        }
        if (source.getTrueSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) source.getTrueSource();
            Capabilities.getEntityProperties(attacker, prop -> {
                Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                    String key = entry.getKey();
                    AbilityHolder value = entry.getValue();
                    try {
                        IAbilityInterface ability = value.getAbility();
                        if ((ability instanceof IAttackAbility)) {
                            ((IAttackAbility) ability).killedEntity(attacked, source);
                        }
                    } catch (Exception e) {
                        Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                        e.printStackTrace();
                    }
                }
            });
        }

        Capabilities.getEntityProperties(attacked, prop -> {
            boolean notDead = false;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IAttackAbility)) {
                        notDead = ((IAttackAbility) ability).died(attacked, event, notDead);
                        if (notDead) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            if (notDead) {
                this.cancelEvent(event);
            }
        });
        if (!this.isEventCanceled(event) && EntityHelper.isServerWorld(world) && source.getTrueSource() instanceof EntitySummonWrapper) {
            ((EntitySummonWrapper) source.getTrueSource()).killedEntity(attacked);
        }
        if (!this.isEventCanceled(event)) {
            EntitySummonHelper.onDeath(attacked);
        }
    }

    @SubscribeEvent
    public void onExperienceDrop(LivingExperienceDropEvent event) {
        this.applyExperienceDrop(event);
        if (this.isEventCanceled(event)) {
            return;
        }
        final EntityPlayer player = event.getAttackingPlayer();
        TrinketHelper.forEachAccessory(player, (stack, item) -> item.eventLivingExperienceDrops(stack, player, event));

    }

    protected void applyExperienceDrop(LivingExperienceDropEvent event) {
        final EntityLivingBase attacked = event.getEntityLiving();
        NBTTagCompound nbt = NBTHelper.getEntityTag(attacked);
        if (nbt.hasKey("xat:summoned")) {
            event.setDroppedExperience(0);
            return;
        }
        final EntityLivingBase attacker = event.getAttackingPlayer();
        Capabilities.getEntityProperties(attacker, prop -> {
            final int originalExp = event.getOriginalExperience();
            final int originalDropped = event.getDroppedExperience();
            int droppedExp = originalDropped;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IAttackAbility)) {
                        droppedExp = ((IAttackAbility) ability).killedEntityExpDrop(attacked, originalExp, droppedExp);
                        if (droppedExp <= 0) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            if (originalDropped != droppedExp) {
                if (droppedExp > 0) {
                    event.setDroppedExperience(droppedExp);
                } else if (!this.isEventCanceled(event)) {
                    this.cancelEvent(event);
                }
            }
        });
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        this.applyLivingDrops(event);
        if (this.isEventCanceled(event)) {
            return;
        }
        if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
            final EntityLivingBase entity = (EntityLivingBase) event.getSource().getTrueSource();
            TrinketHelper.forEachAccessory(entity, (stack, item) -> item.eventLivingDrops(stack, entity, event));
        }

        if (!this.isEventCanceled(event) && event instanceof PlayerDropsEvent) {
            TrinketContainerHelper.onPlayerDrops((PlayerDropsEvent) event);
        }
    }

    protected void applyLivingDrops(LivingDropsEvent event) {
        final EntityLivingBase attacked = event.getEntityLiving();
        NBTTagCompound nbt = NBTHelper.getEntityTag(attacked);
        if (nbt.hasKey("xat:summoned")) {
            if (!event.getDrops().isEmpty()) {
                event.getDrops().clear();
            }
            return;
        }
        final DamageSource source = event.getSource();
        if (source.getTrueSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) source.getTrueSource();
            Capabilities.getEntityProperties(attacker, prop -> {
                Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                    String key = entry.getKey();
                    AbilityHolder value = entry.getValue();
                    try {
                        IAbilityInterface ability = value.getAbility();
                        if ((ability instanceof IAttackAbility)) {
                            ((IAttackAbility) ability).killedEntityItemDrops(attacked, source, event.getLootingLevel(), event.getDrops());
                        }
                    } catch (Exception e) {
                        Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                        e.printStackTrace();
                    }
                }
            });
        }
    }

    @SubscribeEvent
    public void onLightningStrike(EntityStruckByLightningEvent event) {
        if (!(event.getEntity() instanceof EntityLivingBase)) {
            return;
        }
        final EntityLivingBase entity = (EntityLivingBase) event.getEntity();
        if (!entity.isEntityAlive()) {
            return;
        }
        Capabilities.getEntityProperties(entity, prop -> {
            boolean cancel = false;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder holder = entry.getValue();
                try {
                    final IAbilityInterface handler = holder.getAbility();
                    if (handler instanceof ILightningStrikeAbility) {
                        cancel = ((ILightningStrikeAbility) handler).onStruckByLightning(entity, cancel);
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            if (cancel) {
                event.setResult(Result.DENY);
            }
        });
    }


    @SubscribeEvent
    public void onAccessoryAttack(LivingAttackEvent event) {
        final EntityLivingBase attacked = event.getEntityLiving();
        TrinketHelper.forEachAccessory(attacked, (stack, item) -> {
            DamageModifierEventHandler.applyAccessoryAttack(stack, item, attacked, event);
            item.eventLivingAttacked(stack, attacked, event);
        });
        if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
            final EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
            TrinketHelper.forEachAccessory(attacker, (stack, item) -> item.eventLivingAttacker(stack, attacker, event));
        }
    }
}
