package kigali.clinic.rw.repository;

import kigali.clinic.rw.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    Optional<Patient> findByFirstNameAndLastNameAndDateOfBirth(String firstName, String lastName, java.sql.Date dateOfBirth);

        boolean existsBySsNumber(String ssNumber);

    List<Patient> findByLastNameIgnoreCaseOrderByFirstNameAsc(String lastName);

    @Query("""
            SELECT DISTINCT a.patient
            FROM Appointment a
            WHERE a.doctor.id = :doctorId
            """)
    List<Patient> findDistinctPatientsByDoctorId(@Param("doctorId") UUID doctorId);

    @Query("""
            SELECT p
            FROM Patient p JOIN p.appointments a
            GROUP BY p
            HAVING COUNT(a) >= :minimum
            ORDER BY COUNT(a) DESC
            """)
    List<Patient> findFrequentPatients(@Param("minimum") long minimum);
}