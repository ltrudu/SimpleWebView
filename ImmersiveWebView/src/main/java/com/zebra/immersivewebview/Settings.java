package com.zebra.immersivewebview;

public class Settings {
    public String URL = null;
    public Integer TextZoom = null;
    public String SourceURLOverrideSearch = null;
    public String SourceURLOverrideReplace = null;

    @Override
    public String toString() {
        return "Settings{" + "\n" +
                "URL='" + (URL != null ? URL : " Value is null") + '\'' + "\n" +
                ", TextZoom=" + (TextZoom != null ? TextZoom : " Value is null")+ "\n" +
                ", SourceURLOverrideSearch='" + (SourceURLOverrideSearch != null ? SourceURLOverrideSearch : " Value is null")+ '\'' + "\n" +
                ", SourceURLOverrideReplace='" + (SourceURLOverrideReplace != null ? SourceURLOverrideReplace : " Value is null") + '\'' + "\n" +
                '}';
    }
}
