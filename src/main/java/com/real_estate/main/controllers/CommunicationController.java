package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.communication.CommunicationCreateUpdateRequest;
import com.real_estate.main.services.communication.CommunicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/communication")
@RequiredArgsConstructor
public class CommunicationController {
    private final CommunicationService communicationService;

    @PostMapping
    public ResponseEntity<?> createCommunication(@RequestBody CommunicationCreateUpdateRequest request){
        return new ResponseEntity<>(communicationService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCommunication(@PathVariable Long id, @RequestBody CommunicationCreateUpdateRequest request){
        return new ResponseEntity<>(communicationService.updateById(id, request), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCommunication(@PathVariable Long id){
        return new ResponseEntity<>(communicationService.delete(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCommunicationById(@PathVariable Long id){
        return new ResponseEntity<>(communicationService.getDtoById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getAllCommunications(){
        return new ResponseEntity<>(communicationService.getAll(), HttpStatus.OK);
    }
}
