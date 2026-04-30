package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.district.SubDistrictCreateUpdateRequest;
import com.real_estate.main.services.district.SubDistrictService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sub-district")
@RequiredArgsConstructor
public class SubDistrictController {
    private final SubDistrictService subDistrictService;

    @PostMapping
    public ResponseEntity<?> createSubDistrict(@RequestBody SubDistrictCreateUpdateRequest request){
        return new ResponseEntity<>(subDistrictService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSubDistrict(@PathVariable Long id, @RequestBody SubDistrictCreateUpdateRequest request){
        return new ResponseEntity<>(subDistrictService.updateById(id, request), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSubDistrict(@PathVariable Long id){
        return new ResponseEntity<>(subDistrictService.delete(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSubDistrictById(@PathVariable Long id){
        return new ResponseEntity<>(subDistrictService.getDtoById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getAllSubDistricts(){
        return new ResponseEntity<>(subDistrictService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/by-district/{districtId}")
    public ResponseEntity<?> getAllSubDistrictsByDistrict(@PathVariable Long districtId){
        return new ResponseEntity<>(subDistrictService.getAllByDistrict(districtId), HttpStatus.OK);
    }
}
