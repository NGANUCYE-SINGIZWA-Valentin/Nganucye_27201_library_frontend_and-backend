package kigali.clinic.rw.controller;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import kigali.clinic.rw.domain.Appointment;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping("/save")
    public ResponseEntity<Patient> savePatient(@RequestBody Patient patient) {
        Patient saved = patientService.savePatient(patient);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        return new ResponseEntity<>(patientService.getAllPatients(), HttpStatus.OK);
    }

    @GetMapping("/by-last-name")
    public ResponseEntity<List<Patient>> findByLastName(@RequestParam String lastName) {
        return ResponseEntity.ok(patientService.findByLastName(lastName));
    }

    @GetMapping("/{ssNumber}/upcoming")
    public ResponseEntity<?> findUpcomingAppointments(@PathVariable String ssNumber) {
        Optional<List<Appointment>> appointments = patientService.findUpcomingAppointments(ssNumber);
        if (appointments.isPresent()) {
            return ResponseEntity.ok(appointments.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("That patient with that ssnumber does not exist");
    }

    @GetMapping("/of-doctor/{doctorId}")
    public ResponseEntity<List<Patient>> findPatientsOfDoctor(@PathVariable UUID doctorId) {
        return ResponseEntity.ok(patientService.findPatientsOfDoctor(doctorId));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handlePatientError(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

    @GetMapping("/frequent")
    public ResponseEntity<List<Patient>> findFrequentPatients(@RequestParam("min") long minimum) {
        return ResponseEntity.ok(patientService.findFrequentPatients(minimum));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable UUID id) {
        Patient patient = patientService.getPatientById(id);
        if (patient != null) {
            return new ResponseEntity<>(patient, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable UUID id, @RequestBody Patient patient) {
        Patient updated = patientService.updatePatient(id, patient);
        if (updated != null) {
            return new ResponseEntity<>(updated, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(@PathVariable UUID id) {
        patientService.deletePatient(id);
        return new ResponseEntity<>("Patient deleted successfully", HttpStatus.OK);
    }
}