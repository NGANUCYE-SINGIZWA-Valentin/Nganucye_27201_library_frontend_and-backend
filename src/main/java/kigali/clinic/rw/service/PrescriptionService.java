package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                               AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public String savePrescription(UUID appointmentId, Prescription prescription) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(appointmentId);
        if (appointmentResult.isEmpty()) {
            return "The appointment with that id does not exist";
        }

        Appointment appointment = appointmentResult.get();
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }

        prescription.setIssuedDate(LocalDate.now());
        prescription.setAppointment(appointment);
        prescriptionRepository.save(prescription);
        return "Prescription saved successfully";
    }

    public Optional<List<Prescription>> getByAppointment(UUID appointmentId) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(appointmentId);
        if (appointmentResult.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(prescriptionRepository.findByAppointment(appointmentResult.get()));
    }

    public List<Prescription> getPatientPrescriptionHistory(String ssNumber) {
        return prescriptionRepository.findPatientPrescriptionHistory(ssNumber);
    }

    public List<Object[]> getTopMedicines() {
        return prescriptionRepository.findTopMedicines();
    }

    public String updatePrescription(UUID id, Prescription updates) {
        Optional<Prescription> prescriptionResult = prescriptionRepository.findById(id);
        if (prescriptionResult.isEmpty()) {
            return "The prescription with that id does not exist";
        }

        Prescription prescription = prescriptionResult.get();
        prescription.setMedicineName(updates.getMedicineName());
        prescription.setDosage(updates.getDosage());
        prescription.setDurationDays(updates.getDurationDays());
        prescriptionRepository.save(prescription);
        return "Prescription updated successfully";
    }

    public String deletePrescription(UUID id) {
        Optional<Prescription> prescriptionResult = prescriptionRepository.findById(id);
        if (prescriptionResult.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepository.delete(prescriptionResult.get());
        return "Prescription deleted successfully";
    }
}