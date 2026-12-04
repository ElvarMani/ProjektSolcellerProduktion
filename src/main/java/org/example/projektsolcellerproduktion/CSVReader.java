package org.example.projektsolcellerproduktion;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
/**
 *This class reads data from CSV filer
 */
public class CSVReader {

    /**
     *  Reads file1.csv and returns a list of EnergyData objects
     */
    public ArrayList<EnergyData> readFile()
            throws IOException {

        //Creat an empty ArrayList to store energy data


        ArrayList<EnergyData> energyList =
                new ArrayList<>();

        //Open the CSv file for reading

        BufferedReader reader = new BufferedReader(
                new FileReader("data/file1.csv"));

        //Skip the first ling contaoning column names

        reader.readLine();

        //Variable used to store each line from the file

        String line;

        //Read the file line by line until the end of the file
        while ((line = reader.readLine()) != null) {

            // Split the line into values separated by commas
            String[] parts = line.split(",");

            //Skip incomplete line
            if (parts.length < 6) {
                continue;
            }

            if (parts[1].length() < 19) {
                continue;
            }

            //Convert the text into date and time
            LocalDateTime time =
                    LocalDateTime.parse(parts[1]);

            //Convert the SID from string to int
            int sid = Integer.parseInt(parts[2]);


            //Convert the online value from String to long
            long online = Long.parseLong(parts[4]);


            //Create a new EnergyData object
            EnergyData energy =
                    new EnergyData(time, sid, online);

            //Add the object to the ArrayList
            energyList.add(energy);
        }

        //Close the BufferedReader
        reader.close();

        //Return the list containig all loaded objects
        return energyList;
    }


    /**
     *  Read file2.csv and store the data as Data2 objects in an ArrayList
     */
    public ArrayList<Data2> readFile2()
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

        reader.readLine();
        return list2;
    }

    /**
     * Read file3.CSV and store the meter IDs and loctions as Data3 objects in a ArrayList
     */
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

        //Create a CSVReader object
        CSVReader reader = new CSVReader();


        //Read the 3 CSV file and store the data
        ArrayList<EnergyData> list1 = reader.readFile();

        ArrayList<Data2> list2 = reader.readFile2();

        ArrayList<Data3> list3 = reader.readFile3();


        //Print the number of objects in each list
        System.out.println("File 1: " + list1.size());
        System.out.println("File 2: " + list2.size());
        System.out.println("File 3: " + list3.size());
    }
}

