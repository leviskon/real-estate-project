package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.apartmentComplex.ApartmentComplexCreateUpdateRequest;
import com.real_estate.main.services.apartmentComplex.ApartmentComplexService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/apartment-complex")
@RequiredArgsConstructor
public class ApartmentComplexController {
    private final ApartmentComplexService apartmentComplexService;

    @PostMapping
    public ResponseEntity<?> createApartmentComplex(@RequestBody ApartmentComplexCreateUpdateRequest request){
        return new ResponseEntity<>(apartmentComplexService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateApartmentComplex(@PathVariable Long id, @RequestBody ApartmentComplexCreateUpdateRequest request){
        return new ResponseEntity<>(apartmentComplexService.updateById(id, request), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApartmentComplex(@PathVariable Long id){
        return new ResponseEntity<>(apartmentComplexService.delete(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getApartmentComplexById(@PathVariable Long id){
        return new ResponseEntity<>(apartmentComplexService.getDtoById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getAllApartments(){
        return new ResponseEntity<>(apartmentComplexService.getAll(), HttpStatus.OK);
    }

}
