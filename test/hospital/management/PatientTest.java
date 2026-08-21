
package hospital.management;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author rabap
 */
public class PatientTest {
    
    private Patient patient;
    private Inpatient inpatient;

    @Before
    public void setUp() {
        patient = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        inpatient = new Inpatient("P002", "Jane", "Doe", 45, "Female", "Surgery recovery");
    }

    @Test
    public void testPatientFieldsSetCorrectly() {
        assertEquals("P001", patient.getPatientId());
        assertEquals("John", patient.getFirstName());
        assertEquals("Smith", patient.getLastName());
        assertEquals(30, patient.getAge());
        assertEquals("Male", patient.getGender());
        assertEquals("Flu", patient.getMedicalCondition());
        assertEquals(PatientCategory.OUTPATIENT, patient.getCategory());
    }

    @Test
    public void testInpatientDefaultsToUnassignedBed() {
        assertEquals("Unassigned", inpatient.getBedNumber());
        assertEquals(PatientCategory.INPATIENT, inpatient.getCategory());
    }

    @Test
    public void testInpatientInheritsFromPatient() {
        assertTrue(inpatient instanceof Patient);
    }
}