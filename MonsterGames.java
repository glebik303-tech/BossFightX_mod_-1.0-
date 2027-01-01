package com.example.bossrush.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

/** 5 мини-игр для обычных монстров. */
final class MonsterGames {
    static MiniGame create(int id, Random r) {
        return switch (id) {
            case 0 -> new Timing(r);
            case 1 -> new Arrows(r);
            case 2 -> new Runes(r);
            case 3 -> new Mash();
            default -> new Catch(r);
        };
    }

    /** Останови бегунок в зелёной зоне 3 раза. */
    static final class Timing extends MiniGame {
        private final Random r;
        private float pos, zone, dir = 1;
        private int hits, misses;
        Timing(Random r) { this.r = r; zone = 60 + r.nextInt(100); }
        String title() { return "ПРОБЕЛ, когда бегунок в зелёной зоне"; }
        void update(float dt) {
            time += dt;
            pos += dir * dt * (130 + hits * 35);
            if (pos > 200) { pos = 200; dir = -1; }
            if (pos < 0) { pos = 0; dir = 1; }
            if (time > 20) result = false;
        }
        void key(int key) {
            if (key != GLFW.GLFW_KEY_SPACE) return;
            if (pos >= zone - 2 && pos <= zone + 36) { hits++; zone = 20 + r.nextInt(140); }
            else misses++;
            if (hits == 3) result = true;
            if (misses == 3) result = false;
        }
        void draw(GuiGraphics g, Font font) {
            box(g, 20, 40, 200, 20, 0xFF404050);
            box(g, 20 + zone, 40, 36, 20, 0xFF30C050);
            box(g, 18 + pos, 34, 4, 32, 0xFFFFFFFF);
            g.drawString(font, "Попаданий: " + hits + "/3   Промахов: " + misses + "/3", 20, 80, 0xFFFFFF);
        }
    }

    /** Повтори цепочку стрелок. */
    static final class Arrows extends MiniGame {
        private final int[] seq = new int[8];
        private int index, errors;
        Arrows(Random r) { for (int i = 0; i < seq.length; i++) seq[i] = r.nextInt(4); }
        String title() { return "Нажимай стрелки (или WASD) по порядку"; }
        void update(float dt) { time += dt; if (time > 9) result = false; }
        void key(int key) {
            int d = direction(key);
            if (d < 0) return;
            if (d == seq[index]) { if (++index == seq.length) result = true; }
            else if (++errors == 2) result = false;
            else index = 0;
        }
        void draw(GuiGraphics g, Font font) {
            for (int i = 0; i < seq.length; i++) {
                box(g, 12 + i * 27, 36, 24, 24, i < index ? 0xFF30A050 : i == index ? 0xFF7060C0 : 0xFF404050);
                g.drawCenteredString(font, ARROWS[seq[i]], 24 + i * 27, 44, 0xFFFFFF);
            }
            bar(g, 1 - time / 9, 85, errors > 0 ? 0xFFFF8030 : 0xFF80C0FF);
        }
    }

    /** Кликни руны по номерам. */
    static final class Runes extends MiniGame {
        private final float[][] at = new float[6][2];
        private int next;
        Runes(Random r) {
            int[] cells = new java.util.Random(r.nextLong()).ints(0, 12).distinct().limit(6).toArray();
            for (int i = 0; i < 6; i++) {
                at[i][0] = 20 + (cells[i] % 4) * 55 + r.nextInt(15);
                at[i][1] = 6 + (cells[i] / 4) * 29 + r.nextInt(5);
            }
        }
        String title() { return "Кликни руны по порядку: 1 → 6"; }
        void update(float dt) { time += dt; if (time > 8) result = false; }
        void click(double x, double y) {
            for (int i = next; i < 6; i++) {
                if (x >= at[i][0] && x <= at[i][0] + 22 && y >= at[i][1] && y <= at[i][1] + 22) {
                    if (i != next) result = false;
                    else if (++next == 6) result = true;
                    return;
                }
            }
        }
        void draw(GuiGraphics g, Font font) {
            for (int i = next; i < 6; i++) {
                box(g, at[i][0], at[i][1], 22, 22, 0xFF6040A0);
                box(g, at[i][0] + 2, at[i][1] + 2, 18, 18, 0xFF2A1A48);
                g.drawCenteredString(font, String.valueOf(i + 1), (int) at[i][0] + 11, (int) at[i][1] + 7, 0xC0F0FF);
            }
            bar(g, 1 - time / 8, 97, 0xFF80C0FF);
        }
    }

    /** Быстро жми пробел. */
    static final class Mash extends MiniGame {
        private float power = 0.2f;
        String title() { return "Быстро жми ПРОБЕЛ — заряди удар!"; }
        void update(float dt) {
            time += dt;
            power = Math.max(0, power - dt * 0.28f);
            if (time > 8) result = false;
        }
        void key(int key) {
            if (key == GLFW.GLFW_KEY_SPACE && (power += 0.07f) >= 1) result = true;
        }
        void draw(GuiGraphics g, Font font) {
            box(g, 20, 30, 200, 36, 0xFF303040);
            box(g, 20, 30, 200 * Math.min(1, power), 36, 0xFFFF5020 + ((int) (power * 150) << 8));
            g.drawCenteredString(font, (int) (power * 100) + "%", 120, 44, 0xFFFFFF);
            bar(g, 1 - time / 8, 85, 0xFF80C0FF);
        }
    }

    /** Лови сферы маны. */
    static final class Catch extends MiniGame {
        private final Random r;
        private float basket = 105, x, y;
        private int caught, missed;
        Catch(Random r) { this.r = r; x = 20 + r.nextInt(200); }
        String title() { return "A / D — поймай 6 сфер маны"; }
        void update(float dt) {
            if (down(GLFW.GLFW_KEY_A) || down(GLFW.GLFW_KEY_LEFT)) basket -= 190 * dt;
            if (down(GLFW.GLFW_KEY_D) || down(GLFW.GLFW_KEY_RIGHT)) basket += 190 * dt;
            basket = Math.max(0, Math.min(W - 30, basket));
            y += (70 + caught * 8) * dt;
            if (y >= 88) {
                if (x + 4 >= basket && x + 4 <= basket + 30) caught++; else missed++;
                y = 0;
                x = Math.max(8, Math.min(W - 16, x + r.nextInt(161) - 80));
                if (caught == 6) result = true;
                if (missed == 3) result = false;
            }
        }
        void draw(GuiGraphics g, Font font) {
            box(g, x, y, 8, 8, 0xFF50E0FF);
            box(g, x + 2, y + 2, 4, 4, 0xFFFFFFFF);
            box(g, basket, 92, 30, 7, 0xFFD0A040);
            g.drawString(font, caught + "/6   ✖ " + missed + "/3", 6, 5, 0xFFFFFF);
        }
    }
}
