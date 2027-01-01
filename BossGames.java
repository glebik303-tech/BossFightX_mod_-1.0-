package com.example.bossrush.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** 7 мини-игр только для боссов. С каждым раундом чуть быстрее. */
final class BossGames {
    static MiniGame create(int id, Random r, int round) {
        float speed = 1 + (round - 1) * 0.06f;
        return switch (id) {
            case 0 -> new Dodge(r, speed);
            case 1 -> new Rhythm(r, speed);
            case 2 -> new Memory(r, speed);
            case 3 -> new Wheel(r, speed);
            case 4 -> new Shield(r, speed);
            case 5 -> new Crystals(r, speed);
            default -> new Balance(r, speed);
        };
    }

    /** Уклонение душой от снарядов (WASD). */
    static final class Dodge extends MiniGame {
        private final Random r;
        private final float speed;
        private final List<float[]> shots = new ArrayList<>();
        private float x = 117, y = 49, spawn, hurt;
        private int hp = 3;
        Dodge(Random r, float speed) { this.r = r; this.speed = speed; }
        String title() { return "WASD — продержись 9 секунд!"; }
        void update(float dt) {
            time += dt; spawn -= dt; hurt -= dt;
            float v = 95 * dt;
            if (down(GLFW.GLFW_KEY_W) || down(GLFW.GLFW_KEY_UP)) y -= v;
            if (down(GLFW.GLFW_KEY_S) || down(GLFW.GLFW_KEY_DOWN)) y += v;
            if (down(GLFW.GLFW_KEY_A) || down(GLFW.GLFW_KEY_LEFT)) x -= v;
            if (down(GLFW.GLFW_KEY_D) || down(GLFW.GLFW_KEY_RIGHT)) x += v;
            x = Math.max(0, Math.min(W - 6, x));
            y = Math.max(0, Math.min(H - 6, y));
            if (spawn <= 0) {
                spawn = 0.22f / speed;
                boolean side = r.nextBoolean(), far = r.nextBoolean();
                float sx = side ? (far ? W : -6) : r.nextInt(W), sy = side ? r.nextInt(H) : (far ? H : -6);
                float dx = x - sx, dy = y - sy, len = (float) Math.max(1, Math.hypot(dx, dy));
                shots.add(new float[]{sx, sy, dx / len * 75 * speed, dy / len * 75 * speed, 0});
            }
            for (float[] s : shots) {
                s[0] += s[2] * dt; s[1] += s[3] * dt; s[4] += dt;
                if (hurt <= 0 && Math.abs(s[0] - x) < 5 && Math.abs(s[1] - y) < 5) { hp--; hurt = 1; }
            }
            shots.removeIf(s -> s[4] > 5);
            if (hp <= 0) result = false;
            else if (time >= 9) result = true;
        }
        void draw(GuiGraphics g, Font font) {
            for (float[] s : shots) {
                if (s[0] >= 0 && s[0] <= W - 6 && s[1] >= 0 && s[1] <= H - 6) {
                    box(g, s[0], s[1], 6, 6, 0xFFFF7020);
                    box(g, s[0] + 2, s[1] + 2, 2, 2, 0xFFFFFF80);
                }
            }
            if (hurt <= 0 || (int) (hurt * 10) % 2 == 0) box(g, x, y, 6, 6, 0xFF40E0FF);
            g.drawString(font, "❤".repeat(Math.max(0, hp)) + "  " + (int) Math.ceil(9 - time) + "с", 4, 4, 0xFF6060);
        }
    }

    /** Ритм: D F J K. */
    static final class Rhythm extends MiniGame {
        private static final int[] KEYS = {GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_F, GLFW.GLFW_KEY_J, GLFW.GLFW_KEY_K};
        private final List<float[]> notes = new ArrayList<>(); // дорожка, y
        private final float speed;
        private int hits, misses;
        Rhythm(Random r, float speed) {
            this.speed = speed;
            for (int i = 0; i < 16; i++) notes.add(new float[]{r.nextInt(4), -i * 34});
        }
        String title() { return "D F J K — бей ноты на линии!"; }
        void update(float dt) {
            notes.forEach(n -> n[1] += 70 * speed * dt);
            int before = notes.size();
            notes.removeIf(n -> n[1] > 98);
            misses += before - notes.size();
            check();
        }
        private void check() {
            if (misses >= 5) result = false;
            else if (notes.isEmpty()) result = true;
        }
        void key(int key) {
            for (int lane = 0; lane < 4; lane++) {
                if (key != KEYS[lane]) continue;
                int l = lane;
                float[] best = notes.stream().filter(n -> n[0] == l && Math.abs(n[1] - 84) < 13).findFirst().orElse(null);
                if (best != null) { notes.remove(best); hits++; } else misses++;
                check();
            }
        }
        void draw(GuiGraphics g, Font font) {
            String[] names = {"D", "F", "J", "K"};
            int[] colors = {0xFFFF5060, 0xFF50D060, 0xFF50A0FF, 0xFFE0C040};
            for (int l = 0; l < 4; l++) {
                int x = 60 + l * 30;
                box(g, x, 0, 28, H, 0xFF202030);
                box(g, x, 84, 28, 9, down(KEYS[l]) ? 0xFFFFFFFF : 0xFF606070);
                g.drawCenteredString(font, names[l], x + 14, 95, 0xFFFFFF);
            }
            for (float[] n : notes) if (n[1] >= 0) box(g, 62 + (int) n[0] * 30, n[1], 24, 8, colors[(int) n[0]]);
            g.drawString(font, "✔ " + hits, 8, 8, 0x60FF80);
            g.drawString(font, "✖ " + misses + "/5", 190, 8, 0xFF6060);
        }
    }

    /** Память: повтори вспышки. */
    static final class Memory extends MiniGame {
        private final int[] seq = new int[5];
        private final float step;
        private int index, flash = -1;
        private float flashTime;
        Memory(Random r, float speed) {
            step = 0.6f / speed;
            for (int i = 0; i < seq.length; i++) seq[i] = r.nextInt(4);
        }
        private boolean showing() { return time < step * seq.length + 0.5f; }
        String title() { return showing() ? "Запоминай..." : "Повтори! (мышь или WASD)"; }
        void update(float dt) {
            time += dt; flashTime -= dt;
            if (time > step * seq.length + 9) result = false;
        }
        private void press(int pad) {
            if (showing() || result != null) return;
            flash = pad; flashTime = 0.2f;
            if (pad != seq[index]) result = false;
            else if (++index == seq.length) result = true;
        }
        void key(int key) { int d = direction(key); if (d >= 0) press(d); }
        private static final int[][] PADS = {{96, 4}, {150, 38}, {96, 70}, {42, 38}};
        void click(double x, double y) {
            for (int i = 0; i < 4; i++)
                if (x >= PADS[i][0] && x < PADS[i][0] + 48 && y >= PADS[i][1] && y < PADS[i][1] + 30) press(i);
        }
        void draw(GuiGraphics g, Font font) {
            int lit = flashTime > 0 ? flash : -1;
            if (showing()) {
                float t = time - 0.4f;
                int i = (int) (t / step);
                if (t >= 0 && i < seq.length && t % step < step * 0.7f) lit = seq[i];
            }
            int[] dim = {0xFF601820, 0xFF185028, 0xFF183060, 0xFF605018};
            int[] bright = {0xFFFF5060, 0xFF50FF80, 0xFF60B0FF, 0xFFFFE050};
            for (int i = 0; i < 4; i++) {
                box(g, PADS[i][0], PADS[i][1], 48, 30, i == lit ? bright[i] : dim[i]);
                g.drawCenteredString(font, ARROWS[i], PADS[i][0] + 24, PADS[i][1] + 11, 0xFFFFFF);
            }
            g.drawString(font, index + "/" + seq.length, 6, 6, 0xFFFFFF);
        }
    }

    /** Колесо судьбы: пробел, когда стрелка в золотом секторе. */
    static final class Wheel extends MiniGame {
        private final Random r;
        private final float speed;
        private float angle, target = 180;
        private int hits, misses, dir = 1;
        Wheel(Random r, float speed) { this.r = r; this.speed = speed; }
        String title() { return "ПРОБЕЛ в золотом секторе (4 раза)"; }
        void update(float dt) {
            time += dt;
            angle = (angle + dir * dt * (160 + hits * 30) * speed + 360) % 360;
            if (time > 18) result = false;
        }
        void key(int key) {
            if (key != GLFW.GLFW_KEY_SPACE) return;
            float diff = Math.abs((angle - target + 540) % 360 - 180);
            if (diff < 24) { hits++; dir = -dir; target = (target + 100 + r.nextInt(160)) % 360; }
            else misses++;
            if (hits == 4) result = true;
            if (misses == 3) result = false;
        }
        private void dot(GuiGraphics g, float deg, float radius, int size, int color) {
            double a = Math.toRadians(deg);
            box(g, 120 + (float) Math.cos(a) * radius - size / 2f, 52 + (float) Math.sin(a) * radius - size / 2f, size, size, color);
        }
        void draw(GuiGraphics g, Font font) {
            for (int a = 0; a < 360; a += 6) dot(g, a, 44, 4, 0xFF505060);
            for (int a = -22; a <= 22; a += 4) dot(g, target + a, 44, 7, 0xFFFFD030);
            for (int d = 4; d < 44; d += 3) dot(g, angle, d, 3, 0xFFFFFFFF);
            g.drawString(font, "✔ " + hits + "/4", 8, 8, 0x60FF80);
            g.drawString(font, "✖ " + misses + "/3", 196, 8, 0xFF6060);
        }
    }

    /** Щит: поверни щит в сторону летящей сферы. */
    static final class Shield extends MiniGame {
        private final Random r;
        private final float speed;
        private int side, from, blocked, missed;
        private float dist = 100;
        Shield(Random r, float speed) { this.r = r; this.speed = speed; from = r.nextInt(4); }
        String title() { return "WASD — поворачивай щит! (10 сфер)"; }
        void update(float dt) {
            dist -= 85 * speed * dt * (1 + blocked * 0.05f);
            if (dist <= 16) {
                if (side == from) blocked++; else missed++;
                from = r.nextInt(4);
                dist = 100;
                if (missed == 3) result = false;
                else if (blocked + missed == 10) result = true;
            }
        }
        void key(int key) { int d = direction(key); if (d >= 0) side = d; }
        void draw(GuiGraphics g, Font font) {
            int[][] v = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            box(g, 114, 46, 12, 12, 0xFF40C0FF);
            boolean vertical = side % 2 == 0;
            box(g, 120 + v[side][0] * 13 - (vertical ? 12 : 2), 52 + v[side][1] * 13 - (vertical ? 2 : 12),
                    vertical ? 24 : 4, vertical ? 4 : 24, 0xFFFFD040);
            // по вертикали путь короче, чтобы сфера не выходила за панель
            float k = from % 2 == 0 ? 0.33f : 1f, d = 16 + (dist - 16) * k;
            box(g, 115 + v[from][0] * d, 47 + v[from][1] * d, 10, 10, 0xFFFF40A0);
            g.drawString(font, "✔ " + blocked, 8, 8, 0x60FF80);
            g.drawString(font, "✖ " + missed + "/3", 196, 8, 0xFF6060);
        }
    }

    /** Разбивай кристаллы, не трогай проклятые. */
    static final class Crystals extends MiniGame {
        private final Random r;
        private final float life;
        private float x, y, left;
        private boolean cursed;
        private int hits, misses;
        Crystals(Random r, float speed) { this.r = r; this.life = 1.15f / speed; next(); }
        private void next() {
            x = 20 + r.nextInt(190); y = 16 + r.nextInt(66);
            cursed = r.nextInt(4) == 0;
            left = life;
        }
        String title() { return "Разбей 8 голубых кристаллов, красные не трогай!"; }
        private void check() {
            if (hits == 8) result = true;
            else if (misses == 3) result = false;
        }
        void update(float dt) {
            if ((left -= dt) <= 0) { if (!cursed) misses++; next(); check(); }
        }
        void click(double mx, double my) {
            if (mx >= x && mx <= x + 18 && my >= y && my <= y + 18) {
                if (cursed) misses++; else hits++;
                next(); check();
            }
        }
        void draw(GuiGraphics g, Font font) {
            int c = cursed ? 0xFFFF3040 : 0xFF50D0FF;
            box(g, x + 6, y, 6, 18, c);
            box(g, x + 3, y + 3, 12, 12, c);
            box(g, x, y + 6, 18, 6, c);
            box(g, x + 6, y + 6, 6, 6, 0xFFFFFFFF);
            g.drawString(font, "✔ " + hits + "/8   ✖ " + misses + "/3", 6, 4, 0xFFFFFF);
        }
    }

    /** Равновесие: держи ауру внутри движущейся зоны. */
    static final class Balance extends MiniGame {
        private final float speed, offset;
        private float pos = 60, vel, zone = 100, charge = 0.35f;
        Balance(Random r, float speed) { this.speed = speed; this.offset = r.nextFloat() * 6; }
        String title() { return "Держи ПРОБЕЛ: белый курсор внутри зоны"; }
        void update(float dt) {
            time += dt;
            zone = 95 + (float) (Math.sin(time * 1.3 * speed + offset) * 60 + Math.sin(time * 2.9 + offset) * 25);
            vel += (down(GLFW.GLFW_KEY_SPACE) ? 320 : -320) * dt;
            pos += vel * dt;
            if (pos < 0) { pos = 0; vel = 0; }
            if (pos > 216) { pos = 216; vel = 0; }
            boolean inside = pos >= zone - 4 && pos <= zone + 46;
            charge += (inside ? 0.18f : -0.12f) * dt;
            if (charge >= 1) result = true;
            if (charge <= 0 || time > 18) result = false;
        }
        void draw(GuiGraphics g, Font font) {
            box(g, 10, 36, 220, 26, 0xFF303040);
            box(g, 10 + zone, 36, 50, 26, 0xFF8040C0);
            box(g, 10 + pos, 32, 5, 34, 0xFFFFFFFF);
            bar(g, charge, 82, 0xFF60FF90);
            g.drawCenteredString(font, "Заряд " + (int) (Math.max(0, charge) * 100) + "%", 120, 10, 0xFFFFFF);
        }
    }
}
