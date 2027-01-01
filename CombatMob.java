package com.example.bossrush;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CombatMob extends Monster {
    /** true на клиенте и сервере, пока идёт мини-игра */
    private static final EntityDataAccessor<Boolean> DUEL =
            SynchedEntityData.defineId(CombatMob.class, EntityDataSerializers.BOOLEAN);

    public final Spec spec;
    private final ServerBossEvent bossBar;

    public CombatMob(EntityType<? extends CombatMob> type, Level level, Spec spec) {
        super(type, level);
        this.spec = spec;
        this.xpReward = spec.boss() ? 150 : 10;
        this.bossBar = spec.boss() ? new ServerBossEvent(getDisplayName(),
                BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10) : null;
        if (spec.boss()) setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes(Spec s) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, s.health())
                .add(Attributes.ATTACK_DAMAGE, s.damage())
                .add(Attributes.MOVEMENT_SPEED, s.boss() ? 0.27 : 0.25)
                .add(Attributes.FOLLOW_RANGE, s.boss() ? 32 : 20)
                .add(Attributes.ARMOR, s.boss() ? 6 : 2)
                .add(Attributes.KNOCKBACK_RESISTANCE, s.boss() ? 1.0 : 0.1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DUEL, false);
    }

    public boolean inDuel() { return entityData.get(DUEL); }
    public void setDuel(boolean v) {
        entityData.set(DUEL, v);
        if (v) { getNavigation().stop(); setTarget(null); setDeltaMovement(0, 0, 0); }
    }

    // не сохраняется в мир, поэтому моб не может "зависнуть" после перезахода
    @Override
    protected boolean isImmobile() { return inDuel() || super.isImmobile(); }

    @Override
    public boolean isPushable() { return !inDuel() && super.isPushable(); }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        MobEffect effect = switch (spec.effect()) {
            case "POISON" -> MobEffects.POISON;
            case "WEAKNESS" -> MobEffects.WEAKNESS;
            case "MOVEMENT_SLOWDOWN" -> MobEffects.MOVEMENT_SLOWDOWN;
            case "HUNGER" -> MobEffects.HUNGER;
            case "BLINDNESS" -> MobEffects.BLINDNESS;
            case "DIG_SLOWDOWN" -> MobEffects.DIG_SLOWDOWN;
            case "WITHER" -> MobEffects.WITHER;
            default -> null;
        };
        if (hit && effect != null && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(effect, spec.boss() ? 100 : 60), this);
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (spec.boss()) {
            drop(Items.DIAMOND, 3, 8);
            drop(Items.EMERALD, 8, 20);
            drop(Items.GOLDEN_APPLE, 1, 3);
        } else {
            drop(Items.EMERALD, 0, 2);
            drop(Items.EXPERIENCE_BOTTLE, 0, 1);
        }
    }

    private void drop(Item item, int min, int max) {
        int count = min + random.nextInt(max - min + 1);
        if (count > 0) spawnAtLocation(new ItemStack(item, count));
    }

    @Override
    public void tick() {
        super.tick();
        if (bossBar != null && !level().isClientSide) bossBar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (bossBar != null) bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (bossBar != null) bossBar.removePlayer(player);
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        if (bossBar != null) bossBar.setName(getDisplayName());
    }

    @Override
    public boolean removeWhenFarAway(double distance) { return !spec.boss(); }
}
