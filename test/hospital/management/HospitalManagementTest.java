
package hospital.management;

import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;


public class HospitalManagementTest {
    
   private HospitalManagement system;

    @Before
    public void setUp() {
        system = new HospitalManagement();
    }


    @Test
    public void testRegisterPatient() {
        Patient p = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        assertTrue(system.registerPatient(p));
        assertEquals(1, system.getTotalPatients());
    }

    @Test
    public void testPreventDuplicatePatientIds() {
        Patient p1 = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P001", "Jane", "Doe", 25, "Female", "Cold", PatientCategory.EMERGENCY);
        system.registerPatient(p1);
        assertFalse(system.registerPatient(p2));
        assertEquals(1, system.getTotalPatients());
    }

    @Test
    public void testSearchPatient() {
        Patient p = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        system.registerPatient(p);
        assertNotNull(system.searchPatient("P001"));
        assertNull(system.searchPatient("P999"));
    }

    @Test
    public void testUpdatePatient() {
        Patient p = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        system.registerPatient(p);
        boolean updated = system.updatePatient("P001", "John", "Smith", 31, "Male", "Recovered");
        assertTrue(updated);
        assertEquals(31, system.searchPatient("P001").getAge());
        assertFalse(system.updatePatient("P999", "A", "B", 1, "M", "C"));
    }

    @Test
    public void testDeletePatient() {
        Patient p = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        system.registerPatient(p);
        assertTrue(system.deletePatient("P001"));
        assertEquals(0, system.getTotalPatients());
        assertFalse(system.deletePatient("P001"));
    }


    @Test
    public void testAllocateBed() throws HospitalException {
        Inpatient p = new Inpatient("P001", "Jane", "Doe", 45, "Female", "Surgery");
        system.registerPatient(p);
        system.allocateBed("B01", "P001");
        assertEquals("B01", ((Inpatient) system.searchPatient("P001")).getBedNumber());
    }

    @Test(expected = HospitalException.class)
    public void testPreventAllocatingOccupiedBed() throws HospitalException {
        Inpatient p1 = new Inpatient("P001", "Jane", "Doe", 45, "Female", "Surgery");
        Inpatient p2 = new Inpatient("P002", "Sam", "Lee", 50, "Male", "Injury");
        system.registerPatient(p1);
        system.registerPatient(p2);
        system.allocateBed("B01", "P001");
        system.allocateBed("B01", "P002");
    }

    @Test
    public void testPreventBedAllocationWhenAllBedsOccupied() throws HospitalException {
        for (int i = 1; i <= 20; i++) {
            Inpatient p = new Inpatient("P" + i, "First" + i, "Last" + i, 30, "Male", "Condition");
            system.registerPatient(p);
            String bed = (i < 10) ? ("B0" + i) : ("B" + i);
            system.allocateBed(bed, "P" + i);
        }

        Inpatient extra = new Inpatient("P021", "Extra", "Patient", 40, "Male", "Condition");
        system.registerPatient(extra);

        boolean exceptionThrown = false;
        try {
            system.allocateBed("B01", "P021");
        } catch (HospitalException e) {
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
        assertEquals(20, system.getTotalOccupiedBeds());
    }

    @Test
    public void testReleaseBed() throws HospitalException {
        Inpatient p = new Inpatient("P001", "Jane", "Doe", 45, "Female", "Surgery");
        system.registerPatient(p);
        system.allocateBed("B01", "P001");

        system.releaseBed("B01");
        assertEquals("Unassigned", ((Inpatient) system.searchPatient("P001")).getBedNumber());
    }

    @Test(expected = HospitalException.class)
    public void testReleaseAlreadyEmptyBedThrows() throws HospitalException {
        system.releaseBed("B01");
    }

    @Test(expected = HospitalException.class)
    public void testInvalidBedNumberThrowsException() throws HospitalException {
        Inpatient p = new Inpatient("P001", "Jane", "Doe", 45, "Female", "Surgery");
        system.registerPatient(p);
        system.allocateBed("B99", "P001");
    }

    @Test(expected = HospitalException.class)
    public void testOnlyInpatientsCanBeAllocatedABed() throws HospitalException {
        Patient outpatient = new Patient("P001", "Sam", "Lee", 30, "Male", "Checkup", PatientCategory.OUTPATIENT);
        system.registerPatient(outpatient);
        system.allocateBed("B01", "P001");
    }


    @Test
    public void testSortPatientsBySurname() {
        system.registerPatient(new Patient("P001", "A", "Zulu", 20, "M", "C", PatientCategory.OUTPATIENT));
        system.registerPatient(new Patient("P002", "B", "Adams", 25, "F", "C", PatientCategory.EMERGENCY));
        List<Patient> sorted = system.sortPatientsBySurname();
        assertEquals("Adams", sorted.get(0).getLastName());
        assertEquals("Zulu", sorted.get(1).getLastName());
    }

    @Test
    public void testSortPatientsById() {
        system.registerPatient(new Patient("P002", "B", "Adams", 25, "F", "C", PatientCategory.EMERGENCY));
        system.registerPatient(new Patient("P001", "A", "Zulu", 20, "M", "C", PatientCategory.OUTPATIENT));
        List<Patient> sorted = system.sortPatientsById();
        assertEquals("P001", sorted.get(0).getPatientId());
        assertEquals("P002", sorted.get(1).getPatientId());
    }
}