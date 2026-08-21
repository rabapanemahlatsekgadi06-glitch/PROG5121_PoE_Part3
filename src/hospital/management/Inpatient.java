
package hospital.management;

public class Inpatient extends Patient{
    String wardNumber;
    String bedNumber;
    
public Inpatient(String patientId, String firstName, String lastName, int age,
        String gender, String medicalCondition){
    super(patientId, firstName, lastName, age, gender, medicalCondition,
            PatientCategory.INPATIENT);
    this.wardNumber = "1";
    this.bedNumber = "Unassigned";
}    
    
public String getWardNumber(){
    return wardNumber;
}  
public void setWardNumber(String wardNumber){
    this.wardNumber = wardNumber;
}
public String getBedNumber(){
    return bedNumber;
}
public void setBedNumber(String bedNumber){
    this.bedNumber = bedNumber;
}

@Override
public void displayDetails(){
    super.displayDetails();
    System.out.println("Ward Number: " + wardNumber);
    System.out.println("Bed Number: " + bedNumber);
    
}
}
