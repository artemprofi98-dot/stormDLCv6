package storm;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import java.util.Random;

public class Menu extends Screen {
    private static final String[] ITEMS = {"Одиночная игра", "Сетевая игра", "Настройки", "Выйти из игры"};

    public Menu() { super(Text.literal("stormDLC")); }

    private int bx() { return width * 3 / 4 - 80; }
    private int by(int i) { return height / 2 - 30 + i * 26; }

    private boolean over(double mx, double my, int i) {
        return mx >= bx() && mx < bx() + 160 && my >= by(i) && my < by(i) + 22;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        float px = (mx - width / 2f) / width, py = (my - height / 2f) / height;
        long now = System.currentTimeMillis();
        c.fillGradient(0, 0, width, height, 0xFF0A060C, 0xFF160C18);
        c.fillGradient(0, height / 3, width, height, 0, Storm.color(0, 70));
        Random r = new Random(7);
        for (int i = 0; i < 120; i++) {
            int depth = 1 + i % 3;
            int x = Math.floorMod((int) (r.nextInt(2000) - px * depth * 18), width);
            int y = Math.floorMod((int) (r.nextInt(2000) + now / (90 / depth) - py * depth * 18), height);
            c.fill(x, y, x + (depth == 3 ? 2 : 1), y + (depth == 3 ? 2 : 1), Storm.color(i, 50 * depth));
        }
        var m = c.getMatrices();
        float size = Math.min(width, height) / 220f;
        m.push();
        m.translate(width / 4f - px * 20, height / 2f - py * 14 + (float) Math.sin(now / 700.0) * 4, 0);
        m.scale(size, size, 1);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(now % 18000 / 50f));
        for (int arm = 0; arm < 6; arm++) {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(60));
            c.fill(-4, -66, 4, 0, Storm.color(arm, 40));
            c.fill(-1, -64, 1, 0, Storm.color(arm, 255));
            for (int b = 0; b < 2; b++)
                for (int side = -1; side <= 1; side += 2) {
                    m.push();
                    m.translate(0, -28 - b * 20, 0);
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 48));
                    c.fill(-1, -18 + b * 4, 1, 0, Storm.color(arm + b, 255));
                    m.pop();
                }
        }
        m.pop();
        m.push();
        m.translate(-px * 8, -py * 6, 0);
        m.push();
        m.translate(width * 3 / 4f, height / 2f - 70, 0);
        m.scale(2.5f, 2.5f, 1);
        c.drawCenteredTextWithShadow(textRenderer, "stormDLC", 0, 0, Storm.color(0, 255));
        m.pop();
        for (int i = 0; i < ITEMS.length; i++) {
            Hud.box(c, bx(), by(i), 160, 22, over(mx, my, i) ? Storm.color(i, 130) : 0x80201420);
            c.drawCenteredTextWithShadow(textRenderer, ITEMS[i], bx() + 80, by(i) + 7, -1);
        }
        m.pop();
        c.drawTextWithShadow(textRenderer, "разработано h9lamage & trilew", 6, height - 14, Storm.color(3, 255));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < ITEMS.length; i++) {
            if (!over(mx, my, i)) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                default -> client.scheduleStop();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
