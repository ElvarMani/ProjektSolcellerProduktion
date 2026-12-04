package org.example.projektsolcellerproduktion;

public class Data3 {

    private int sid;
    private String location;

    public Data3(int sid, String location) {
        this.sid = sid;
        this.location = location;
    }

    public int getSid() {
        return sid;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString(){
        return location;
    }
}