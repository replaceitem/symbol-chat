package net.replaceitem.symbolchat.mixin.screen;


import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.replaceitem.symbolchat.extensions.ScreenAccess;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.replaceitem.symbolchat.SymbolInsertable;
import net.replaceitem.symbolchat.SymbolSuggestable;
import net.replaceitem.symbolchat.extensions.SymbolEditableWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen implements SymbolInsertable, SymbolSuggestable.TextFieldWidgetSymbolSuggestable {
    @Shadow @Final private AbstractSignEditScreen.SignLineEditBox[] signLines;

    protected AbstractSignEditScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At(value = "HEAD"))
    private void onInit(CallbackInfo ci) {
        ((ScreenAccess) this).symbol_chat$addComponents();
    }

    @WrapOperation(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractSignEditScreen$SignLineEditBox;setBordered(Z)V"))
    private void addListeners(AbstractSignEditScreen.SignLineEditBox instance, boolean b, Operation<Void> original) {
        original.call(instance, b); // always invoke original, but run some additional stuff for each line below
        ((SymbolEditableWidget) instance).symbol_chat$setFontProcessorSupplier(() -> ((ScreenAccess) this).symbol_chat$getFontProcessor());
        ((SymbolEditableWidget) instance).symbol_chat$setRefreshSuggestions(() -> ((ScreenAccess) this).symbol_chat$refreshSuggestions());
    }

    @Inject(method = "keyPressed", at = @At(value = "HEAD"), cancellable = true)
    private void onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if(((ScreenAccess) this).symbol_chat$handleSuggestorKeyPressed(event)) cir.setReturnValue(true);
    }
    
    @Override
    public void symbol_chat$insertSymbol(String symbol) {
        if(this.getFocused() instanceof AbstractSignEditScreen.SignLineEditBox signLineEditBox) {
            signLineEditBox.insertText(symbol);
        }
    }

    @Override
    public EditBox symbol_chat$getEditBox() {
        if(this.getFocused() instanceof AbstractSignEditScreen.SignLineEditBox signLineEditBox) return signLineEditBox;
        return this.signLines[0];
    }
}
