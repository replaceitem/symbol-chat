package net.replaceitem.symbolchat;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.replaceitem.symbolchat.mixin.MultilineTextFieldAccessor;
import net.replaceitem.symbolchat.mixin.widget.EditBoxAccessor;
import org.jspecify.annotations.Nullable;

import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface SymbolSuggestable {
    ScreenPosition symbol_chat$getCursorPosition();
    @Nullable
    String getSuggestionTerm();
    void replaceSuggestion(String symbol);
    
    default boolean symbol_chat$suggestionsDisabled() {
        return false;
    }
    
    interface TextFieldWidgetSymbolSuggestable extends SymbolSuggestable {
        default ScreenPosition symbol_chat$getCursorPosition() {
            EditBox chatField = symbol_chat$getEditBox();
            int x = chatField.getX() + chatField.getScreenX(chatField.getCursorPosition())-chatField.getScreenX(((EditBoxAccessor) chatField).getDisplayPos());
            x = Math.clamp(x, 0, chatField.getScreenX(0) + chatField.getInnerWidth());
            return new ScreenPosition(x, chatField.getY());
        }

        default @Nullable String getSuggestionTerm() {
            if(symbol_chat$suggestionsDisabled()) return null;
            EditBox chatField = symbol_chat$getEditBox();
            if(((EditBoxAccessor) chatField).getCursorPos() != ((EditBoxAccessor) chatField).getHighlightPos()) return null;
            MatchResult suggestionArea = getSuggestionArea(chatField);
            if(suggestionArea == null) return null;
            return getSuggestionSearch(suggestionArea);
        }
        
        default void replaceSuggestion(String symbol) {
            EditBox editBox = this.symbol_chat$getEditBox();
            MatchResult suggestionArea = getSuggestionArea(editBox);
            if(suggestionArea == null) return;
            editBox.setCursorPosition(suggestionArea.start());
            editBox.setHighlightPos(suggestionArea.end());

            editBox.insertText(symbol);
        }

        @Nullable
        static MatchResult getSuggestionArea(EditBox textFieldWidget) {
            return SymbolSuggestable.getSuggestionArea(textFieldWidget.getValue(), textFieldWidget.getCursorPosition());
        }

        EditBox symbol_chat$getEditBox();
    }

    interface MultilineTextFieldSymbolSuggestable extends SymbolSuggestable {
        default @Nullable String getSuggestionTerm() {
            if(symbol_chat$suggestionsDisabled()) return null;
            if(this.symbol_chat$getMultilineTextField().hasSelection()) return null;
            int cursor = this.symbol_chat$getMultilineTextField().cursor();
            String string = this.symbol_chat$getMultilineTextField().value();
            MatchResult suggestionArea = SymbolSuggestable.getSuggestionArea(string, cursor);
            if(suggestionArea == null) return null;
            return getSuggestionSearch(suggestionArea);
        }

        default void replaceSuggestion(String symbol) {
            if(this.symbol_chat$getMultilineTextField().hasSelection()) return;
            int cursor = this.symbol_chat$getMultilineTextField().cursor();
            String string = this.symbol_chat$getMultilineTextField().value();
            MatchResult suggestionArea = SymbolSuggestable.getSuggestionArea(string, cursor);
            if(suggestionArea == null) return;

            this.symbol_chat$getMultilineTextField().seekCursor(Whence.ABSOLUTE, suggestionArea.start());
            ((MultilineTextFieldAccessor) this.symbol_chat$getMultilineTextField()).setSelectCursor(suggestionArea.end());
            this.symbol_chat$getMultilineTextField().insertText(symbol);
        }

        MultilineTextField symbol_chat$getMultilineTextField();
    }

    Pattern SUGGESTION_PATTERN = Pattern.compile("(?<=\\s|^):(\\S+)$", Pattern.MULTILINE);
    Pattern SEPERATION_PATTERN = Pattern.compile("[_\\-,.+ ]");

    @Nullable
    static MatchResult getSuggestionArea(String text, int cursor) {
        Matcher matcher = SUGGESTION_PATTERN.matcher(text).region(0, cursor);
        if(!matcher.find()) return null;
        return matcher.toMatchResult();
    }

    static String getSuggestionSearch(MatchResult result) {
        return SEPERATION_PATTERN.matcher(result.group(1)).replaceAll(" ");
    }
}
