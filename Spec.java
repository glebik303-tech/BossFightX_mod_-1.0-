package com.example.bossrush;

/** Сгенерировано tools/gen.py */
public record Spec(String id, boolean boss, float scale, float width, float height, int health, int damage,
                   String effect, int color1, int color2) {
    public static final Spec[] ALL = {
        new Spec("forest_lurker", false, 1.0F, 0.7F, 1.95F, 30, 4, "POISON", 0x4f6b2f, 0x9cc24a),
        new Spec("sand_stalker", false, 1.0F, 0.7F, 1.95F, 28, 5, "WEAKNESS", 0xd2b072, 0x2fa7a0),
        new Spec("frost_wraith", false, 1.0F, 0.7F, 1.7F, 26, 4, "MOVEMENT_SLOWDOWN", 0xa8d8f0, 0xe8fbff),
        new Spec("swamp_shambler", false, 1.0F, 0.7F, 1.95F, 34, 4, "HUNGER", 0x5d7258, 0x8f7a2c),
        new Spec("jungle_prowler", false, 1.0F, 1.0F, 1.0F, 30, 6, "POISON", 0xc77f2a, 0x2e8b3a),
        new Spec("mountain_golem", false, 1.15F, 0.8F, 2.24F, 44, 6, "MOVEMENT_SLOWDOWN", 0x8a8d91, 0x59d0c8),
        new Spec("plains_tusker", false, 1.0F, 1.0F, 1.0F, 32, 5, "", 0x8b5a3c, 0xefe6cc),
        new Spec("cave_crawler", false, 1.0F, 1.1F, 0.7F, 24, 4, "BLINDNESS", 0x4a3f55, 0xb35ce0),
        new Spec("tide_drowner", false, 1.0F, 0.7F, 1.95F, 30, 5, "DIG_SLOWDOWN", 0x2f7f7a, 0xff8a65),
        new Spec("ember_imp", false, 0.75F, 0.52F, 1.27F, 26, 5, "WITHER", 0xb23a1e, 0xffb02e),
        new Spec("grove_king", true, 1.6F, 1.12F, 3.12F, 200, 8, "POISON", 0x6b4a2b, 0x8fd14f),
        new Spec("sand_pharaoh", true, 1.6F, 1.12F, 3.12F, 220, 9, "WEAKNESS", 0xc9a66b, 0xe8c23a),
        new Spec("frost_queen", true, 1.6F, 1.12F, 3.12F, 210, 8, "MOVEMENT_SLOWDOWN", 0xcfeaff, 0x9ff3ff),
        new Spec("mire_lord", true, 1.6F, 1.12F, 3.12F, 230, 9, "HUNGER", 0x58704a, 0xa6d63a),
        new Spec("stone_titan", true, 1.9F, 1.33F, 3.7F, 280, 11, "MOVEMENT_SLOWDOWN", 0x7d8087, 0x4fe0d0),
        new Spec("inferno_overlord", true, 1.6F, 1.12F, 3.12F, 260, 11, "WITHER", 0x7a1f16, 0xff8c1a)
    };
}
