package org.example.projektsolcellerproduktion;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class CSVReader {

    public ArrayList<EnergyData> readFile()
            throws IOException {

        ArrayList<EnergyData> energyList =
                new ArrayList<>();

        BufferedReader reader = new BufferedReader(
                new FileReader("data/file1.csv"));

        reader.readLine();

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",");

            if (parts.length < 6) {
                continue;
            }

            if (parts[1].length() < 19) {
                continue;
            }

            LocalDateTime time =
                    LocalDateTime.parse(parts[1]);

            int sid = Integer.parseInt(parts[2]);

            long online = Long.parseLong(parts[4]);

            EnergyData energy =
                    new EnergyData(time, sid, online);

            energyList.add(energy);
        }

        reader.close();

        return energyList;
    }

    ArrayList<Data2> readFile2()
            throws IOException {

        ArrayList<Data2> list2 = new ArrayList<>();

        BufferedReader reader = new BufferedReader(
                new FileReader("data/file2.csv"));

        reader.readLine();

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",");

            if (parts.length < 7) {
                continue;
            }

            LocalDateTime time =
                    LocalDateTime.parse(parts[1]);

            int sid = Integer.parseInt(parts[2]);

            long current = Long.parseLong(parts[3]);

            long currentmax = Long.parseLong(parts[4]);

            long daily = Long.parseLong(parts[5]);

            long total = Long.parseLong(parts[6]);

            Data2 data = new Data2(time, sid,
                    current, currentmax, daily, total);

            list2.add(data);
        }

        reader.close();

        return list2;
    }

    public ArrayList<Data3> readFile3()
            throws IOException {

        ArrayList<Data3> list3 = new ArrayList<>();

        BufferedReader reader = new BufferedReader(
                new FileReader("data/file3.csv"));

        reader.readLine();

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",", 5);

            if (parts.length < 5) {
                continue;
            }

            int sid = Integer.parseInt(parts[1]);

            String location = parts[4].trim();

            Data3 data = new Data3(sid, location);

            list3.add(data);
        }

        reader.close();

        return list3;
    }

    public static void main(String[] args)
            throws IOException {

        CSVReader reader = new CSVReader();

        ArrayList<EnergyData> list1 = reader.readFile();

        ArrayList<Data2> list2 = reader.readFile2();

        ArrayList<Data3> list3 = reader.readFile3();

        System.out.println("File 1: " + list1.size());
        System.out.println("File 2: " + list2.size());
        System.out.println("File 3: " + list3.size());
    }
}

