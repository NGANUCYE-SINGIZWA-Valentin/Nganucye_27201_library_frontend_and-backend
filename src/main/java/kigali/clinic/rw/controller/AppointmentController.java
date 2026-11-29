package kigali.clinic.rw.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.dto.AppointmentDto;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.service.AppointmentService;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> createAppointment(@RequestBody Appointment request) {
        Optional<Appointment> createdAppointment = appointmentService.createAppointment(request);
        if (createdAppointment.isEmpty()) {
            return ResponseEntity.badRequest().body("Appointment date cannot be in the past");
        } else {
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAppointment.get());
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateAppointmentStatus(@PathVariable UUID id,
                                                          @RequestParam AppointmentStatus status) {
        String message = appointmentService.updateAppointmentStatus(id, status);
        if (message.equals("Appointment status updated successfully")) {
            return ResponseEntity.ok(message);
        } else if (message.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } else {
            return ResponseEntity.badRequest().body(message);
        }
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<String> rescheduleAppointment(@PathVariable UUID id, @RequestParam String newDate) {
        String message = appointmentService.rescheduleAppointment(id, Date.valueOf(LocalDate.parse(newDate)));
        if (message.equals("Appointment rescheduled successfully")) {
            return ResponseEntity.ok(message);
        } else if (message.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } else if (message.equals("Doctor is already booked on that date")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        } else {
            return ResponseEntity.badRequest().body(message);
        }
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleAppointmentError(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

    @GetMapping
    public ResponseEntity<List<AppointmentDto>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/by-status")
    public ResponseEntity<List<Appointment>> getByStatus(@RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.findByStatus(status));
    }

    @GetMapping("/between")
    public ResponseEntity<List<Appointment>> getBetween(@RequestParam String start, @RequestParam String end) {
        Date startDate = Date.valueOf(LocalDate.parse(start));
        Date endDate = Date.valueOf(LocalDate.parse(end));
        return ResponseEntity.ok(appointmentService.findBetween(startDate, endDate));
    }

    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> countByStatus() {
        return ResponseEntity.ok(appointmentService.countByStatus());
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelDoctorAppointmentsForDay(@RequestParam UUID doctorId,
                                                                  @RequestParam String date) {
        int count = appointmentService.cancelDoctorAppointmentsForDay(doctorId,
                Date.valueOf(LocalDate.parse(date)));
        return ResponseEntity.ok(count + " appointments cancelled");
    }

    @GetMapping("/page")
    public ResponseEntity<Page<Appointment>> getAppointmentPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "appointmentDate,desc") String sort) {
        String[] sortParts = sort.split(",", 2);
        Sort.Direction direction = sortParts.length == 2
                ? Sort.Direction.fromString(sortParts[1]) : Sort.Direction.ASC;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
        return ResponseEntity.ok(appointmentService.getAppointmentPage(pageable));
    }

    @DeleteMapping("/cancelled-before")
    public ResponseEntity<String> deleteCancelledBefore(@RequestParam String date) {
        int count = appointmentService.deleteCancelledBefore(Date.valueOf(LocalDate.parse(date)));
        return ResponseEntity.ok(count + " appointments deleted");
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDto> getAppointmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentDto> updateAppointment(@PathVariable UUID id,
                                                              @RequestBody AppointmentDto request) {
        return ResponseEntity.ok(appointmentService.updateAppointment(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable UUID id) {
        String message = appointmentService.deleteAppointment(id);
        if (message.equals("Appointment deleted successfully")) {
            return ResponseEntity.noContent().build();
        } else if (message.equals("That appointment has prescriptions, delete them first")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
    }
}