package com.rejectedpixels.metallurgistscodex;

/** Translation keys shared by the book screen and the language datagen. */
public final class ModLang {

    private ModLang() {}

    private static final String GUI = "gui." + MetallurgistsCodex.MOD_ID + ".";

    public static final String TITLE = GUI + "title";
    public static final String SEARCH = GUI + "search";
    public static final String COUNT = GUI + "count";
    public static final String EMPTY = GUI + "empty";
    public static final String NO_MATCH = GUI + "no_match";
    public static final String MADE_FROM = GUI + "made_from";
    public static final String NONE = GUI + "none";
    public static final String TRAITS = GUI + "traits";
    public static final String NO_PARTS = GUI + "no_parts";

    /** Indexed by Hephaestus Tools part slot: 0 = head, 1 = handle, 2 = binding. */
    public static final String[] PARTS = {GUI + "part.head", GUI + "part.handle", GUI + "part.binding"};
}
