package storm;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;
import java.util.List;
import java.util.Random;

public class ClickGui extends Screen {
    private static final Identifier BG = Identifier.of("stormdlc", "background");
    private int imgW, imgH;
    
    public ClickGui() { super(Text.literal("stormDLC")); }

    @Override
    protected void init() {
        var file = FabricLoader.getInstance().getConfigDir().resolve("stormdlc/background.png");
        try {
            Files.createDirectories(file.getParent());
            if (imgW == 0 && Files.exists(file)) try (var in = Files.newInputStream(file)) {
                NativeImage img = NativeImage.read(in);
                imgW = img.getWidth();
                imgH = img.getHeight();
                client.getTextureManager().registerTexture(BG, new NativeImageBackedTexture(img));
            }
        } catch (Exception e) { imgW = 0; }
    }

    private static String cat = "Visual";
    private static Storm.Mod sel;
    private static final String[] CATS = {"Visual", "HUD", "Utility"};
    private int scroll;

    private int px() { return width / 2 - 195; }
    private int py() { return height / 2 - 110; }

    private List<Storm.Mod> mods() {
        return Storm.MODS.values().stream().filter(m -> m.cat.equals(cat)).toList();
    }

    private void row(DrawContext c, int x, int y, int w, String a, String b, boolean active, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 17;
        Hud.box(c, x, y, w, 17, active ? Storm.color(y / 20, 110) : hover ? 0x40FFFFFF : 0x1CFFFFFF);
        c.drawTextWithShadow(textRenderer, a, x + 7, y + 5, -1);
        c.drawTextWithShadow(textRenderer, b, x + w - 6 - textRenderer.getWidth(b), y + 5, 0xFFFFD0E6);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90100810);
        if (imgW > 0) {
            int h = height - 20, w = h * imgW / imgH;
            c.drawTexture(RenderLayer::getGuiTextured, BG, width - w - 10, 20, 0, 0, w, h, w, h);
        } else if (Storm.val("ClickGUI", "Lightning") == 0) lightning(c);
        int x = px(), y = py();
        c.drawCenteredTextWithShadow(textRenderer, "разработано h9lamage & trilew", width / 2, y - 14, Storm.color(3, 255));
        Hud.box(c, x, y, 390, 230, 0xD0241620);
        c.drawTextWithShadow(textRenderer, "✦ stormDLC", x + 10, y + 10, Storm.color(0, 255));
        for (int i = 0; i < CATS.length; i++) row(c, x + 6, y + 30 + i * 20, 80, CATS[i], "", CATS[i].equals(cat), mx, my);
        var list = mods();
        for (int i = scroll; i < Math.min(list.size(), scroll + 11); i++) {
            var m = list.get(i);
            row(c, x + 92, y + 6 + (i - scroll) * 20, 136, m.name, m.on ? "●" : "○", m.on, mx, my);
        }
        if (sel == null) {
            c.drawTextWithShadow(textRenderer, "ПКМ — настройки", x + 242, y + 10, 0xFFB090A0);
            return;
        }
        c.drawTextWithShadow(textRenderer, sel.name, x + 240, y + 10, Storm.color(1, 255));
        for (int i = 0; i < sel.opts.size(); i++) {
            var o = sel.opts.get(i);
            row(c, x + 234, y + 26 + i * 20, 150, o.name, o.text(), false, mx, my);
        }
    }

    private boolean in(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 17;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = px(), y = py(), dir = button == 1 ? -1 : 1;
        for (int i = 0; i < CATS.length; i++)
            if (in(mx, my, x + 6, y + 30 + i * 20, 80)) { cat = CATS[i]; scroll = 0; sel = null; return true; }
        var list = mods();
        for (int i = scroll; i < Math.min(list.size(), scroll + 11); i++) {
            if (!in(mx, my, x + 92, y + 6 + (i - scroll) * 20, 136)) continue;
            if (button == 1) sel = list.get(i);
            else list.get(i).on = !list.get(i).on;
            Storm.save();
            return true;
        }
        if (sel != null)
            for (int i = 0; i < sel.opts.size(); i++)
                if (in(mx, my, x + 234, y + 26 + i * 20, 150)) { sel.opts.get(i).change(dir); Storm.save(); return true; }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, Math.min(mods().size() - 11, scroll - (int) Math.signum(v)));
        return true;
    }

    private void lightning(DrawContext c) {
        Random r = new Random(System.currentTimeMillis() / 130);
        for (int bolt = 0; bolt < 4; bolt++) {
            int x = r.nextInt(Math.max(1, width));
            for (int y = 0; y < height; y += 3) {
                x += r.nextInt(9) - 4;
                c.fill(x - 2, y, x + 3, y + 3, Storm.color(0, 30));
                c.fill(x, y, x + 1, y + 3, Storm.color(2, 150));
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }
}
