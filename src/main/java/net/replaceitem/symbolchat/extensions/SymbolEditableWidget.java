package net.replaceitem.symbolchat.extensions;

import net.replaceitem.symbolchat.resource.FontProcessor;
import org.jspecify.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;

public interface SymbolEditableWidget {
    void symbol_chat$setFontProcessorSupplier(@Nullable Supplier<FontProcessor> fontProcessorSupplier);

    void symbol_chat$setConvertFontsPredicate(@Nullable BiFunction<String, @Nullable String, Boolean> convertFontsPredicate);

    void symbol_chat$setRefreshSuggestions(@Nullable Runnable refreshSuggestions);
}
