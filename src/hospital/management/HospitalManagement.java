
package hospital.management;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class HospitalManagement {

    private static final int ROWS = 4;
    private static final int COLS = 5;
    
    private List<Patient> patients = new ArrayList<>();
    private String[][] beds = new String[ROWS][COLS];
    
    public boolean registerPatient(Patient patient){
        if(searchPatient(patient.getPatientId()) != null){
            return false;
        }
        patients.add(patient);
        return true;
    }
    
    public Patient searchPatient(String patientId){
        for(Patient p: patients){
            if(p.getPatientId().equalsIgnoreCase(patientId)){
                return p;
            }
        }
        return null;
    }
    
    public boolean updatePatient(String patientId, String firstName, String lastName,
            int age, String gender, String medicalCondition){
        Patient p = searchPatient(patientId);
        if (p== null){
            return false;
        }
        p.setFistName(firstName);
        p.setLastName(lastName);
        p.setAge(age);
        p.setGender(gender);
        p.setMedicalCondition(medicalCondition);
        return true;
    }
    
    public boolean deletePatient(String patientId){
        Patient p = searchPatient(patientId);
        if(p == null){
           return false; 
        }
        if(p instanceof Inpatient){
            String bedNumber = ((Inpatient)p).getBedNumber();
            if(bedNumber != null && !bedNumber.equals("Unassigned")){
            try{
                releaseBed(bedNumber);
            }catch (HospitalException e){
                
            }
        }
        }
        patients.remove(p);
        return true;
    }
    
    public List<Patient> getAllPatients(){
        return patients;
    }
    
    public void displayAllPatients(){
        if(patients.isEmpty()){
            System.out.println("No patients registered.");
            return;
        }
        for(Patient p : patients){
            p.displayDetails();
            System.out.println("--------------------");
        }
    }
    
    private String formatBedLabel(int bedNumber){
        if(bedNumber < 10){
            return "B0" + bedNumber;
        }
        return "B" + bedNumber;
    }
    
    private int[] convertToRowCol(String bedNumber) throws HospitalException{
        if(bedNumber == null || bedNumber.length() <2
                || (bedNumber.charAt(0)!= 'B' && bedNumber.charAt(0) != 'b')){
            throw new HospitalException("Invalid bed number format: " + bedNumber);
        }
        
    int bedNum;
        try{
            bedNum = Integer.parseInt(bedNumber.substring(1));
        }catch (NumberFormatException e){
            throw new HospitalException("Invalid bed format: " + bedNumber);
        }
        if(bedNum < 1 || bedNum > ROWS * COLS){
          throw new HospitalException("Bed number out of range: " + bedNumber);  
        }
        
        int index = bedNum - 1;
        int row = index / COLS;
        int col = index % COLS;
        return new int[] {row, col};
    }
    
    public void allocateBed(String bedNumber, String patientId) throws 
            HospitalException{
        int[] rc = convertToRowCol(bedNumber);
        int row = rc[0];
        int col = rc[1];
        
        Patient p = searchPatient(patientId);
        if(!(p instanceof Inpatient)){
            throw new HospitalException("Only inpatients may be allocated a bed.");
        }
        
        Inpatient inpatient = (Inpatient) p;
        if(!inpatient.getBedNumber().equals("Unassigned")){
            throw new HospitalException("Patient " + patientId + "already has a"
                    + "  bed allocated.");
        }
        if(beds[row][col] != null){
            throw new HospitalException("Bed " + bedNumber.toUpperCase() + 
                      "is already occupied.");
        }
        beds[row][col] = patientId;
        inpatient.setBedNumber(bedNumber.toUpperCase());
    }
    
    public void releaseBed(String bedNumber) throws HospitalException{
        int[] rc = convertToRowCol(bedNumber);
        int row = rc[0];
        int col = rc[1];
        
        if(beds[row][col] == null){
            throw new HospitalException("Bed " + bedNumber.toUpperCase() + 
                      "is already empty.");
        }
        
        String patientId = beds[row][col];
        Patient p = searchPatient(patientId);
        if(p instanceof Inpatient){
            ((Inpatient) p).setBedNumber("Unassigned");
        }
        beds[row][col] = null;
    }
    
    public void displayWardLayout(){
        int bedCounter = 1;
        for(int row = 0; row < ROWS; row++){
            for(int col = 0; col < COLS; col++){
                String label = String.format("B%02d", bedCounter);
                String status = (beds[row][col] == null) ? "[Empty]" : 
                          "[" + beds[row][col] + "]";
                System.out.print(label + status + "\t");
                bedCounter++;
            }
            System.out.println();
        }
    }
    
    public List<String> getAvailableBeds(){
        List<String> available = new ArrayList<>();
        int bedCounter = 1;
        for(int row = 0; row < ROWS; row++){
            for(int col = 0; col < COLS; col++){
                if(beds[row][col] == null){
                    available.add(formatBedLabel(bedCounter));
                }
                bedCounter++;
            }
        }
        return available;
    }
    
    public List<String> getOccupiedBeds(){
        List<String> occupied = new ArrayList<>();
        int bedCounter = 1;
        for(int row = 0; row < ROWS; row++){
            for(int col = 0; col < COLS; col++){
                if(beds[row][col] != null){
                    occupied.add(formatBedLabel(bedCounter)); 
            }
                bedCounter++;
        }
    }
        return occupied;
    }
    
    public int getTotalPatients(){
        return patients.size();
    }
    
    public int getTotalOccupiedBeds(){
        return getOccupiedBeds().size();
    }
    
    public double getOccupancyPercentage(){
        return (getTotalOccupiedBeds() / (double) (ROWS * COLS)) * 100;
    }
    
    public List<Patient> sortPatientsBySurname(){
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getLastName));
        return sorted;
    }
    
    public List<Patient> sortPatientsById(){
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getPatientId));
        return sorted;
    }
    
    public static void main(String[] args) {
        HospitalManagement system = new HospitalManagement();
        Scanner sc = new Scanner(System.in);
        int choice;
        
    do{
        System.out.println("\n===== MediCare Hospital Patient Admission System =====");
        System.out.println("1. Register a new patient");
        System.out.println("2. Search for a patient");
        System.out.println("3. Update a patient's details");
        System.out.println("4. Delete a patient");
        System.out.println("5. Display all registered patients");
        System.out.println("6. Allocate a bed to an inpatient");
        System.out.println("7. Release a bed");
        System.out.println("8. Display ward layout");
        System.out.println("9. Display available beds");
        System.out.println("10. Display occupied beds");
        System.out.println("11. Generate reports");
        System.out.println("12. Sort patients");
        System.out.println("0. Exit");
        System.out.println("Enter choice: ");
        
        choice = -1;
        try{
            choice = Integer.parseInt(sc.nextLine());
        }catch (NumberFormatException e){
            System.out.println("Please enter a valid number.");
            continue;
        }
        
        switch (choice){
            case 1: {
                System.out.print("Patient ID: ");
                String id = sc.nextLine();
                System.out.print("First Name: ");
                String firstName = sc.nextLine();
                System.out.print("Last Name: ");
                String lastName = sc.nextLine();
                
                int age;
            try{
                System.out.print("Age: ");
                age = Integer.parseInt(sc.nextLine());
            }catch (NumberFormatException e){
                System.out.println("Invalid age. Registration cancelled.");
                break;
            }
            
            System.out.print("Gender: ");
            String gender = sc.nextLine();
            System.out.print("Medical Condition: ");
            String medicalCondition = sc.nextLine();
            System.out.print("Category (INPATIENT/OUTPATIENT/EMERGENCY): ");
            String catInput = sc.nextLine().trim().toUpperCase();
            
            Patient patient;
            try{
                if(catInput.equalsIgnoreCase("INPATIENT")){
                    patient = new Inpatient(id, firstName, lastName, age, gender,
                      medicalCondition);
                }else{
                    PatientCategory cat = PatientCategory.valueOf(catInput);
                    patient = new Patient(id, firstName, lastName, age, gender,
                      medicalCondition, cat);
                }
            }catch (IllegalArgumentException e){
                System.out.println("Invalid category entered.");
                break;
            }
            
            boolean success = system.registerPatient(patient);
            System.out.println(success ? "Patient registered: " : "Patient ID"
                    + "  already exists.");
            break;
        }
            case 2: {
                System.out.print("Enter Patient ID: ");
                Patient p = system.searchPatient(sc.nextLine());
                if (p == null){
                    System.out.println("Patient not found.");
                }else{
                    p.displayDetails();
                }
                break;
            }
             case 3: {
                System.out.print("Enter Patient ID: ");
                String id = sc.nextLine();
                System.out.print("First Name: ");
                String firstName = sc.nextLine();
                System.out.print("Last Name: ");
                String lastName = sc.nextLine();
                int age;
                try{
                    System.out.print("Age: ");
                    age = Integer.parseInt(sc.nextLine());
                }catch (NumberFormatException e){
                    System.out.println("Invalid age. Update cancelled.");
                    break;
                }
                System.out.print("Gender: ");
                String gender = sc.nextLine();
                System.out.print("Medical Condition: ");
                String medicalCondition = sc.nextLine();
                boolean updated = system.updatePatient(id, firstName, lastName,
          age, gender, medicalCondition);
                System.out.println(updated ? "Patient updated." : "Patient not"
                        + " found.");
                break;
            }
             case 4: {
                 System.out.print("Enter Patient ID: ");
                 boolean deleted = system.deletePatient(sc.nextLine());
                 System.out.println(deleted ? "Patient deleted." : "Patient not found.");
                 break;
             }
             case 5: 
                 system.displayAllPatients();
                 break;
            case 6: {
                System.out.print("Enter Patient ID: ");  
                String id = sc.nextLine();
                System.out.print("Enter Bed Number (e.g. B05): ");
                String bed = sc.nextLine();
                try{
                system.allocateBed(bed, id);
                System.out.println("Bed allocated.");
             }catch (HospitalException e){
                System.out.println("Could not allocate bed: " + e.getMessage());
             }
             break;
             }
             case 7: {
                 System.out.print("Enter Bed Number (e.g. B0500; ");
                 try{
                     system.releaseBed(sc.nextLine());
                     System.out.println("Bed released.");
             }catch (HospitalException e){
                    System.out.println("Could not release bed: " + e.getMessage());
             }
             break;
             }
             case 8: 
                  system.displayWardLayout();
                  break;
             case 9: 
             System.out.println("Available beds: " + system.getAvailableBeds());
             break;
             case 10: 
               System.out.println("Occupied beds: " + system.getOccupiedBeds());
               break;
            case 11: 
                System.out.println("Total registered patients: " + system.getTotalPatients());
                System.out.println("Total occupied beds: " + system.getTotalOccupiedBeds());
                double occupancy = system.getOccupancyPercentage();
                double rounded = Math.round(occupancy * 100.0) / 100.0;
                System.out.println("Ward occupancy: " + rounded + "%");
                break;
            case 12: {      
                 System.out.print("Sort by (1) Surname or (2) Patient ID: ");
                 int sortChoice;
                 try{
                    sortChoice = Integer.parseInt(sc.nextLine());
             }catch (NumberFormatException e){
                 System.out.println("Invalid choice.");
                 break;
             }
             
             List<Patient> sorted = (sortChoice == 1)
                 ? system.sortPatientsBySurname()
                 : system.sortPatientsById();
            for(Patient p : sorted){
                p.displayDetails();
                System.out.println("--------------------");
             }    
             break;
             } 
             case 0:
                 System.out.println("Exiting system.");
                 break;
            default:
                 System.out.println("Invalid choice.");
             }   
             } while (choice != 0);
             }
             }
    
   
    
