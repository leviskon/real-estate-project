package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.series.SeriesCreateUpdateRequest;
import com.real_estate.main.services.series.SeriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/series")
@RequiredArgsConstructor
public class SeriesController {
    private final SeriesService seriesService;

    @PostMapping
    public ResponseEntity<?> createSeries(@RequestBody SeriesCreateUpdateRequest request){
        return new ResponseEntity<>(seriesService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSeries(@PathVariable Long id, @RequestBody SeriesCreateUpdateRequest request){
        return new ResponseEntity<>(seriesService.updateById(id, request), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSeries(@PathVariable Long id){
        return new ResponseEntity<>(seriesService.delete(id), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSeriesById(@PathVariable Long id){
        return new ResponseEntity<>(seriesService.getDtoById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getAllSeries(){
        return new ResponseEntity<>(seriesService.getAll(), HttpStatus.OK);
    }
}
