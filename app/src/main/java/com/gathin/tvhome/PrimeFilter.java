package com.gathin.tvhome;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Xiaomi PI.3933. Match a system UID record, not arbitrary app output with the same tag. */
final class PrimeFilter {
    static final String MESSAGE="interceptKeyBeforeQueueing it's a keycode_button4 key to start prime video";
    private static final Pattern RECORD=Pattern.compile(
        "^\\s*([0-9]{10})\\.([0-9]{3})\\s+(?:1000|system)\\s+[0-9]+\\s+[0-9]+\\s+I WindowManager: "+Pattern.quote(MESSAGE)+"$");
    private final long since;
    private long previous=-1;
    PrimeFilter(long since){this.since=since;}

    String[] command(){
        String start=String.format(Locale.US,"%d.%03d",since/1000,since%1000);
        return new String[]{"/system/bin/logcat","-b","system","-b","main","-v","threadtime",
            "-v","uid","-v","epoch","-T",start,"-e",MESSAGE,"-s","WindowManager:I"};
    }

    boolean accept(String line,long now){
        if(line.length()>200)return false;
        Matcher m=RECORD.matcher(line);
        if(!m.matches())return false;
        long time=Long.parseLong(m.group(1))*1000+Integer.parseInt(m.group(2));
        if(time<=since||time>now||now-time>1500||time<=previous)return false;
        boolean ready=time-previous>=600;
        previous=time;
        return ready;
    }
}
