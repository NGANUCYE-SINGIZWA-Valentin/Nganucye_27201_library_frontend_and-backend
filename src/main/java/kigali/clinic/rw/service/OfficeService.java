package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service 
public class OfficeService {

    private final OfficeRepository officeRepo;
    private final AppointmentRepository appointmentRepository;

    public OfficeService(OfficeRepository officeRepo, AppointmentRepository appointmentRepository) {
        this.officeRepo = officeRepo;
      this.appointmentRepository = appointmentRepository;
    }

   public String saveOffice(Office office){

    Optional<Office> getOneOffice = officeRepo.findByOfficeNumber(office.getOfficeNumber());
      if(getOneOffice.isPresent()){
          return "Office with this number "+office.getOfficeNumber()+ " Office already exists";
      }

      officeRepo.save(office);
      return "saved successfully";
   }

    public List<Office> getAllOffices(){
      return officeRepo.findAll();
    }

    public List<Office> getFreeOffices() {
      return officeRepo.findFreeOffices();
    }

    public Optional<Object[]> getBusiestOffice() {
      return appointmentRepository.findBusiestOffice(PageRequest.of(0, 1)).stream().findFirst();
    }
   

   public boolean deleteOneOffice(int officeNumber){
      Optional<Office> office = officeRepo.findByOfficeNumber(officeNumber);
      if (office.isEmpty()) {
        return false;
      }

      officeRepo.deleteById(office.get().getId());
      return true;
   }



}
