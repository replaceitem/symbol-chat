package net.replaceitem.symbolchat;

public interface SymbolInsertable {
    void symbol_chat$insertSymbol(String symbol);
    default void symbol_chat$focusTextbox() {}
}
