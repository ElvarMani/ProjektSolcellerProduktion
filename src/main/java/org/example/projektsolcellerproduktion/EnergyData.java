package org.example.projektsolcellerproduktion;

import java.time.LocalDateTime;

public class EnergyData {

    private LocalDateTime time;
    private int sid;
    private long online;

    public EnergyData(LocalDateTime time,
                      int sid, long online) {

        this.time = time;
        this.sid = sid;
        this.online = online;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public int getSid() {
        return sid;
    }

    public long getOnline() {
        return online;
    }
}