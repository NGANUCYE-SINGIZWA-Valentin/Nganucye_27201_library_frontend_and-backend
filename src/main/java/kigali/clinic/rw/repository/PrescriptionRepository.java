package kigali.clinic.rw.repository;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
	List<Prescription> findByAppointment(Appointment appointment);

    boolean existsByAppointment(Appointment appointment);

	@Query("""
			SELECT p
			FROM Prescription p
			WHERE p.appointment.patient.ssNumber = :ssNumber
			ORDER BY p.issuedDate DESC
			""")
	List<Prescription> findPatientPrescriptionHistory(@Param("ssNumber") String ssNumber);

	@Query("""
			SELECT p.medicineName, COUNT(p)
			FROM Prescription p
			GROUP BY p.medicineName
			ORDER BY COUNT(p) DESC
			""")
	List<Object[]> findTopMedicines();
}