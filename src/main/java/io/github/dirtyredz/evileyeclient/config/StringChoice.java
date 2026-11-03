package io.github.dirtyredz.evileyeclient.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.*;

/** String-backed enums keep the TOML names and work with Jupiter's scalar entry bridge. */
public final class StringChoice<E extends Enum<E>> {
    private static final Map<ModConfigSpec.ConfigValue<?>,List<String>> CHOICES=new IdentityHashMap<>();
    private final ModConfigSpec.ConfigValue<String> value;
    private final Class<E> type;
    private StringChoice(ModConfigSpec.Builder builder,String key,E initial,Collection<E> allowed){
        type=initial.getDeclaringClass();
        List<String> names=allowed.stream().map(Enum::name).toList();
        value=builder.defineInList(key,initial.name(),names);
        CHOICES.put(value,names);
    }
    public static <E extends Enum<E>> StringChoice<E> define(ModConfigSpec.Builder builder,String key,E initial){
        return define(builder,key,initial,Arrays.asList(initial.getDeclaringClass().getEnumConstants()));
    }
    public static <E extends Enum<E>> StringChoice<E> define(ModConfigSpec.Builder builder,String key,E initial,Collection<E> allowed){
        return new StringChoice<>(builder,key,initial,allowed);
    }
    public E get(){return Enum.valueOf(type,value.get());}
    public static List<String> choices(ModConfigSpec.ConfigValue<?> value){return CHOICES.getOrDefault(value,List.of());}
}
