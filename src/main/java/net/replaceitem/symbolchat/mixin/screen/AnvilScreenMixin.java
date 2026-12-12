package net.replaceitem.symbolchat.mixin.screen;

import net.replaceitem.symbolchat.extensions.ScreenAccess;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.replaceitem.symbolchat.SymbolInsertable;
import net.replaceitem.symbolchat.SymbolSuggestable;
import net.replaceitem.symbolchat.extensions.SymbolEditableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> implements SymbolInsertable, SymbolSuggestable.TextFieldWidgetSymbolSuggestable {
    @Shadow private EditBox name;

    public AnvilScreenMixin(AnvilMenu handler, Inventory playerInventory, Component title, Identifier texture) {
        super(handler, playerInventory, title, texture);
    }

    @Inject(method = "subInit", at = @At("RETURN"))
    private void onSubInit(CallbackInfo ci) {
        ((ScreenAccess) this).symbol_chat$addComponents();
        ((SymbolEditableWidget) this.name).symbol_chat$setFontProcessorSupplier(() -> ((ScreenAccess) this).symbol_chat$getFontProcessor());
        ((SymbolEditableWidget) this.name).symbol_chat$setRefreshSuggestions(() -> ((ScreenAccess) this).symbol_chat$refreshSuggestions());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if(((ScreenAccess) this).symbol_chat$handleSuggestorKeyPressed(event)) return true;
        return super.keyPressed(event);
    }

    @Override
    public void symbol_chat$insertSymbol(String symbol) {
        if(this.name.canConsumeInput()) {
            this.name.insertText(symbol);
            this.minecraft.schedule(() -> {
                if(minecraft.gui.screen() == this) this.setFocused(this.name);
            });
        }
    }

    @Override
    public void symbol_chat$focusTextbox() {
        this.minecraft.schedule(() -> {
            if(minecraft.gui.screen() == this) this.setFocused(this.name);
        });
    }

    @Override
    public EditBox symbol_chat$getEditBox() {
        return this.name;
    }
}
