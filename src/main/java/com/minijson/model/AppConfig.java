package com.minijson.model;

import java.util.List;
import java.util.Objects;

/** Immutable application settings with validated theme and font size. */
public final class AppConfig {
    private final String theme;
    private final int fontSize;
    private final boolean autoSave;
    private final List<String> recentFiles;

    public AppConfig(String theme, int fontSize, boolean autoSave, List<String> recentFiles) {
        this.theme = Objects.requireNonNull(theme, "theme must not be null");
        if (theme.isBlank()) {
            throw new IllegalArgumentException("theme must not be blank");
        }
        if (fontSize < 1 || fontSize > 200) {
            throw new IllegalArgumentException("fontSize must be between 1 and 200");
        }
        this.fontSize = fontSize;
        this.autoSave = autoSave;
        this.recentFiles = List.copyOf(
                Objects.requireNonNull(recentFiles, "recentFiles must not be null"));
    }

    public String getTheme() {
        return theme;
    }

    public int getFontSize() {
        return fontSize;
    }

    public boolean isAutoSave() {
        return autoSave;
    }

    public List<String> getRecentFiles() {
        return recentFiles;
    }

    /** Creates the documented light-theme defaults. */
    public static AppConfig defaultConfig() {
        return new AppConfig("light", 14, true, List.of());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof AppConfig that)) return false;
        return fontSize == that.fontSize
                && autoSave == that.autoSave
                && theme.equals(that.theme)
                && recentFiles.equals(that.recentFiles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(theme, fontSize, autoSave, recentFiles);
    }

    @Override
    public String toString() {
        return "AppConfig{theme='" + theme + "', fontSize=" + fontSize
                + ", autoSave=" + autoSave + ", recentFiles=" + recentFiles + "}";
    }
}
