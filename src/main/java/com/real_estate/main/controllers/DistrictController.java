package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.district.DistrictCreateUpdateRequest;
import com.real_estate.main.services.district.DistrictService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/district")
@RequiredArgsConstructor
public class DistrictController {

    private final DistrictService districtService;

    @PostMapping
    public ResponseEntity<?> createDistrict(@RequestBody DistrictCreateUpdateRequest request){
        return new ResponseEntity<>(districtService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDistrict(@PathVariable Long id, @RequestBody DistrictCreateUpdateRequest request){
        return new ResponseEntity<>(districtService.updateById(id, request), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDistrict(@PathVariable Long id){
        return new ResponseEntity<>(districtService.delete(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDistrictById(@PathVariable Long id){
        return new ResponseEntity<>(districtService.getDtoById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getAllDistricts(){
        return new ResponseEntity<>(districtService.getAll(), HttpStatus.OK);
    }
}
