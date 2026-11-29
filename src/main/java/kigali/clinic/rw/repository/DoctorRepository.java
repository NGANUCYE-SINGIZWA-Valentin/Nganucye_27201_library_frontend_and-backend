package kigali.clinic.rw.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.sql.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Office;

public interface DoctorRepository extends JpaRepository<Doctor,UUID> {
	Optional<Doctor> findByFirstNameAndLastNameAndDateOfBirth(String firstName, String lastName, java.sql.Date dateOfBirth);
	boolean existsByOffice(Office office);
	boolean existsByOfficeAndIdNot(Office office, UUID id);
	List<Doctor> findBySpecializationsName(String specializationName);

	@Query("""
		SELECT DISTINCT d
		FROM Doctor d JOIN d.specializations s
		WHERE LOWER(s.name) = LOWER(:name)
		""")
	List<Doctor> findBySpecializationNameIgnoreCase(@Param("name") String name);

	@Query("""
		SELECT d
		FROM Doctor d
		WHERE d.office IS NULL
		ORDER BY d.lastName ASC
		""")
	List<Doctor> findDoctorsWithoutOffice();

	@Query("""
			SELECT d
			FROM Doctor d
			WHERE LOWER(d.firstName) LIKE LOWER(CONCAT('%', :name, '%'))
			   OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :name, '%'))
			ORDER BY d.lastName ASC
			""")
	List<Doctor> searchByName(@Param("name") String name);

	@Query("""
			SELECT d.firstName, d.lastName, COUNT(a)
			FROM Appointment a JOIN a.doctor d
			WHERE a.status = :status AND a.appointmentDate BETWEEN :start AND :end
			GROUP BY d.id, d.firstName, d.lastName
			ORDER BY COUNT(a) DESC
			""")
	List<Object[]> findDoctorWorkload(@Param("status") AppointmentStatus status,
									  @Param("start") Date start,
									  @Param("end") Date end);
}
