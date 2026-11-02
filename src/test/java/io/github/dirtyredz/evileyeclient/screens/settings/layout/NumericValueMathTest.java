package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class NumericValueMathTest {
    @Test void extremesNegativeRangesAndFractionalEndpoints(){
        assertEquals(Integer.MIN_VALUE,NumericValueMath.value(0,Integer.MIN_VALUE,Integer.MAX_VALUE,true));
        assertEquals(Integer.MAX_VALUE,NumericValueMath.value(1,Integer.MIN_VALUE,Integer.MAX_VALUE,true));
        assertEquals(0.5,NumericValueMath.fraction(0,-10,10));
        assertEquals(-0.25,NumericValueMath.value(0.25,-0.5,0.5,false));
        assertEquals(0,NumericValueMath.fraction(5,5,5));
    }
}

