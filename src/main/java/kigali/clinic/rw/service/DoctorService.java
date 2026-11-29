package kigali.clinic.rw.service;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service 
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final SpecializationRepository specializationRepository;
    private final OfficeRepository officeRepository;

    public DoctorService(DoctorRepository doctorRepository, SpecializationRepository specializationRepository,
                         OfficeRepository officeRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.specializationRepository = specializationRepository;
        this.officeRepository = officeRepository;
    }

    public Doctor saveDoctor(Doctor doctor) {
        Optional<Doctor> existingDoctor = doctorRepository.findByFirstNameAndLastNameAndDateOfBirth(
                doctor.getFirstName(), doctor.getLastName(), doctor.getDateOfBirth());
        if (existingDoctor.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Doctor with this name and date of birth already exists");
        }
        if (doctor.getOffice() != null && doctorRepository.existsByOffice(doctor.getOffice())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "This office is already assigned to another doctor");
        }
        return doctorRepository.save(doctor);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public List<Doctor> findBySpecializationName(String name) {
        return doctorRepository.findBySpecializationNameIgnoreCase(name);
    }

    public List<Doctor> findDoctorsWithoutOffice() {
        return doctorRepository.findDoctorsWithoutOffice();
    }

    public List<Doctor> searchByName(String name) {
        return doctorRepository.searchByName(name);
    }

    public List<Object[]> getWorkload(java.sql.Date start, java.sql.Date end) {
        return doctorRepository.findDoctorWorkload(AppointmentStatus.COMPLETED, start, end);
    }

    public Optional<List<Appointment>> getAgenda(UUID doctorId, java.sql.Date date) {
        if (doctorRepository.findById(doctorId).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepository.findByDoctorIdAndAppointmentDateAndStatusNot(
                doctorId, date, kigali.clinic.rw.domain.AppointmentStatus.CANCELLED));
    }

    public Doctor getDoctorById(UUID id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        if (doctor.isPresent()) {
            return doctor.get();
        } else {
            throw new RuntimeException("Doctor not found with id: " + id);
        }
    }

    public Doctor updateDoctor(UUID id, Doctor updatedDoctor) {
        Doctor existing = getDoctorById(id);
        existing.setFirstName(updatedDoctor.getFirstName());
        existing.setLastName(updatedDoctor.getLastName());
        existing.setDateOfBirth(updatedDoctor.getDateOfBirth());
        return doctorRepository.save(existing);
    }

    @Transactional
    public void assignSpecializations(UUID doctorId, List<UUID> specializationIds) {
        Doctor doctor = getDoctorById(doctorId);
        for (UUID specializationId : specializationIds) {
            Specialization specialization = specializationRepository.findById(specializationId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Specialization not found with id: " + specializationId));
            if (!doctor.getSpecializations().contains(specialization)) {
                doctor.getSpecializations().add(specialization);
            }
        }
        doctorRepository.save(doctor);
    }

    @Transactional
    public String addSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        if (doctorResult.isEmpty()) {
            return "The doctor with that id does not exist";
        }

        Optional<Specialization> specializationResult = specializationRepository.findById(specializationId);
        if (specializationResult.isEmpty()) {
            return "That specialization does not exist";
        }

        Doctor doctor = doctorResult.get();
        Specialization specialization = specializationResult.get();
        if (doctor.getSpecializations().contains(specialization)) {
            return "The doctor already has that specialization";
        }

        doctor.getSpecializations().add(specialization);
        doctorRepository.save(doctor);
        return "Specialization added to the doctor";
    }

    @Transactional
    public String removeSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        if (doctorResult.isEmpty()) {
            return "The doctor with that id does not exist";
        }

        Optional<Specialization> specializationResult = specializationRepository.findById(specializationId);
        if (specializationResult.isEmpty()) {
            return "That specialization does not exist";
        }

        Doctor doctor = doctorResult.get();
        Specialization specialization = specializationResult.get();
        if (!doctor.getSpecializations().contains(specialization)) {
            return "The doctor does not have that specialization";
        }

        doctor.getSpecializations().remove(specialization);
        doctorRepository.save(doctor);
        return "Specialization removed from the doctor";
    }

    public void assignOffice(UUID doctorId, int officeNumber) {
        Doctor doctor = getDoctorById(doctorId);
        Office office = officeRepository.findByOfficeNumber(officeNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Office not found with number: " + officeNumber));
        if (doctorRepository.existsByOfficeAndIdNot(office, doctorId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This office is already assigned to another doctor");
        }
        doctor.setOffice(office);
        doctorRepository.save(doctor);
    }

    @Transactional
    public String changeOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> doctorResult = doctorRepository.findById(doctorId);
        if (doctorResult.isEmpty()) {
            return "The doctor with that id does not exist";
        }

        Optional<Office> officeResult = officeRepository.findByOfficeNumber(officeNumber);
        if (officeResult.isEmpty()) {
            return "The office with that office number does not exist";
        }

        Doctor doctor = doctorResult.get();
        Office office = officeResult.get();
        if (doctorRepository.existsByOfficeAndIdNot(office, doctorId)) {
            return "That office is taken by other doctor";
        }

        doctor.setOffice(office);
        doctorRepository.save(doctor);
        return "Office changed successfully";
    }

    public void deleteDoctor(UUID id) {
        Doctor existing = getDoctorById(id);
        doctorRepository.delete(existing);
    }
}