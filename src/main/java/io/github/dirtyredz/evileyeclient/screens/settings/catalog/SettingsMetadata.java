package io.github.dirtyredz.evileyeclient.screens.settings.catalog;

/** Activation contracts, independent of the spec's validator and defaults. */
public final class SettingsMetadata {
    private static final com.google.gson.JsonObject METADATA = load();
    private SettingsMetadata() {}
    private static com.google.gson.JsonObject load() {
        try (var stream=SettingsMetadata.class.getResourceAsStream("/assets/evileye_client/settings/metadata.json")) {
            if(stream==null)return new com.google.gson.JsonObject();
            return com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        } catch(java.io.IOException ex){throw new IllegalStateException("Settings metadata",ex);}
    }
    public static java.util.Set<String> paths(){return METADATA.keySet();}
    public static String unit(String path){
        return METADATA.has(path)&&METADATA.getAsJsonObject(path).has("unit")?METADATA.getAsJsonObject(path).get("unit").getAsString():"";
    }
    public static String shortUnit(String path){
        String unit=unit(path);
        return unit.equals("scaled GUI pixels")?"px":unit.length()<=8?unit:"";
    }
    public static String description(String path){
        return METADATA.has(path)&&METADATA.getAsJsonObject(path).has("description")?METADATA.getAsJsonObject(path).get("description").getAsString():"";
    }
    public static String label(String path) {
        if(METADATA.has(path)&&METADATA.getAsJsonObject(path).has("label"))return METADATA.getAsJsonObject(path).get("label").getAsString();
        String value = path.substring(path.lastIndexOf('.') + 1).replaceAll("([a-z0-9])([A-Z])", "$1 $2");
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
    public static String activation(String path) {
        if (path.startsWith("health.")&&!path.endsWith(".vanillaHearts")) return "Resource reload";
        if (path.startsWith("pickup.")) return "Live presentation; subsequent pickups for timing and sources";
        if (path.startsWith("advancements.") || path.startsWith("gestures.") || path.startsWith("recipeBook.")
                || path.startsWith("sidebar.") || path.startsWith("equipment.")) return "Reopen relevant screen";
        if (path.startsWith("warnings.")) return "Next warning decision";
        return "Live after Apply";
    }
}
