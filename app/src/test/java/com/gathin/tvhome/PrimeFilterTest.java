package com.gathin.tvhome;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;

public class PrimeFilterTest {
    private static final long START=1798650000000L;
    private static final String MSG="interceptKeyBeforeQueueing it's a keycode_button4 key to start prime video";
    private final PrimeFilter filter=new PrimeFilter(START);
    private String record(int offset){
        long ms=START+offset;
        return String.format(Locale.US,"%19d.%03d  1000  3187  3258 I WindowManager: %s",ms/1000,ms%1000,MSG);
    }
    @Test public void restrictInput(){
        List<String> args=Arrays.asList(filter.command());
        assertEquals(MSG,args.get(args.indexOf("-e")+1));
        assertEquals("1798650000.000",args.get(args.indexOf("-T")+1));
        assertTrue(args.containsAll(Arrays.asList("uid","epoch","WindowManager:I","-s")));
        assertFalse(args.contains("-f"));
    }
    @Test public void exactEventAndHold(){
        assertTrue(filter.accept(record(1),START+20));
        for(int i=1;i<=2001;i+=100)assertFalse(filter.accept(record(i),START+i+5));
        assertFalse(filter.accept(record(2600),START+2600));
        assertTrue(filter.accept(record(3200),START+3201));
    }
    @Test public void acceptsNamedSystemUidOnlyAtValidAge(){
        String event=record(1).replace(" 1000 "," system ");
        assertFalse(filter.accept(event,START+1502));
        assertTrue(filter.accept(event,START+1501));
    }
    @Test public void ignoreReplay(){
        for(int i:new int[]{-100,0,100,2001})assertFalse(filter.accept(record(i),START+2000));
        assertTrue(filter.accept(record(1500),START+2000));
        assertFalse(filter.accept(record(1450),START+2100));
    }
    @Test public void rejectNoise(){
        String event=record(100);
        for(String bad:new String[]{"",event+" extra",event.replace("1000 ","10325 "),event.replace(" 1000 "," "),
                event.replace(" 1000 "," u0_a1000 "),event.replace("button4","button2"),event.replace("WindowManager","ActivityManager"),
                event.replace("I WindowManager","D WindowManager"),event.replace(MSG,"interceptKeyBeforeQueueing it's a netflix key"),
                MSG,event+event})assertFalse(bad,filter.accept(bad,START+101));
        assertTrue(filter.accept(event,START+101));
    }
}
