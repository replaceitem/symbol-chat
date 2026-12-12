package net.replaceitem.symbolchat.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScaledWidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.replaceitem.symbolchat.SymbolChat;
import org.jspecify.annotations.Nullable;

public class FlatIconButtonWidget extends Button {
    private boolean outlined = false;

    private final @Nullable ScaledWidgetSprites sprite;

    public FlatIconButtonWidget(int width, int height, Component message, @Nullable ScaledWidgetSprites sprite, PressAction pressAction, Button.CreateNarration narrationSupplier) {
        super(0, 0, width, height, message, pressAction, narrationSupplier);
        this.sprite = sprite;
    }

    protected int getBackgroundColor() {
        return this.isHovered() ? SymbolChat.getConfig().buttonActiveColor.get() : SymbolChat.getConfig().buttonColor.get();
    }

    public void setOutlined(boolean outlined) {
        this.outlined = outlined;
    }

    public boolean isOutlined() {
        return outlined;
    }

    public void drawOutline(GuiGraphicsExtractor drawContext, int color) {
        int alphaColor = ARGB.color((int) (this.alpha*255), color);
        drawContext.horizontalLine(this.getX()-1, this.getX()+width, this.getY()-1, alphaColor);
        drawContext.verticalLine(this.getX()-1, this.getY()-1, this.getY()+height, alphaColor);
        drawContext.horizontalLine(this.getX()-1, this.getX()+width, this.getY()+height, alphaColor);
        drawContext.verticalLine(this.getX()+width, this.getY()-1, this.getY()+height, alphaColor);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), ARGB.multiply(getBackgroundColor(), ARGB.white(alpha)));
        if(outlined) drawOutline(graphics, 0xFFFFFFFF);
        int textColor = this.isHovered() ? SymbolChat.getConfig().buttonTextHoverColor.get() : SymbolChat.getConfig().buttonTextColor.get();
        if(this.sprite != null) {
            int x = getX() + getWidth() / 2 - sprite.width() / 2;
            int y = getY() + getHeight() / 2 - sprite.height() / 2;
            Identifier texture = this.sprite.sprites().get(isActive(), isHighlighted());
            graphics.blitSprite(GuiPipeline.TEXTURED, texture, x, y, this.width, this.height, ARGB.color((int) (this.alpha * 255), textColor));
        } else {
            this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        }
    }

    public interface PressAction extends Button.OnPress {
        void onPress(FlatIconButtonWidget button);
        @Override
        default void onPress(Button button) {
            if(button instanceof FlatIconButtonWidget flatIconButtonWidget) this.onPress(flatIconButtonWidget);
        }
    }
}
