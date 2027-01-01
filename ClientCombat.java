package com.example.bossrush.client;

import com.example.bossrush.BossRush;
import com.example.bossrush.Net;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Камера от 3-го лица с монстром в центре экрана + тряска. */
@Mod.EventBusSubscriber(modid = BossRush.ID, value = Dist.CLIENT)
public final class ClientCombat {
    private static CombatScreen screen;
    private static CameraType oldCamera;
    private static ArmorStand view; // невидимая точка обзора, в мир не добавляется
    private static int mobId, shake;
    private static float camYaw;

    public static void handle(Net.State s) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (s.phase() == Net.Phase.END) { stop(); return; }
        if (screen == null) {
            Entity mob = mc.level.getEntity(s.mobId());
            mobId = s.mobId();
            oldCamera = mc.options.getCameraType();
            view = new ArmorStand(mc.level, mc.player.getX(), mc.player.getY(), mc.player.getZ());
            Vec3 to = mob == null ? mc.player.getLookAngle() : mob.position().subtract(mc.player.position());
            camYaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90 + 24; // игрок сбоку, монстр в центре
            screen = new CombatScreen();
            updateView();
            updateView();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.setCameraEntity(view);
            mc.setScreen(screen);
        }
        screen.apply(s);
        if (s.phase() == Net.Phase.FINISH) shake = s.boss() ? 55 : 30;
    }

    private static void updateView() {
        Minecraft mc = Minecraft.getInstance();
        Entity mob = mc.level == null ? null : mc.level.getEntity(mobId);
        if (view == null || mob == null) return;
        float pitch = 16;
        Vec3 look = Vec3.directionFromRotation(pitch, camYaw);
        Vec3 center = mob.position().add(0, mob.getBbHeight() * 0.55, 0);
        double distance = 7.5 + mob.getBbHeight();
        // ванильная камера отъезжает на 4 блока назад от точки обзора
        Vec3 p = center.subtract(look.scale(distance - 4)).subtract(0, view.getEyeHeight(), 0);
        view.xo = view.xOld = view.getX();
        view.yo = view.yOld = view.getY();
        view.zo = view.zOld = view.getZ();
        view.setPos(p);
        view.setXRot(pitch); view.xRotO = pitch;
        view.setYRot(camYaw); view.yRotO = camYaw;
        view.setYHeadRot(camYaw); view.yHeadRotO = camYaw;
    }

    private static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (screen == null) return;
        CombatScreen closing = screen;
        screen = null;
        view = null;
        shake = 0;
        if (mc.player != null) mc.setCameraEntity(mc.player);
        mc.options.setCameraType(oldCamera);
        if (mc.screen == closing) mc.setScreen(null);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || screen == null || mc.isPaused()) return;
        if (mc.player == null || !mc.player.isAlive()) { stop(); return; }
        updateView();
        if (shake > 0) shake--;
        if (mc.screen == null) mc.setScreen(screen);
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); // F5 не сбивает камеру
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        if (shake <= 0) return;
        double t = (shake - event.getPartialTick()) * 2.3;
        float power = Math.min(shake, 25) / 12f;
        event.setRoll(event.getRoll() + (float) Math.sin(t) * power);
        event.setPitch(event.getPitch() + (float) Math.cos(t * 1.7) * power * 0.6f);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { stop(); }
}
