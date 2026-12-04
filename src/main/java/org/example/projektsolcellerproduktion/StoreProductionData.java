package org.example.projektsolcellerproduktion;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * This is a Class that stores and retrieves solar production data from: file1.csv
 * <p>
 *     loadData() - Loads data from file1.csv, and saves it in an ArrayList
 * </p>
 * <p>
 *     getData() - Finds and returns the production data for a selected site and date.
 * </p>
 */
public class StoreProductionData {

    private ArrayList<EnergyData> energyList = new ArrayList<>();

    /**
     * Reads production data from file1.csv and stores each row as an EnergyData object in an ArrayList.
     */
    public void loadData(){

        try {
            FileReader reader = new FileReader("data/file1.csv");
            Scanner scanner = new Scanner(reader);

            // Skips the first row in the file
            scanner.nextLine();

            while (scanner.hasNextLine()) {

                String columnLine = scanner.nextLine();

                String[] data = columnLine.split(",");

                LocalDateTime time = LocalDateTime.parse(data[1]);
                int sid = Integer.parseInt(data[2]);
                long online = Long.parseLong(data[4]);

                EnergyData energy = new EnergyData(time, sid, online);

                energyList.add(energy);
            }

            scanner.close();
        } catch(FileNotFoundException e){
            throw new RuntimeException(e);
        }
    }

    /**
     * Finds all the production data matching the selected site and date, and returns it in an ArrayList.
     * @param selectedSid
     * @param selectedDate
     * @return List of production data matching the selected site and date
     */
    public ArrayList<EnergyData> getData(int selectedSid, LocalDate selectedDate){

        ArrayList<EnergyData> result = new ArrayList<>();

        for(EnergyData energy : energyList){

            if(energy.getSid() == selectedSid && energy.getTime().toLocalDate().equals(selectedDate)){

                result.add(energy);
            }
        }
        return result;
    }

}
