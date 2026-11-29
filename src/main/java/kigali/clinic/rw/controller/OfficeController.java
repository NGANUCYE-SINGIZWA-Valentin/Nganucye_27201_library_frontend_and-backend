package kigali.clinic.rw.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping (value = {"/api/office", "/api/offices"})
public class OfficeController {

    private final OfficeService officeService;

    public OfficeController(OfficeService officeService) {
        this.officeService = officeService;
    }

    @GetMapping
    public ResponseEntity<List<Office>> getAllOffices(){
      return new ResponseEntity<>(officeService.getAllOffices(), HttpStatus.OK);
    }

    @GetMapping("/free")
    public ResponseEntity<List<Office>> getFreeOffices() {
      return ResponseEntity.ok(officeService.getFreeOffices());
    }

    @GetMapping("/busiest")
    public ResponseEntity<Object> getBusiestOffice() {
      Optional<Object[]> busiestOffice = officeService.getBusiestOffice();
      return busiestOffice.<ResponseEntity<Object>>map(ResponseEntity::ok)
          .orElseGet(() -> ResponseEntity.ok("No appointments yet"));
    }

    
     @PostMapping(value="/save", consumes = MediaType.APPLICATION_JSON_VALUE, 
        produces = MediaType.APPLICATION_JSON_VALUE
     )
    public ResponseEntity<?> saveOffice(@RequestBody Office office){
        
      String returnedMessage =  officeService.saveOffice(office);

      if (returnedMessage.equalsIgnoreCase("saved successfully")){
        return new ResponseEntity<>(returnedMessage,HttpStatus.CREATED );
      }
      
      
        return new ResponseEntity<>(returnedMessage,HttpStatus.CONFLICT );
    }

    @DeleteMapping("/delete/{officeNumber}")
    public ResponseEntity<String> deleteOffice(@PathVariable int officeNumber) {
      if (officeService.deleteOneOffice(officeNumber)) {
        return ResponseEntity.ok("Office " + officeNumber + " deleted successfully");
      }

      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body("No office found with number " + officeNumber);
    }
}
