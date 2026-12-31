package org.urmila.nudge;

import java.util.ArrayDeque;
import java.util.Locale;

// One instance per session. Times are monotonic milliseconds.
class Session {
    private final ArrayDeque<long[]> samples = new ArrayDeque<>();
    private final Snore.Rule rule = new Snore.Rule();
    final boolean armed;
    private int pending, confirmed, flags, minutes;
    private long expires;
    private String last = "Waiting for one full minute";

    Session(boolean armed) { this.armed = armed; }

    synchronized Integer roll(long now) {
        while (!samples.isEmpty() && now - samples.peek()[0] >= 30000) samples.remove();
        if (samples.isEmpty() || now - samples.getLast()[0] > 5000) return null;
        long x=0,z=0;
        for (long[] s : samples) { x+=s[1]; z+=s[2]; }
        if (Math.hypot(x,z) < 200*samples.size()) return null;
        return (int)Math.round(Math.toDegrees(Math.atan2(x,-z)));
    }

    synchronized int pose(long now, int x, int z, int ack) {
        if (Math.abs((long)x)>4000 || Math.abs((long)z)>4000) return 0;
        samples.add(new long[]{now,x,z});
        while (samples.size()>40) samples.remove();
        if (pending!=0 && ack==pending) { confirmed++; pending=0; }
        return now<expires ? pending : 0;
    }

    synchronized void minute(long now, double score, double cut) {
        Integer angle = roll(now);
        boolean back = angle!=null && angle > -28 && angle < 50;
        boolean yes = score >= cut;
        minutes++;
        if (yes) flags++;
        last=String.format(Locale.US,"%s  ·  %.3f",yes?"Snoring":"Quiet",score);
        if (rule.step(now,yes,back,3,45,0,3) && armed) request(now);
    }

    private void request(long now) {
        pending = (int)(System.currentTimeMillis()/1000);
        expires = now+10000;
    }
    synchronized boolean test(long now) {
        if (roll(now)==null) return false;
        request(now);
        return true;
    }
    synchronized String status(long now) {
        Integer angle=roll(now);
        String pose=angle==null?"Waiting for watch":angle+"°  ·  "+(angle > -28 && angle < 50?"Back":"Off back");
        return pose+"\n"+last+"\n"+flags+" of "+minutes+" min flagged\n"+
          rule.events.size()+(armed?" requested":" would buzz")+"  ·  "+confirmed+" confirmed incl. tests";
    }
}
