package net.replaceitem.symbolchat.extensions;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.replaceitem.symbolchat.resource.FontProcessor;

public interface ScreenAccess {
    void symbol_chat$addComponents();
    FontProcessor symbol_chat$getFontProcessor();
    void symbol_chat$refreshSuggestions();
    boolean symbol_chat$handleSuggestorKeyPressed(KeyEvent input);
    boolean symbol_chat$handlePanelKeyPressed(KeyEvent input);
    boolean symbol_chat$handlePanelCharTyped(CharacterEvent input);
    
    default boolean handleKeyPressed(KeyEvent input) {
        if(symbol_chat$handleSuggestorKeyPressed(input)) return true;
        return symbol_chat$handlePanelKeyPressed(input);
    }
}
