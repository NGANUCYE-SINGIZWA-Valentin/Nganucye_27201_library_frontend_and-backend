package kigali.clinic.rw.controller;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> savePrescription(@RequestParam UUID appointmentId,
                                                   @RequestBody Prescription prescription) {
        String message = prescriptionService.savePrescription(appointmentId, prescription);
        if (message.equals("Prescription saved successfully")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        } else if (message.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } else {
            return ResponseEntity.badRequest().body(message);
        }
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getByAppointment(@PathVariable UUID appointmentId) {
        Optional<List<Prescription>> prescriptions = prescriptionService.getByAppointment(appointmentId);
        if (prescriptions.isPresent()) {
            return ResponseEntity.ok(prescriptions.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("The appointment with that id does not exist");
    }

    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<List<Prescription>> getPatientPrescriptionHistory(@PathVariable String ssNumber) {
        return ResponseEntity.ok(prescriptionService.getPatientPrescriptionHistory(ssNumber));
    }

    @GetMapping("/stats/top-medicines")
    public ResponseEntity<List<Object[]>> getTopMedicines() {
        return ResponseEntity.ok(prescriptionService.getTopMedicines());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updatePrescription(@PathVariable UUID id, @RequestBody Prescription updates) {
        String message = prescriptionService.updatePrescription(id, updates);
        if (message.equals("Prescription updated successfully")) {
            return ResponseEntity.ok(message);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePrescription(@PathVariable UUID id) {
        String message = prescriptionService.deletePrescription(id);
        if (message.equals("Prescription deleted successfully")) {
            return ResponseEntity.ok(message);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
    }
}