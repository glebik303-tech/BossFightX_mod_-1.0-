package com.example.bossrush;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.*;

/** Вся боевая логика на сервере. Клиент только рисует мини-игру и сообщает результат. */
public final class CombatManager {
    private static final int MONSTER_GAMES = 5, BOSS_GAMES = 7;
    private static final Map<UUID, Duel> DUELS = new HashMap<>();
    /** разрешает один "наш" удар сквозь защиту дуэли */
    private static boolean scripted = false;

    private static final class Duel {
        CombatMob mob;
        Net.Phase phase = Net.Phase.INTRO;
        int timer = 25, round = 1, total = 1, lives = 0, style = 0, game = -1;
        final List<Integer> order = new ArrayList<>();
        Vec3 playerPos, mobPos;
        float yaw;
    }

    // ---------- запуск ----------
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!(event.getTarget() instanceof CombatMob mob)) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player && !player.isSpectator()
                && mob.isAlive() && !mob.inDuel() && !DUELS.containsKey(player.getUUID())) {
            start(player, mob);
        }
    }

    private static void start(ServerPlayer player, CombatMob mob) {
        Duel d = new Duel();
        d.mob = mob;
        var random = mob.getRandom();
        if (mob.spec.boss()) {
            d.total = 4 + random.nextInt(4); // 4..7
            d.lives = 2;
            for (int i = 0; i < BOSS_GAMES; i++) d.order.add(i);
        } else {
            for (int i = 0; i < MONSTER_GAMES; i++) d.order.add(i);
        }
        Collections.shuffle(d.order);

        player.stopRiding();
        ServerLevel level = player.serverLevel();
        d.playerPos = findSpot(level, player, mob, mob.spec.boss() ? 7.0 : 4.5);
        d.mobPos = mob.position();
        d.yaw = yawTo(d.playerPos, d.mobPos);

        particles(level, ParticleTypes.REVERSE_PORTAL, player.position().add(0, 1, 0), 40, 0.4, 0.1);
        player.teleportTo(level, d.playerPos.x, d.playerPos.y, d.playerPos.z, d.yaw, 10);
        particles(level, ParticleTypes.PORTAL, d.playerPos.add(0, 1, 0), 40, 0.4, 0.5);
        sound(level, d.playerPos, SoundEvents.ENDERMAN_TELEPORT, 1.2f);

        mob.setDuel(true);
        face(mob, d.playerPos);
        DUELS.put(player.getUUID(), d);
        send(player, d);
    }

    private static Vec3 findSpot(ServerLevel level, ServerPlayer player, CombatMob mob, double wanted) {
        Vec3 away = player.position().subtract(mob.position());
        double base = Math.atan2(away.z, away.x);
        for (double dist = wanted; dist >= 2.5; dist -= 1.0) {
            for (int i = 0; i < 12; i++) {
                double angle = base + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * Math.PI / 6;
                for (int dy : new int[]{0, 1, -1, 2, -2}) {
                    Vec3 p = new Vec3(mob.getX() + Math.cos(angle) * dist, Math.floor(mob.getY()) + dy,
                            mob.getZ() + Math.sin(angle) * dist);
                    var box = player.getDimensions(Pose.STANDING).makeBoundingBox(p);
                    BlockPos below = BlockPos.containing(p.x, p.y - 0.1, p.z);
                    if (!level.noCollision(player, box) || level.containsAnyLiquid(box)) continue;
                    if (level.getBlockState(below).getCollisionShape(level, below).isEmpty()) continue;
                    if (level.clip(new ClipContext(p.add(0, 1.6, 0), mob.getEyePosition(),
                            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) continue;
                    return p;
                }
            }
        }
        return player.position();
    }

    // ---------- защита во время дуэли ----------
    @SubscribeEvent
    public static void onDamage(LivingAttackEvent event) {
        if (scripted || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (event.getEntity() instanceof ServerPlayer p && DUELS.containsKey(p.getUUID())) {
            event.setCanceled(true);
        } else if (event.getEntity() instanceof CombatMob mob
                && (mob.inDuel() || event.getSource().getEntity() instanceof ServerPlayer)) {
            event.setCanceled(true); // стрелы и прочее тоже не обходят мини-игры
        }
    }

    // ---------- результат мини-игры ----------
    static void result(ServerPlayer player, Net.Result msg) {
        Duel d = DUELS.get(player.getUUID());
        if (d == null || d.phase != Net.Phase.GAME) return;
        if (msg.surrender()) { fail(player, d, true); return; }
        if (d.timer < 20) return; // быстрее секунды пройти нельзя
        if (msg.win()) {
            d.phase = Net.Phase.FINISH;
            d.style = player.getRandom().nextInt(2); // 0 магия, 1 удар
            d.timer = 0;
            send(player, d);
        } else {
            fail(player, d, false);
        }
    }

    private static void fail(ServerPlayer player, Duel d, boolean surrender) {
        CombatMob mob = d.mob;
        scripted = true;
        player.hurt(player.damageSources().mobAttack(mob), mob.spec.damage() * (mob.spec.boss() ? 0.9f : 1f));
        scripted = false;
        particles(player.serverLevel(), ParticleTypes.DAMAGE_INDICATOR, player.position().add(0, 1, 0), 15, 0.4, 0.2);
        sound(player.serverLevel(), player.position(), SoundEvents.PLAYER_HURT, 0.8f);
        if (!player.isAlive()) { end(player, d); return; }
        if (!surrender && mob.spec.boss() && d.lives > 0) {
            d.lives--;
            rest(player, d);
        } else {
            if (mob.spec.boss()) mob.setHealth(mob.getMaxHealth());
            end(player, d);
        }
    }

    private static void rest(ServerPlayer player, Duel d) {
        d.phase = Net.Phase.BREAK;
        d.timer = 100; // 5 секунд
        send(player, d);
    }

    // ---------- тики ----------
    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || DUELS.isEmpty()) return;
        MinecraftServer server = event.getServer();
        for (UUID id : new ArrayList<>(DUELS.keySet())) {
            Duel d = DUELS.get(id);
            if (d == null) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null || !player.isAlive() || !d.mob.isAlive() && d.phase != Net.Phase.FINISH
                    || player.level() != d.mob.level()) {
                if (player != null) end(player, d); else { d.mob.setDuel(false); DUELS.remove(id); }
                continue;
            }
            switch (d.phase) {
                case INTRO, BREAK -> {
                    face(d.mob, player.position());
                    if (--d.timer <= 0) {
                        d.phase = Net.Phase.GAME;
                        d.game = d.order.get((d.round - 1) % d.order.size());
                        d.timer = 0;
                        send(player, d);
                    }
                }
                case GAME -> { if (++d.timer > 20 * 90) fail(player, d, true); }
                case FINISH -> finish(player, d);
                default -> { }
            }
        }
    }

    // ---------- анимации добивающих ударов ----------
    private static void finish(ServerPlayer player, Duel d) {
        int t = d.timer++;
        ServerLevel level = player.serverLevel();
        CombatMob mob = d.mob;
        boolean boss = mob.spec.boss();
        int impact = boss ? 30 : 16, length = boss ? 55 : 32;
        Vec3 from = d.playerPos.add(0, 1.2, 0);
        Vec3 to = d.mobPos.add(0, mob.getBbHeight() * 0.55, 0);
        Vec3 dir = to.subtract(from);

        if (d.style == 0) { // МАГИЯ
            if (t == 0) { sound(level, from, SoundEvents.EVOKER_CAST_SPELL, 1f); player.swing(InteractionHand.MAIN_HAND, true); }
            if (t < impact) {
                ring(level, ParticleTypes.ENCHANT, d.playerPos.add(0, 0.2 + t * 0.06, 0), 1.2, 16, t * 0.3);
                // летящая спиральная сфера
                double k = Math.max(0, (t - impact / 2.0) / (impact / 2.0));
                Vec3 orb = from.add(dir.scale(k));
                particles(level, boss ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD, orb, 8, 0.12, 0.02);
                for (int s = 0; s < (boss ? 3 : 2); s++) {
                    double a = t * 0.7 + s * Math.PI * 2 / (boss ? 3 : 2);
                    particles(level, ParticleTypes.WITCH, orb.add(Math.cos(a) * 0.6, Math.sin(a) * 0.6, 0), 2, 0.02, 0);
                }
            }
        } else { // УДАР РУКОЙ: рывок к монстру и обратно
            Vec3 near = d.mobPos.subtract(new Vec3(dir.x, 0, dir.z).normalize().scale(mob.getBbWidth() + 0.9));
            int dash = impact - 6;
            if (t == 0) sound(level, from, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f);
            if (t >= dash && t <= impact) {
                Vec3 p = d.playerPos.lerp(new Vec3(near.x, d.playerPos.y, near.z), (t - dash) / 6.0);
                move(player, d, p);
                particles(level, ParticleTypes.CLOUD, p.add(0, 0.6, 0), 6, 0.2, 0.02);
                particles(level, ParticleTypes.ELECTRIC_SPARK, p.add(0, 1.1, 0), 10, 0.3, 0.1);
            } else if (t < dash) {
                ring(level, ParticleTypes.CRIT, d.playerPos.add(0, 0.1, 0), 1.6 - t * 1.4 / dash, 20, t * 0.2);
            }
            if (t == impact - 2) player.swing(InteractionHand.MAIN_HAND, true);
            if (t == impact + 8) move(player, d, d.playerPos);
        }

        if (t == impact) impact(player, d, to);

        if (t > impact && boss) { // ударная волна
            ring(level, ParticleTypes.SOUL_FIRE_FLAME, d.mobPos.add(0, 0.2, 0), (t - impact) * 0.35, 40, 0);
            ring(level, ParticleTypes.END_ROD, d.mobPos.add(0, 0.5, 0), (t - impact) * 0.22, 24, t * 0.2);
        }

        if (t >= length) {
            if (!mob.isAlive() || d.round >= d.total) end(player, d);
            else { d.round++; move(player, d, d.playerPos); rest(player, d); }
        }
    }

    private static void impact(ServerPlayer player, Duel d, Vec3 at) {
        ServerLevel level = player.serverLevel();
        CombatMob mob = d.mob;
        boolean boss = mob.spec.boss(), last = d.round >= d.total;
        particles(level, ParticleTypes.FLASH, at, 1, 0, 0);
        particles(level, ParticleTypes.EXPLOSION, at, boss ? 5 : 1, boss ? 0.8 : 0, 0);
        particles(level, ParticleTypes.CRIT, at, 60, 0.5, 0.8);
        particles(level, ParticleTypes.ENCHANTED_HIT, at, 40, 0.5, 0.6);
        sound(level, at, SoundEvents.GENERIC_EXPLODE, boss ? 0.8f : 1.5f);
        sound(level, at, SoundEvents.PLAYER_ATTACK_CRIT, 0.7f);
        if (boss) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(d.mobPos);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
            particles(level, ParticleTypes.SONIC_BOOM, at, 1, 0, 0);
            particles(level, ParticleTypes.DRAGON_BREATH, at, 120, 0.3, 0.25);
            if (last) {
                particles(level, ParticleTypes.EXPLOSION_EMITTER, at, 2, 0.5, 0);
                particles(level, ParticleTypes.TOTEM_OF_UNDYING, at, 200, 0.5, 0.8);
                sound(level, at, SoundEvents.TOTEM_USE, 0.8f);
            }
        }
        DamageSource source = player.damageSources().playerAttack(player);
        scripted = true;
        mob.invulnerableTime = 0;
        if (last) {
            mob.hurt(source, 100_000f); // засчитывается игроку: лут и опыт
        } else {
            mob.setHealth(Math.max(1f, mob.getHealth() - mob.getMaxHealth() / d.total));
            level.broadcastDamageEvent(mob, source);
        }
        scripted = false;
    }

    // ---------- завершение ----------
    private static void end(ServerPlayer player, Duel d) {
        DUELS.remove(player.getUUID());
        d.mob.setDuel(false);
        d.phase = Net.Phase.END;
        send(player, d);
        player.invulnerableTime = 40; // секунда-две, чтобы прийти в себя
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Duel d = DUELS.remove(event.getEntity().getUUID());
        if (d != null) d.mob.setDuel(false);
    }

    @SubscribeEvent
    public static void onStop(ServerStoppingEvent event) { DUELS.clear(); }

    // ---------- помощники ----------
    private static void send(ServerPlayer p, Duel d) {
        Net.send(p, new Net.State(d.phase, d.mob.getId(), d.mob.spec.boss(), d.game, d.round, d.total, d.lives, d.style));
    }

    private static void move(ServerPlayer player, Duel d, Vec3 p) {
        player.teleportTo(player.serverLevel(), p.x, p.y, p.z, d.yaw, 10);
    }

    private static float yawTo(Vec3 from, Vec3 to) {
        return (float) (Mth.atan2(to.z - from.z, to.x - from.x) * 180 / Math.PI) - 90;
    }

    private static void face(Entity e, Vec3 target) {
        float yaw = yawTo(e.position(), target);
        e.setYRot(yaw);
        e.setYHeadRot(yaw);
        e.setYBodyRot(yaw);
    }

    private static void particles(ServerLevel l, ParticleOptions type, Vec3 p, int count, double spread, double speed) {
        l.sendParticles(type, p.x, p.y, p.z, count, spread, spread, spread, speed);
    }

    private static void ring(ServerLevel l, ParticleOptions type, Vec3 c, double radius, int points, double turn) {
        for (int i = 0; i < points; i++) {
            double a = turn + i * Math.PI * 2 / points;
            particles(l, type, c.add(Math.cos(a) * radius, 0, Math.sin(a) * radius), 1, 0, 0);
        }
    }

    private static void sound(ServerLevel l, Vec3 p, SoundEvent s, float pitch) {
        l.playSound(null, p.x, p.y, p.z, s, SoundSource.HOSTILE, 1f, pitch);
    }
}
