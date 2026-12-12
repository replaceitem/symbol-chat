package net.replaceitem.symbolchat.mixin.widget;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.gui.components.EditBox;
import net.replaceitem.symbolchat.extensions.SymbolEditableWidget;
import net.replaceitem.symbolchat.resource.FontProcessor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiFunction;
import java.util.function.Supplier;

@Mixin(EditBox.class)
public class EditBoxMixin implements SymbolEditableWidget {

    @Shadow private int cursorPos;
    @Shadow private int highlightPos;
    @Shadow private String value;
    @Unique @Nullable private Supplier<FontProcessor> fontProcessorSupplier;
    @Unique @Nullable private BiFunction<String, @Nullable String, Boolean> convertFontsPredicate;
    @Unique @Nullable
    private Runnable refreshSuggestions;

    // acting as a local variable between the two injection points beforeWrite and modifySelectionStart
    @Unique private boolean lastReverseDirection;

    @Inject(method = "insertText", at = @At(value = "HEAD"))
    private void beforeInsertText(String text, CallbackInfo ci, @Local(argsOnly = true, name = "input") LocalRef<String> textRef) {
        this.lastReverseDirection = false;
        if (convertFontsPredicate == null || convertFontsPredicate.apply(this.value, text)) {
            FontProcessor fontProcessor = fontProcessorSupplier == null ? null : fontProcessorSupplier.get();
            if (fontProcessor != null) {
                textRef.set(fontProcessor.convertString(text));
                this.lastReverseDirection = fontProcessor.isReverseDirection();
            }
        }
    }

    @ModifyArg(method = "insertText", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setCursorPosition(I)V"))
    private int modifyCursorPosition(int cursor) {
        if (this.lastReverseDirection) {
            return Math.min(this.cursorPos, this.highlightPos);
        }
        return cursor;
    }

    @Inject(method = "setHighlightPos", at = @At("RETURN"))
    private void afterSetHighlightPos(int pos, CallbackInfo ci) {
        if (this.refreshSuggestions != null) {
            this.refreshSuggestions.run();
        }
    }

    @Override
    public void symbol_chat$setFontProcessorSupplier(@Nullable Supplier<FontProcessor> fontProcessorSupplier) {
        this.fontProcessorSupplier = fontProcessorSupplier;
    }

    @Override
    public void symbol_chat$setConvertFontsPredicate(@Nullable BiFunction<String, @Nullable String, Boolean> convertFontsPredicate) {
        this.convertFontsPredicate = convertFontsPredicate;
    }

    @Override
    public void symbol_chat$setRefreshSuggestions(@Nullable Runnable refreshSuggestions) {
        this.refreshSuggestions = refreshSuggestions;
    }
}
