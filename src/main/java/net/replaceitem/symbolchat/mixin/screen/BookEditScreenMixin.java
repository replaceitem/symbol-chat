package net.replaceitem.symbolchat.mixin.screen;

import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.replaceitem.symbolchat.*;
import net.replaceitem.symbolchat.extensions.MultilineEditBoxExtension;
import net.replaceitem.symbolchat.extensions.ScreenAccess;
import net.replaceitem.symbolchat.extensions.SymbolEditableWidget;
import net.replaceitem.symbolchat.mixin.widget.MultiLinedEditBoxAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BookEditScreen.class)
public abstract class BookEditScreenMixin extends Screen implements SymbolInsertable, SymbolSuggestable.MultilineTextFieldSymbolSuggestable {

    @Shadow private MultiLineEditBox page;

    protected BookEditScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At(value = "HEAD"))
    private void onInit(CallbackInfo ci) {
        ((ScreenAccess) this).symbol_chat$addComponents();
    }

    @Inject(method = "init", at = @At(value = "RETURN"))
    private void afterInit(CallbackInfo ci) {
        ((SymbolEditableWidget) this.page).symbol_chat$setFontProcessorSupplier(() -> ((ScreenAccess) this).symbol_chat$getFontProcessor());
        ((SymbolEditableWidget) this.page).symbol_chat$setRefreshSuggestions(() -> ((ScreenAccess) this).symbol_chat$refreshSuggestions());
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    public void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if(((ScreenAccess) this).handleKeyPressed(event)) cir.setReturnValue(true);
    }

    @Override
    public void symbol_chat$insertSymbol(String symbol) {
        ((MultilineEditBoxExtension) this.page).symbol_chat$insert(symbol);
    }

    @Override
    public void symbol_chat$focusTextbox() {
        this.minecraft.schedule(() -> {
            if(minecraft.gui.screen() == this) this.setFocused(this.page);
        });
    }

    @Override
    public ScreenPosition symbol_chat$getCursorPosition() {
        return ((MultilineEditBoxExtension) this.page).symbol_chat$getCursorPosition();
    }

    @Override
    public MultilineTextField symbol_chat$getMultilineTextField() {
        return ((MultiLinedEditBoxAccessor) this.page).getMultilineTextField();
    }
}