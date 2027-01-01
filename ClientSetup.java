package com.example.bossrush.client;

import com.example.bossrush.BossRush;
import com.example.bossrush.CombatMob;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossRush.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static ModelLayerLocation layer(String id) {
        return new ModelLayerLocation(new ResourceLocation(BossRush.ID, id), "main");
    }

    /** Все яйца призыва используют ванильную модель яйца (без отдельных json-файлов). */
    @SubscribeEvent
    public static void eggModels(ModelEvent.ModifyBakingResult event) {
        var egg = event.getModels().get(new ModelResourceLocation("minecraft", "pig_spawn_egg", "inventory"));
        BossRush.MOBS.keySet().forEach(s -> event.getModels().put(
                new ModelResourceLocation(BossRush.ID, s.id() + "_spawn_egg", "inventory"), egg));
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        BossRush.MOBS.keySet().forEach(s -> event.registerLayerDefinition(layer(s.id()), () -> ModModels.create(s.id())));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        BossRush.MOBS.forEach((spec, type) -> event.registerEntityRenderer(type.get(),
                ctx -> new Renderer(ctx, spec.id(), spec.scale())));
    }

    static final class Renderer extends MobRenderer<CombatMob, Model> {
        private final ResourceLocation texture;
        private final float scale;

        Renderer(EntityRendererProvider.Context ctx, String id, float scale) {
            super(ctx, new Model(ctx.bakeLayer(layer(id)), ModModels.parts(id)), 0.5f * scale);
            this.texture = new ResourceLocation(BossRush.ID, "textures/entity/" + id + ".png");
            this.scale = scale;
            RenderType glow = RenderType.eyes(new ResourceLocation(BossRush.ID, "textures/entity/" + id + "_glow.png"));
            addLayer(new EyesLayer<CombatMob, Model>(this) {
                @Override
                public RenderType renderType() { return glow; }
            });
        }

        @Override
        public ResourceLocation getTextureLocation(CombatMob mob) { return texture; }

        @Override
        protected void scale(CombatMob mob, PoseStack pose, float partial) { pose.scale(scale, scale, scale); }
    }

    /** Общая анимация по именам частей модели. */
    static final class Model extends HierarchicalModel<CombatMob> {
        private final ModelPart root;
        private final String[] names;

        Model(ModelPart root, String[] names) {
            this.root = root;
            this.names = names;
        }

        @Override
        public ModelPart root() { return root; }

        @Override
        public void setupAnim(CombatMob mob, float swing, float amount, float age, float headYaw, float headPitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            boolean duel = mob.inDuel();
            for (String n : names) {
                ModelPart p = root.getChild(n);
                boolean right = n.contains("_r") || n.contains("_br");
                float side = right ? 1 : -1;
                if (n.equals("head")) {
                    p.yRot += headYaw * Mth.DEG_TO_RAD;
                    p.xRot += headPitch * Mth.DEG_TO_RAD + Mth.sin(age * 0.07f) * 0.04f;
                } else if (n.startsWith("leg")) {
                    float phase = n.equals("leg_r") || n.equals("leg_bl") || n.equals("leg_r1") || n.equals("leg_l0")
                            || n.equals("leg_l2") ? 0 : Mth.PI;
                    float move = Mth.cos(swing * 0.66f + phase) * amount;
                    if (n.length() == 6 && Character.isDigit(n.charAt(5))) p.yRot += move * 0.6f; // паучьи лапы
                    else p.xRot += move * 1.2f;
                } else if (n.startsWith("arm")) {
                    p.xRot += Mth.cos(swing * 0.66f + (right ? Mth.PI : 0)) * amount * 0.8f;
                    p.zRot += side * (0.07f + Mth.sin(age * 0.09f) * 0.05f);
                    p.xRot -= Mth.sin(attackTime * Mth.PI) * 1.8f;
                    if (duel) { // боевая стойка
                        p.xRot -= 1.1f + Mth.sin(age * 0.25f + side) * 0.25f;
                        p.zRot += side * 0.5f;
                    }
                } else if (n.startsWith("wing")) {
                    p.yRot += side * Mth.sin(age * (duel ? 0.5f : 0.15f)) * (duel ? 0.6f : 0.25f);
                } else if (n.startsWith("tail")) {
                    p.yRot += Mth.sin(age * (duel ? 0.6f : 0.15f)) * 0.4f;
                } else if (n.startsWith("float")) {
                    p.yRot += age * (duel ? 0.3f : 0.08f);
                    p.y += Mth.sin(age * 0.1f + n.charAt(6)) * 2;
                }
                if (mob.spec.id().contains("wraith") || mob.spec.id().contains("imp")) p.y += Mth.sin(age * 0.12f) * 1.5f;
            }
        }
    }
}
