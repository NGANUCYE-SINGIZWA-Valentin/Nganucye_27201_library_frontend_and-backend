package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;
    private final AppointmentRepository appointmentRepository;

    public PatientService(PatientRepository patientRepo, DoctorRepository doctorRepo,
                          AppointmentRepository appointmentRepository) {
        this.patientRepo = patientRepo;
        this.doctorRepo = doctorRepo;
        this.appointmentRepository = appointmentRepository;
    }

    
    public Patient savePatient(Patient patient) {
        Optional<Patient> existingPatient = patientRepo.findByFirstNameAndLastNameAndDateOfBirth(
                patient.getFirstName(), patient.getLastName(), patient.getDateOfBirth());
        if (existingPatient.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Patient with this name and date of birth already exists");
        }
        return patientRepo.save(patient);
    }

   
    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public List<Patient> findByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public List<Patient> findPatientsOfDoctor(UUID doctorId) {
        if (!doctorRepo.existsById(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "The doctor with that id does not exist");
        }
        return patientRepo.findDistinctPatientsByDoctorId(doctorId);
    }

    public List<Patient> findFrequentPatients(long minimum) {
        return patientRepo.findFrequentPatients(minimum);
    }

    public Optional<List<Appointment>> findUpcomingAppointments(String ssNumber) {
        if (!patientRepo.existsBySsNumber(ssNumber)) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepository
                .findByPatient_SsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                        ssNumber, java.sql.Date.valueOf(LocalDate.now()),
                        List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED)));
    }

    
    public Patient getPatientById(UUID id) {
        return patientRepo.findById(id).orElse(null);
    }

    
    public Patient updatePatient(UUID id, Patient patientDetails) {
        Optional<Patient> existingPatient = patientRepo.findById(id);
        
        if (existingPatient.isPresent()) {
            Patient patientToUpdate = existingPatient.get();
            patientToUpdate.setFirstName(patientDetails.getFirstName());
            patientToUpdate.setLastName(patientDetails.getLastName());
            patientToUpdate.setDateOfBirth(patientDetails.getDateOfBirth());
            patientToUpdate.setSsNumber(patientDetails.getSsNumber());
           
            
            return patientRepo.save(patientToUpdate);
        }
        return null; 
    }

    
    public void deletePatient(UUID id) {
        patientRepo.deleteById(id);
    }
}