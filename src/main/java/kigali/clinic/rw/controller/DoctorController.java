package kigali.clinic.rw.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

@RestController 
@RequestMapping ("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping ("/save")
    public ResponseEntity<Doctor> saveDoctor(@RequestBody Doctor doctor) {
        Doctor saved = doctorService.saveDoctor(doctor);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping 
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return new ResponseEntity<>(doctorService.getAllDoctors(), HttpStatus.OK);
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<List<Doctor>> findBySpecialization(@RequestParam String name) {
        return ResponseEntity.ok(doctorService.findBySpecializationName(name));
    }

    @GetMapping("/without-office")
    public ResponseEntity<List<Doctor>> findDoctorsWithoutOffice() {
        return ResponseEntity.ok(doctorService.findDoctorsWithoutOffice());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Doctor>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(doctorService.searchByName(name));
    }

    @GetMapping("/workload")
    public ResponseEntity<List<Object[]>> getWorkload(@RequestParam String start, @RequestParam String end) {
        return ResponseEntity.ok(doctorService.getWorkload(
                Date.valueOf(LocalDate.parse(start)), Date.valueOf(LocalDate.parse(end))));
    }

    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        Optional<List<Appointment>> agenda = doctorService.getAgenda(doctorId,
                Date.valueOf(LocalDate.parse(date)));
        if (agenda.isPresent()) {
            return ResponseEntity.ok(agenda.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("The doctor with that id does not exist");
    }

    @GetMapping ("/{id}")
    public ResponseEntity<Doctor> getDoctorByID(@PathVariable UUID id) {
        return new ResponseEntity<>(doctorService.getDoctorById(id),HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor) {
        Doctor updated = doctorService.updateDoctor(id, doctor);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @PutMapping("/{id}/specializations")
    public ResponseEntity<Void> assignSpecializations(@PathVariable UUID id,
                                                       @RequestBody List<UUID> specializationIds) {
        doctorService.assignSpecializations(id, specializationIds);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> addSpecialization(@PathVariable UUID doctorId,
                                                    @PathVariable UUID specializationId) {
        String message = doctorService.addSpecialization(doctorId, specializationId);
        if (message.equals("Specialization added to the doctor")) {
            return ResponseEntity.ok(message);
        } else if (message.equals("The doctor with that id does not exist")
                || message.equals("That specialization does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
    }

    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> removeSpecialization(@PathVariable UUID doctorId,
                                                       @PathVariable UUID specializationId) {
        String message = doctorService.removeSpecialization(doctorId, specializationId);
        if (message.equals("Specialization removed from the doctor")) {
            return ResponseEntity.ok(message);
        } else if (message.equals("The doctor with that id does not exist")
                || message.equals("That specialization does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
    }

    @PutMapping("/{id}/office")
    public ResponseEntity<Void> assignOffice(@PathVariable UUID id, @RequestParam int officeNumber) {
        doctorService.assignOffice(id, officeNumber);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<String> changeOffice(@PathVariable UUID doctorId, @RequestParam int officeNumber) {
        String message = doctorService.changeOffice(doctorId, officeNumber);
        if (message.equals("Office changed successfully")) {
            return ResponseEntity.ok(message);
        } else if (message.equals("The doctor with that id does not exist")
                || message.equals("The office with that office number does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDoctor(@PathVariable UUID id) {
        doctorService.deleteDoctor(id);
        return new ResponseEntity<>("Doctor deleted successfully", HttpStatus.OK);
    }
}