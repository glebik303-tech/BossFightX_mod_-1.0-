package com.example.bossrush.client;

import com.example.bossrush.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

/** Пока открыт этот экран, игрок не может ходить, прыгать и крутить камерой. */
public final class CombatScreen extends Screen {
    private Net.State state;
    private MiniGame game;
    private long last, phaseStart;
    private boolean sent;

    CombatScreen() { super(Component.literal("Duel")); }

    void apply(Net.State s) {
        state = s;
        phaseStart = System.currentTimeMillis();
        game = null;
        sent = false;
        if (s.phase() == Net.Phase.GAME) {
            Random r = new Random();
            game = s.boss() ? BossGames.create(s.game(), r, s.round()) : MonsterGames.create(s.game(), r);
        }
        last = System.nanoTime();
    }

    private int panelX() { return (width - MiniGame.W) / 2; }
    private int panelY() { return height - MiniGame.H - 8; } // снизу, чтобы не закрывать монстра

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        if (state == null) return;
        long elapsed = System.currentTimeMillis() - phaseStart;

        // кинематографичные полосы
        g.fill(0, 0, width, 22, 0xFF000000);
        if (state.boss()) {
            String lives = "❤".repeat(state.lives() + 1);
            g.drawCenteredString(font, "Раунд " + state.round() + " / " + state.total() + "   " + lives, width / 2, 7, 0xFFFF6060);
        }

        switch (state.phase()) {
            case INTRO -> banner(g, state.boss() ? "БИТВА С БОССОМ!" : "БОЙ!", 0xFFFFD040);
            case BREAK -> banner(g, "Передышка: " + Math.max(1, 5 - elapsed / 1000), 0xFF80E0FF);
            case FINISH -> {
                if (elapsed < 250) g.fill(0, 0, width, height, (int) (150 - elapsed / 2) << 24 | 0xFFFFFF);
                banner(g, state.style() == 0 ? "✦ МАГИЧЕСКИЙ УДАР ✦" : "✊ СОКРУШИТЕЛЬНЫЙ УДАР ✊",
                        state.style() == 0 ? 0xFFC080FF : 0xFFFFA030);
            }
            case GAME -> {
                if (game == null) return;
                if (!sent) {
                    game.update(dt);
                    if (game.result != null) {
                        Net.send(new Net.Result(game.result, false));
                        sent = true;
                    }
                }
                int x = panelX(), y = panelY();
                int border = state.boss() ? 0xFFD03030 : 0xFF8060D0;
                g.fill(x - 2, y - 2, x + MiniGame.W + 2, y + MiniGame.H + 2, border);
                g.fill(x, y, x + MiniGame.W, y + MiniGame.H, 0xE0101018);
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                game.draw(g, font);
                g.pose().popPose();
                g.drawCenteredString(font, game.title(), width / 2, y - 14, 0xFFFFFFFF);
                g.drawString(font, "ESC — сдаться", 4, height - 10, 0x80FFFFFF);
            }
            default -> { }
        }
    }

    private void banner(GuiGraphics g, String text, int color) {
        g.pose().pushPose();
        g.pose().translate(width / 2f, height - 50, 0);
        g.pose().scale(2, 2, 1);
        g.drawCenteredString(font, text, 0, 0, color);
        g.pose().popPose();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (game != null && !sent) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                Net.send(new Net.Result(false, true));
                sent = true;
            } else {
                game.key(key);
            }
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (game != null && !sent && button == 0) game.click(mx - panelX(), my - panelY());
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
