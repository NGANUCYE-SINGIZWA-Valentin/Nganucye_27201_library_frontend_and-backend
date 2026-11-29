package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.dto.AppointmentDto;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository,
                              PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    public Optional<Appointment> createAppointment(Appointment request) {
        if (request.getAppointmentDate() == null
                || request.getAppointmentDate().toLocalDate().isBefore(LocalDate.now())) {
            return Optional.empty();
        }

        Appointment appointment = new Appointment();
        UUID doctorId = request.getDoctor() == null ? null : request.getDoctor().getId();
        UUID patientId = request.getPatient() == null ? null : request.getPatient().getId();
        applyRequest(appointment, doctorId, patientId, request.getAppointmentDate(), request.getReason(),
                AppointmentStatus.SCHEDULED, true);
        return Optional.of(appointmentRepository.save(appointment));
    }

    public List<AppointmentDto> getAllAppointments() {
        return appointmentRepository.findAll().stream().map(this::toDto).toList();
    }

    public AppointmentDto getAppointmentById(UUID id) {
        return toDto(findAppointment(id));
    }

    public AppointmentDto updateAppointment(UUID id, AppointmentDto request) {
        Appointment appointment = findAppointment(id);
        AppointmentStatus currentStatus = appointment.getStatus();
        applyRequest(appointment, request, false);
        appointment.setStatus(currentStatus);
        return toDto(appointmentRepository.save(appointment));
    }

    @Transactional
    public String updateAppointmentStatus(UUID id, AppointmentStatus newStatus) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(id);
        if (appointmentResult.isEmpty()) {
            return "The appointment with that id does not exist";
        }

        Appointment appointment = appointmentResult.get();
        AppointmentStatus currentStatus = appointment.getStatus();
        boolean allowed = currentStatus == AppointmentStatus.SCHEDULED
                && (newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED)
                || currentStatus == AppointmentStatus.CONFIRMED
                && (newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED);
        if (!allowed) {
            return "Cannot change status from " + currentStatus + " to " + newStatus;
        }

        appointment.setStatus(newStatus);
        appointmentRepository.save(appointment);
        return "Appointment status updated successfully";
    }

    @Transactional
    public String rescheduleAppointment(UUID id, java.sql.Date newDate) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(id);
        if (appointmentResult.isEmpty()) {
            return "The appointment with that id does not exist";
        }

        Appointment appointment = appointmentResult.get();
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + appointment.getStatus() + " appointment cannot be rescheduled";
        }
        if (newDate.toLocalDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (appointmentRepository.existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(
                appointment.getDoctor(), newDate, AppointmentStatus.CANCELLED, id)) {
            return "Doctor is already booked on that date";
        }

        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepository.save(appointment);
        return "Appointment rescheduled successfully";
    }

    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByAppointmentDateAsc(status);
    }

    public List<Appointment> findBetween(java.sql.Date start, java.sql.Date end) {
        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Object[]> countByStatus() {
        return appointmentRepository.countAppointmentsByStatus();
    }

    public Optional<Object[]> findBusiestOffice() {
        return appointmentRepository.findBusiestOffice(org.springframework.data.domain.PageRequest.of(0, 1))
                .stream().findFirst();
    }

    @Transactional
    public int cancelDoctorAppointmentsForDay(UUID doctorId, java.sql.Date date) {
        return appointmentRepository.cancelDoctorAppointmentsForDay(doctorId, date,
                AppointmentStatus.CANCELLED, AppointmentStatus.COMPLETED);
    }

    public Page<Appointment> getAppointmentPage(Pageable pageable) {
        return appointmentRepository.findAll(pageable);
    }

    @Transactional
    public int deleteCancelledBefore(java.sql.Date date) {
        return appointmentRepository.deleteCancelledBefore(AppointmentStatus.CANCELLED, date);
    }

    @Transactional
    public String deleteAppointment(UUID id) {
        Optional<Appointment> appointmentResult = appointmentRepository.findById(id);
        if (appointmentResult.isEmpty()) {
            return "Appointment not found: " + id;
        }

        Appointment appointment = appointmentResult.get();
        if (prescriptionRepository.existsByAppointment(appointment)) {
            return "That appointment has prescriptions, delete them first";
        }

        appointmentRepository.delete(appointment);
        return "Appointment deleted successfully";
    }

    private Appointment findAppointment(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Appointment not found: " + id));
    }

    private void applyRequest(Appointment appointment, AppointmentDto request, boolean checkDoctorAvailability) {
        applyRequest(appointment, request.getDoctorId(), request.getPatientId(), request.getAppointmentDate(),
                request.getReason(), request.getStatus(), checkDoctorAvailability);
    }

    private void applyRequest(Appointment appointment, UUID doctorId, UUID patientId,
                              java.sql.Date appointmentDate, String reason, AppointmentStatus status,
                              boolean checkDoctorAvailability) {
        if (doctorId == null || patientId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Both doctorId and patientId are required");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Doctor not found: " + doctorId));
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Patient not found: " + patientId));

        if (checkDoctorAvailability && appointmentRepository.existsByDoctorAndAppointmentDateAndStatusNot(
            doctor, appointmentDate, AppointmentStatus.CANCELLED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Doctor is already booked on that date");
        }

        boolean duplicateExists = appointment.getId() == null
            ? appointmentRepository.existsByPatientAndDoctorAndAppointmentDate(
                patient, doctor, appointmentDate)
            : appointmentRepository.existsByPatientAndDoctorAndAppointmentDateAndIdNot(
                patient, doctor, appointmentDate, appointment.getId());
        if (duplicateExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "An appointment already exists for this patient, doctor, and date");
        }

        appointment.setAppointmentDate(appointmentDate);
        appointment.setReason(reason);
        appointment.setStatus(status);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
    }

    private AppointmentDto toDto(Appointment appointment) {
        AppointmentDto response = new AppointmentDto();
        response.setId(appointment.getId());
        response.setAppointmentDate(appointment.getAppointmentDate());
        response.setReason(appointment.getReason());
        response.setStatus(appointment.getStatus());
        response.setDoctorId(appointment.getDoctor().getId());
        response.setPatientId(appointment.getPatient().getId());
        return response;
    }
}