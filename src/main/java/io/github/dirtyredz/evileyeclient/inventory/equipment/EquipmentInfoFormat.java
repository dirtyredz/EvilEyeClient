package io.github.dirtyredz.evileyeclient.inventory.equipment;

import java.util.Locale;

/** Locale-stable values; names remain localized by the client adapter. */
public final class EquipmentInfoFormat {
    private EquipmentInfoFormat(){}
    public static String attribute(double value){return String.format(Locale.ROOT,"%.3f",value).replaceAll("0+$","").replaceAll("\\.$","");}
    public static String duration(int ticks){
        if(ticks<0)return "∞";
        int seconds=(ticks+19)/20;
        return seconds>=3600?String.format(Locale.ROOT,"%d:%02d:%02d",seconds/3600,seconds/60%60,seconds%60)
            :String.format(Locale.ROOT,"%d:%02d",seconds/60,seconds%60);
    }
    public static String effect(String name,int amplifier,int ticks){return name+" "+(amplifier+1)+" · "+duration(ticks);}
}
