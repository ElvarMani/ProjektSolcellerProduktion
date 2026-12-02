package org.example.projektsolcellerproduktion;

import java.time.LocalDateTime;

public class Data2 {

    private LocalDateTime time;
    private int sid;
    private long current;
    private long currentmax;
    private long daily;
    private long total;

    public Data2(LocalDateTime time, int sid,
                 long current, long currentmax,
                 long daily, long total) {

        this.time = time;
        this.sid = sid;
        this.current = current;
        this.currentmax = currentmax;
        this.daily = daily;
        this.total = total;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public int getSid() {
        return sid;
    }

    public long getCurrent() {
        return current;
    }

    public long getCurrentmax() {
        return currentmax;
    }

    public long getDaily() {
        return daily;
    }

    public long getTotal() {
        return total;
    }
}