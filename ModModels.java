package com.example.bossrush.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Сгенерировано tools/gen.py: геометрия совпадает с развёрткой текстур. */
public final class ModModels {
    public static LayerDefinition create(String id) {
        return switch (id) {
            case "forest_lurker" -> forest_lurker();
            case "sand_stalker" -> sand_stalker();
            case "frost_wraith" -> frost_wraith();
            case "swamp_shambler" -> swamp_shambler();
            case "jungle_prowler" -> jungle_prowler();
            case "mountain_golem" -> mountain_golem();
            case "plains_tusker" -> plains_tusker();
            case "cave_crawler" -> cave_crawler();
            case "tide_drowner" -> tide_drowner();
            case "ember_imp" -> ember_imp();
            case "grove_king" -> grove_king();
            case "sand_pharaoh" -> sand_pharaoh();
            case "frost_queen" -> frost_queen();
            case "mire_lord" -> mire_lord();
            case "stone_titan" -> stone_titan();
            case "inferno_overlord" -> inferno_overlord();
            default -> throw new IllegalArgumentException(id);
        };
    }
    public static String[] parts(String id) {
        return switch (id) {
            case "forest_lurker" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "sand_stalker" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "frost_wraith" -> new String[]{"head", "body", "arm_r", "arm_l", "float_a", "float_b", "float_c"};
            case "swamp_shambler" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "jungle_prowler" -> new String[]{"body", "head", "leg_r", "leg_l", "leg_br", "leg_bl", "tail"};
            case "mountain_golem" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "plains_tusker" -> new String[]{"body", "head", "leg_r", "leg_l", "leg_br", "leg_bl", "tail"};
            case "cave_crawler" -> new String[]{"body", "head", "leg_r0", "leg_l0", "leg_r1", "leg_l1", "leg_r2", "leg_l2"};
            case "tide_drowner" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "ember_imp" -> new String[]{"head", "body", "arm_r", "arm_l", "float_a", "float_b", "float_c"};
            case "grove_king" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l", "wing_r", "wing_l"};
            case "sand_pharaoh" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "frost_queen" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l", "wing_r", "wing_l"};
            case "mire_lord" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "stone_titan" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"};
            case "inferno_overlord" -> new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l", "wing_r", "wing_l"};
            default -> new String[0];
        };
    }
    private static LayerDefinition forest_lurker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(36, 18).addBox(-9.0F,-11.0F,-1.0F,6.0F,2.0F,2.0F).texOffs(53, 18).addBox(3.0F,-11.0F,-1.0F,6.0F,2.0F,2.0F).texOffs(0, 18).addBox(-9.0F,-15.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(9, 18).addBox(7.0F,-15.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(18, 18).addBox(-6.0F,-14.0F,-1.0F,2.0F,3.0F,2.0F).texOffs(27, 18).addBox(4.0F,-14.0F,-1.0F,2.0F,3.0F,2.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(17, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(109, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition sand_stalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(18, 18).addBox(-7.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(29, 18).addBox(4.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(0, 18).addBox(-7.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(9, 18).addBox(5.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(17, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(109, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition frost_wraith() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F), PartPose.offsetAndRotation(0.0F,6.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(59, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,8.0F,4.0F).texOffs(84, 0).addBox(-3.0F,8.0F,-1.5F,6.0F,5.0F,3.0F).texOffs(9, 17).addBox(-1.0F,13.0F,-1.0F,2.0F,4.0F,2.0F), PartPose.offsetAndRotation(0.0F,6.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(33, 0).addBox(-3.0F,-2.0F,-1.5F,3.0F,11.0F,3.0F), PartPose.offsetAndRotation(-5.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(46, 0).addBox(0.0F,-2.0F,-1.5F,3.0F,11.0F,3.0F), PartPose.offsetAndRotation(5.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("float_a", CubeListBuilder.create().texOffs(103, 0).addBox(-11.0F,-2.0F,-1.0F,2.0F,6.0F,2.0F), PartPose.offsetAndRotation(0.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("float_b", CubeListBuilder.create().texOffs(112, 0).addBox(9.0F,-2.0F,-1.0F,2.0F,6.0F,2.0F), PartPose.offsetAndRotation(0.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("float_c", CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F,-2.0F,8.0F,2.0F,6.0F,2.0F), PartPose.offsetAndRotation(0.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition swamp_shambler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(11, 18).addBox(-1.0F,-12.0F,-3.0F,2.0F,4.0F,7.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F).texOffs(0, 18).addBox(-1.0F,1.0F,2.0F,2.0F,9.0F,3.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(17, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(109, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition jungle_prowler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F,-4.0F,-8.0F,10.0F,9.0F,16.0F).texOffs(84, 0).addBox(-2.0F,-6.0F,-6.0F,4.0F,2.0F,11.0F), PartPose.offsetAndRotation(0.0F,13.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(53, 0).addBox(-4.0F,-4.0F,-7.0F,8.0F,8.0F,7.0F).texOffs(91, 26).addBox(-5.0F,1.0F,-8.0F,2.0F,2.0F,4.0F).texOffs(104, 26).addBox(3.0F,1.0F,-8.0F,2.0F,2.0F,4.0F).texOffs(117, 26).addBox(-4.0F,-6.0F,-3.0F,2.0F,2.0F,2.0F).texOffs(0, 38).addBox(2.0F,-6.0F,-3.0F,2.0F,2.0F,2.0F), PartPose.offsetAndRotation(0.0F,11.0F,-8.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(-3.0F,17.0F,-5.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(17, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(3.0F,17.0F,-5.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(34, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(-3.0F,17.0F,6.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(51, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(3.0F,17.0F,6.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(68, 26).addBox(-1.0F,-1.0F,0.0F,2.0F,2.0F,9.0F), PartPose.offsetAndRotation(0.0F,10.0F,8.0F,0.4F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition mountain_golem() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(42, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F), PartPose.offsetAndRotation(0.0F,1.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(75, 0).addBox(-6.0F,0.0F,-2.0F,12.0F,12.0F,4.0F), PartPose.offsetAndRotation(0.0F,1.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F,-2.0F,-2.5F,5.0F,13.0F,5.0F).texOffs(17, 19).addBox(-6.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(-6.0F,3.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(21, 0).addBox(0.0F,-2.0F,-2.5F,5.0F,13.0F,5.0F).texOffs(46, 19).addBox(-1.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(6.0F,3.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(108, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,11.0F,4.0F), PartPose.offsetAndRotation(-2.0F,13.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(0, 19).addBox(-2.0F,0.0F,-2.0F,4.0F,11.0F,4.0F), PartPose.offsetAndRotation(2.0F,13.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition plains_tusker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F,-4.0F,-8.0F,10.0F,9.0F,16.0F).texOffs(84, 0).addBox(-2.0F,-6.0F,-6.0F,4.0F,2.0F,11.0F), PartPose.offsetAndRotation(0.0F,13.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(53, 0).addBox(-4.0F,-4.0F,-7.0F,8.0F,8.0F,7.0F).texOffs(91, 26).addBox(-5.0F,1.0F,-8.0F,2.0F,2.0F,4.0F).texOffs(104, 26).addBox(3.0F,1.0F,-8.0F,2.0F,2.0F,4.0F).texOffs(117, 26).addBox(-4.0F,-6.0F,-3.0F,2.0F,2.0F,2.0F).texOffs(0, 38).addBox(2.0F,-6.0F,-3.0F,2.0F,2.0F,2.0F), PartPose.offsetAndRotation(0.0F,11.0F,-8.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(-3.0F,17.0F,-5.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(17, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(3.0F,17.0F,-5.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(34, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(-3.0F,17.0F,6.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(51, 26).addBox(-2.0F,0.0F,-2.0F,4.0F,7.0F,4.0F), PartPose.offsetAndRotation(3.0F,17.0F,6.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(68, 26).addBox(-1.0F,-1.0F,0.0F,2.0F,2.0F,9.0F), PartPose.offsetAndRotation(0.0F,10.0F,8.0F,0.4F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition cave_crawler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F,-5.0F,-4.0F,12.0F,9.0F,12.0F).texOffs(80, 0).addBox(-2.0F,-7.0F,-1.0F,4.0F,2.0F,6.0F), PartPose.offsetAndRotation(0.0F,17.0F,3.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(49, 0).addBox(-4.0F,-3.0F,-7.0F,8.0F,7.0F,7.0F).texOffs(101, 0).addBox(-3.0F,3.0F,-8.0F,2.0F,3.0F,2.0F).texOffs(110, 0).addBox(1.0F,3.0F,-8.0F,2.0F,3.0F,2.0F), PartPose.offsetAndRotation(0.0F,18.0F,-1.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(0, 22).addBox(-10.0F,-1.0F,-1.0F,11.0F,2.0F,2.0F), PartPose.offsetAndRotation(-5.0F,18.0F,-1.0F,0.0F,-0.5F,-0.55F));
        root.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(27, 22).addBox(-1.0F,-1.0F,-1.0F,11.0F,2.0F,2.0F), PartPose.offsetAndRotation(5.0F,18.0F,-1.0F,0.0F,0.5F,0.55F));
        root.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(54, 22).addBox(-10.0F,-1.0F,-1.0F,11.0F,2.0F,2.0F), PartPose.offsetAndRotation(-5.0F,18.0F,2.0F,0.0F,0.0F,-0.55F));
        root.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(81, 22).addBox(-1.0F,-1.0F,-1.0F,11.0F,2.0F,2.0F), PartPose.offsetAndRotation(5.0F,18.0F,2.0F,0.0F,0.0F,0.55F));
        root.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 27).addBox(-10.0F,-1.0F,-1.0F,11.0F,2.0F,2.0F), PartPose.offsetAndRotation(-5.0F,18.0F,5.0F,0.0F,0.5F,-0.55F));
        root.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(27, 27).addBox(-1.0F,-1.0F,-1.0F,11.0F,2.0F,2.0F), PartPose.offsetAndRotation(5.0F,18.0F,5.0F,0.0F,-0.5F,0.55F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition tide_drowner() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(11, 18).addBox(-1.0F,-12.0F,-3.0F,2.0F,4.0F,7.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F).texOffs(0, 18).addBox(-1.0F,1.0F,2.0F,2.0F,9.0F,3.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(17, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(109, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition ember_imp() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(36, 17).addBox(-7.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(47, 17).addBox(4.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(9, 17).addBox(-7.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(18, 17).addBox(5.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F), PartPose.offsetAndRotation(0.0F,6.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(59, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,8.0F,4.0F).texOffs(84, 0).addBox(-3.0F,8.0F,-1.5F,6.0F,5.0F,3.0F).texOffs(27, 17).addBox(-1.0F,13.0F,-1.0F,2.0F,4.0F,2.0F), PartPose.offsetAndRotation(0.0F,6.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(33, 0).addBox(-3.0F,-2.0F,-1.5F,3.0F,11.0F,3.0F), PartPose.offsetAndRotation(-5.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(46, 0).addBox(0.0F,-2.0F,-1.5F,3.0F,11.0F,3.0F), PartPose.offsetAndRotation(5.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("float_a", CubeListBuilder.create().texOffs(103, 0).addBox(-11.0F,-2.0F,-1.0F,2.0F,6.0F,2.0F), PartPose.offsetAndRotation(0.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("float_b", CubeListBuilder.create().texOffs(112, 0).addBox(9.0F,-2.0F,-1.0F,2.0F,6.0F,2.0F), PartPose.offsetAndRotation(0.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("float_c", CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F,-2.0F,8.0F,2.0F,6.0F,2.0F), PartPose.offsetAndRotation(0.0F,8.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition grove_king() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(27, 31).addBox(-9.0F,-11.0F,-1.0F,6.0F,2.0F,2.0F).texOffs(44, 31).addBox(3.0F,-11.0F,-1.0F,6.0F,2.0F,2.0F).texOffs(112, 18).addBox(-9.0F,-15.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(0, 31).addBox(7.0F,-15.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(9, 31).addBox(-6.0F,-14.0F,-1.0F,2.0F,3.0F,2.0F).texOffs(18, 31).addBox(4.0F,-14.0F,-1.0F,2.0F,3.0F,2.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(0, 18).addBox(-6.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(17, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(29, 18).addBox(-1.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(109, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(61, 31).addBox(-14.0F,-6.0F,0.0F,14.0F,3.0F,1.0F).texOffs(58, 18).addBox(-12.0F,-3.0F,0.0F,12.0F,10.0F,1.0F), PartPose.offsetAndRotation(-3.0F,2.0F,3.0F,0.0F,0.35F,0.0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(92, 31).addBox(0.0F,-6.0F,0.0F,14.0F,3.0F,1.0F).texOffs(85, 18).addBox(0.0F,-3.0F,0.0F,12.0F,10.0F,1.0F), PartPose.offsetAndRotation(3.0F,2.0F,3.0F,0.0F,-0.35F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition sand_pharaoh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(92, 18).addBox(-4.5F,-10.0F,-4.5F,9.0F,2.0F,9.0F).texOffs(9, 35).addBox(-4.5F,-13.0F,-4.5F,2.0F,3.0F,2.0F).texOffs(18, 35).addBox(2.5F,-13.0F,-4.5F,2.0F,3.0F,2.0F).texOffs(0, 35).addBox(-1.0F,-14.0F,-4.5F,2.0F,4.0F,2.0F).texOffs(27, 35).addBox(-4.5F,-13.0F,2.5F,2.0F,3.0F,2.0F).texOffs(36, 35).addBox(2.5F,-13.0F,2.5F,2.0F,3.0F,2.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(100, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F).texOffs(0, 0).addBox(-5.0F,10.0F,-3.0F,10.0F,11.0F,6.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(33, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(34, 18).addBox(-6.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(50, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(63, 18).addBox(-1.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 18).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(17, 18).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition frost_queen() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(34, 18).addBox(-4.5F,-10.0F,-4.5F,9.0F,2.0F,9.0F).texOffs(9, 35).addBox(-4.5F,-13.0F,-4.5F,2.0F,3.0F,2.0F).texOffs(18, 35).addBox(2.5F,-13.0F,-4.5F,2.0F,3.0F,2.0F).texOffs(0, 35).addBox(-1.0F,-14.0F,-4.5F,2.0F,4.0F,2.0F).texOffs(27, 35).addBox(-4.5F,-13.0F,2.5F,2.0F,3.0F,2.0F).texOffs(36, 35).addBox(2.5F,-13.0F,2.5F,2.0F,3.0F,2.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(100, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F).texOffs(0, 0).addBox(-5.0F,10.0F,-3.0F,10.0F,11.0F,6.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(33, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(50, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 18).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(17, 18).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(45, 35).addBox(-14.0F,-6.0F,0.0F,14.0F,3.0F,1.0F).texOffs(71, 18).addBox(-12.0F,-3.0F,0.0F,12.0F,10.0F,1.0F), PartPose.offsetAndRotation(-3.0F,2.0F,3.0F,0.0F,0.35F,0.0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(76, 35).addBox(0.0F,-6.0F,0.0F,14.0F,3.0F,1.0F).texOffs(98, 18).addBox(0.0F,-3.0F,0.0F,12.0F,10.0F,1.0F), PartPose.offsetAndRotation(3.0F,2.0F,3.0F,0.0F,-0.35F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition mire_lord() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(18, 35).addBox(-7.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(29, 35).addBox(4.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(0, 35).addBox(-7.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(9, 35).addBox(5.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(103, 18).addBox(-1.0F,-12.0F,-3.0F,2.0F,4.0F,7.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(100, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F).texOffs(34, 18).addBox(-1.0F,1.0F,2.0F,2.0F,9.0F,3.0F).texOffs(0, 0).addBox(-5.0F,10.0F,-3.0F,10.0F,11.0F,6.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(33, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(45, 18).addBox(-6.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(50, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(74, 18).addBox(-1.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 18).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(17, 18).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition stone_titan() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(42, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(93, 19).addBox(-7.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(104, 19).addBox(4.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(75, 19).addBox(-7.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(84, 19).addBox(5.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F), PartPose.offsetAndRotation(0.0F,1.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(75, 0).addBox(-6.0F,0.0F,-2.0F,12.0F,12.0F,4.0F), PartPose.offsetAndRotation(0.0F,1.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F,-2.0F,-2.5F,5.0F,13.0F,5.0F).texOffs(17, 19).addBox(-6.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(-6.0F,3.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(21, 0).addBox(0.0F,-2.0F,-2.5F,5.0F,13.0F,5.0F).texOffs(46, 19).addBox(-1.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(6.0F,3.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(108, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,11.0F,4.0F), PartPose.offsetAndRotation(-2.0F,13.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(0, 19).addBox(-2.0F,0.0F,-2.0F,4.0F,11.0F,4.0F), PartPose.offsetAndRotation(2.0F,13.0F,0.0F,0.0F,0.0F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
    private static LayerDefinition inferno_overlord() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F,-8.0F,-4.0F,8.0F,8.0F,8.0F).texOffs(9, 31).addBox(-7.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(20, 31).addBox(4.0F,-8.0F,-1.0F,3.0F,2.0F,2.0F).texOffs(112, 18).addBox(-7.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F).texOffs(0, 31).addBox(5.0F,-12.0F,-1.0F,2.0F,4.0F,2.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-4.0F,0.0F,-2.0F,8.0F,12.0F,4.0F), PartPose.offsetAndRotation(0.0F,0.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(0, 18).addBox(-6.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(-4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(17, 0).addBox(0.0F,-2.0F,-2.0F,4.0F,13.0F,4.0F).texOffs(29, 18).addBox(-1.0F,-5.0F,-3.5F,7.0F,5.0F,7.0F), PartPose.offsetAndRotation(4.0F,2.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(-2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(109, 0).addBox(-2.0F,0.0F,-2.0F,4.0F,12.0F,4.0F), PartPose.offsetAndRotation(2.0F,12.0F,0.0F,0.0F,0.0F,0.0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(31, 31).addBox(-14.0F,-6.0F,0.0F,14.0F,3.0F,1.0F).texOffs(58, 18).addBox(-12.0F,-3.0F,0.0F,12.0F,10.0F,1.0F), PartPose.offsetAndRotation(-3.0F,2.0F,3.0F,0.0F,0.35F,0.0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(62, 31).addBox(0.0F,-6.0F,0.0F,14.0F,3.0F,1.0F).texOffs(85, 18).addBox(0.0F,-3.0F,0.0F,12.0F,10.0F,1.0F), PartPose.offsetAndRotation(3.0F,2.0F,3.0F,0.0F,-0.35F,0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
