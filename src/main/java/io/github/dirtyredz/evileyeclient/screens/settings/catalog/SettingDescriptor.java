package io.github.dirtyredz.evileyeclient.screens.settings.catalog;

import java.util.List;
import java.util.function.Predicate;

/** Schema facts are separate from the stored, effective and draft values. */
public record SettingDescriptor(String path, String label, String description, Object defaultValue,
        String type, Double min, Double max, List<String> choices, String activation, Predicate<Object> validator,
        String translationKey) {
    public SettingDescriptor(String path,String label,String description,Object defaultValue,String type,Double min,Double max,
            List<String> choices,String activation,Predicate<Object> validator){
        this(path,label,description,defaultValue,type,min,max,choices,activation,validator,"");
    }
    public String section() { return path.contains(".") ? path.substring(0, path.indexOf('.')) : "general"; }
}
