package combo;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ComboScreen extends Screen {
    public ComboScreen() {
        super(Component.literal("Combo Menu"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 50;
        addRenderableWidget(new StringWidget(x, y, 200, 12,
                Component.literal("\u00a7b\u00a7lCOMBO MENU \u00a77(singleplayer)"), font));
        addRenderableWidget(Button.builder(label("Stun Slam", ComboMod.stunSlam), b -> {
            ComboMod.stunSlam = !ComboMod.stunSlam;
            b.setMessage(label("Stun Slam", ComboMod.stunSlam));
        }).bounds(x, y + 20, 200, 20).build());
        addRenderableWidget(Button.builder(label("Lunge Macros", ComboMod.lunge), b -> {
            ComboMod.lunge = !ComboMod.lunge;
            b.setMessage(label("Lunge Macros", ComboMod.lunge));
        }).bounds(x, y + 44, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x, y + 76, 200, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "\u00a7aON" : "\u00a7cOFF"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
