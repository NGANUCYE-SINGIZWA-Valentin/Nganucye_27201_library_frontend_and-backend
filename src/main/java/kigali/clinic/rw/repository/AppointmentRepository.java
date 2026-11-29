package kigali.clinic.rw.repository;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
	boolean existsByPatientAndDoctorAndAppointmentDate(Patient patient, Doctor doctor,
													   java.sql.Date appointmentDate);

	boolean existsByPatientAndDoctorAndAppointmentDateAndIdNot(Patient patient, Doctor doctor,
															   java.sql.Date appointmentDate, UUID id);

    List<Appointment> findByDoctorIdAndStatusOrderByAppointmentDateAsc(UUID doctorId, AppointmentStatus status);

    List<Appointment> findByDoctorIdAndAppointmentDateAndStatusNot(UUID doctorId, Date appointmentDate,
                                                                    AppointmentStatus status);

        List<Appointment> findByPatient_SsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            String ssNumber, Date today, List<AppointmentStatus> statuses);

            long countByAppointmentDate(Date appointmentDate);

            long countByStatus(AppointmentStatus status);

    @Query("""
	    SELECT a FROM Appointment a
	    WHERE a.status = :status AND a.appointmentDate = :day
	    """)
    List<Appointment> findByStatusOnDay(@Param("status") AppointmentStatus status,
					@Param("day") Date day);

    @Query("""
	    SELECT a FROM Appointment a
	    WHERE LOWER(a.reason) LIKE LOWER(CONCAT('%', :keyword, '%'))
	    ORDER BY a.appointmentDate
	    """)
    List<Appointment> searchByReason(@Param("keyword") String keyword);

    @Query("""
        SELECT a.patient.firstName, a.doctor.firstName, a.appointmentDate
        FROM Appointment a
        WHERE a.status = :status AND a.appointmentDate < :today
        """)
    List<Object[]> findPendingPastAppointments(@Param("status") AppointmentStatus status,
            @Param("today") Date today);

    @Query("""
        SELECT d, COUNT(a)
        FROM Appointment a JOIN a.doctor d
        GROUP BY d
        ORDER BY COUNT(a) DESC
        """)
    List<Object[]> countAppointmentsPerDoctor();

    @Query("""
        SELECT a
        FROM Appointment a
        JOIN a.doctor d
        JOIN d.specializations s
        WHERE s.name = :specializationName
        """)
    List<Appointment> findAppointmentsBySpecializationName(@Param("specializationName") String specializationName);

    Page<Appointment> findByDoctorId(UUID doctorId, Pageable pageable);

    boolean existsByDoctorAndAppointmentDateAndStatusNot(Doctor doctor, Date appointmentDate,
                                                         AppointmentStatus status);

    boolean existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(Doctor doctor, Date appointmentDate,
                                                                 AppointmentStatus status, UUID id);

    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(Date start, Date end);

    @Query("""
        SELECT a.status, COUNT(a)
        FROM Appointment a
        GROUP BY a.status
        """)
    List<Object[]> countAppointmentsByStatus();

    @Query("""
        SELECT o.name, o.officeNumber, COUNT(a)
        FROM Appointment a JOIN a.doctor d JOIN d.office o
        GROUP BY o.id, o.name, o.officeNumber
        ORDER BY COUNT(a) DESC
        """)
    List<Object[]> findBusiestOffice(Pageable pageable);

    @Modifying
    @Query("""
        UPDATE Appointment a
        SET a.status = :cancelledStatus
        WHERE a.doctor.id = :doctorId
          AND a.appointmentDate = :date
          AND a.status <> :completedStatus
        """)
    int cancelDoctorAppointmentsForDay(@Param("doctorId") UUID doctorId,
                                       @Param("date") Date date,
                                       @Param("cancelledStatus") AppointmentStatus cancelledStatus,
                                       @Param("completedStatus") AppointmentStatus completedStatus);

    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.status = :status AND a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("status") AppointmentStatus status, @Param("date") Date date);
}