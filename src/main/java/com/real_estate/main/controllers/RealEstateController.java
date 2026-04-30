package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.realEstate.RealEstateCreateRequest;
import com.real_estate.main.models.requests.realEstate.RealEstateUpdateRequest;
import com.real_estate.main.services.realEstate.RealEstateCommunicationService;
import com.real_estate.main.services.realEstate.RealEstateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/real-estate")
public class RealEstateController {
    private final RealEstateService realEstateService;
    private final RealEstateCommunicationService realEstateCommunicationService;

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> createRealEstate(
            @RequestPart(value = "images", required = false) MultipartFile[] images,
            @RequestPart("createRealEstate") RealEstateCreateRequest request
    ) {
        System.out.println(images);
        return new ResponseEntity<>(realEstateService.create(request, images), HttpStatus.CREATED);
    }

    @PutMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE}, path = "/{id}")
    public ResponseEntity<?> updateRealEstate(
            @PathVariable Long id,
            @RequestPart(value = "images", required = false) MultipartFile[] images,
            @RequestPart(value = "updateRealEstate", required = false) RealEstateUpdateRequest request
    ) {
        return new ResponseEntity<>(realEstateService.updateById(id, request, images), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRealEstateById(@PathVariable Long id) {
        return new ResponseEntity<>(realEstateService.getDtoById(id), HttpStatus.OK);
    }

    @GetMapping("/{id}/spec")
    public ResponseEntity<?> getRealEstateByIdForEmployee(@PathVariable Long id) {
        return new ResponseEntity<>(realEstateService.getDtoByIdForEmployee(id), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRealEstateById(@PathVariable Long id) {
        return new ResponseEntity<>(realEstateService.delete(id), HttpStatus.OK);
    }

    @DeleteMapping("/{id}/del")
    public ResponseEntity<?> deleteRealEstateByIdFull(@PathVariable Long id) {
        return new ResponseEntity<>(realEstateService.deleteFromDb(id), HttpStatus.OK);
    }

    @PutMapping("/{id}/resume")
    public ResponseEntity<?> resumeRealEstateById(@PathVariable Long id) {
        return new ResponseEntity<>(realEstateService.resume(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(value = "type", required = false) String type,
                                    @RequestParam(value = "dealType", required = false) String dealType,
                                    @RequestParam(value = "subDistricts", required = false) List<Long> subDistricts,
                                    @RequestParam(value = "minPrice", required = false) Float minPrice, @RequestParam(value = "maxPrice", required = false) Float maxPrice,
                                    @RequestParam(value = "series", required = false) List<Long> series,
                                    @RequestParam(value = "apartmentComplexes", required = false) List<Long> apartmentComplexes,
                                    @RequestParam(value = "roomsAmount", required = false) List<Integer> roomsAmount,
                                    @RequestParam(value = "commercialRealEstateTypes", required = false) List<String> commercialRealEstateTypes,
                                    @RequestParam(value = "realEstateStates", required = false) List<String> realEstateStates,
                                    @RequestParam(value = "minArea", required = false) Float minArea,
                                    @RequestParam(value = "maxArea", required = false) Float maxArea,
                                    @RequestParam(value = "minPlotArea", required = false) Float minPlotArea,
                                    @RequestParam(value = "maxPlotArea", required = false) Float maxPlotArea,
                                    @RequestParam(value = "search", required = false) String search,
                                    @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                    @RequestParam(value = "isDeleted", required = false) Boolean isDeleted,
                                    @RequestParam(value = "columnName", required = false, defaultValue = "")String columnName,
                                    @RequestParam(value = "orderType", required = false) String orderType,
                                    @RequestParam(value = "agentId", required = false) Long agentId
    ) {
        return new ResponseEntity<>(realEstateService.getAll(
                type, dealType, subDistricts, minPrice, maxPrice,
                series, apartmentComplexes, roomsAmount, commercialRealEstateTypes, realEstateStates,
                minArea, maxArea, minPlotArea, maxPlotArea, search, page, isDeleted, columnName, orderType, agentId), HttpStatus.OK);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getAllMy(@RequestParam(value = "type", required = false) String type,
                                    @RequestParam(value = "dealType", required = false) String dealType,
                                    @RequestParam(value = "subDistricts", required = false) List<Long> subDistricts,
                                    @RequestParam(value = "minPrice", required = false) Float minPrice, @RequestParam(value = "maxPrice", required = false) Float maxPrice,
                                    @RequestParam(value = "series", required = false) List<Long> series,
                                    @RequestParam(value = "apartmentComplexes", required = false) List<Long> apartmentComplexes,
                                    @RequestParam(value = "roomsAmount", required = false) List<Integer> roomsAmount,
                                    @RequestParam(value = "commercialRealEstateTypes", required = false) List<String> commercialRealEstateTypes,
                                    @RequestParam(value = "realEstateStates", required = false) List<String> realEstateStates,
                                    @RequestParam(value = "minArea", required = false) Float minArea,
                                    @RequestParam(value = "maxArea", required = false) Float maxArea,
                                    @RequestParam(value = "minPlotArea", required = false) Float minPlotArea,
                                    @RequestParam(value = "maxPlotArea", required = false) Float maxPlotArea,
                                    @RequestParam(value = "search", required = false) String search,
                                    @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                    @RequestParam(value = "isDeleted", required = false) Boolean isDeleted,
                                    @RequestParam(value = "columnName", required = false, defaultValue = "")String columnName,
                                    @RequestParam(value = "orderType", required = false) String orderType
    ) {
        return new ResponseEntity<>(realEstateService.getMyRealEstate(
                type, dealType, subDistricts, minPrice, maxPrice,
                series, apartmentComplexes, roomsAmount, commercialRealEstateTypes, realEstateStates,
                minArea, maxArea, minPlotArea, maxPlotArea, search, page, isDeleted, columnName, orderType), HttpStatus.OK);
    }

    @GetMapping("/count")
    public ResponseEntity<?> count(@RequestParam(value = "type", required = false) String type,
                                    @RequestParam(value = "dealType", required = false) String dealType,
                                    @RequestParam(value = "subDistricts", required = false) List<Long> subDistricts,
                                    @RequestParam(value = "minPrice", required = false) Float minPrice, @RequestParam(value = "maxPrice", required = false) Float maxPrice,
                                    @RequestParam(value = "series", required = false) List<Long> series,
                                    @RequestParam(value = "apartmentComplexes", required = false) List<Long> apartmentComplexes,
                                    @RequestParam(value = "roomsAmount", required = false) List<Integer> roomsAmount,
                                    @RequestParam(value = "commercialRealEstateTypes", required = false) List<String> commercialRealEstateTypes,
                                    @RequestParam(value = "realEstateStates", required = false) List<String> realEstateStates,
                                    @RequestParam(value = "minArea", required = false) Float minArea,
                                    @RequestParam(value = "maxArea", required = false) Float maxArea,
                                    @RequestParam(value = "minPlotArea", required = false) Float minPlotArea,
                                    @RequestParam(value = "maxPlotArea", required = false) Float maxPlotArea,
                                    @RequestParam(value = "search", required = false) String search,
                                    @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                    @RequestParam(value = "isDeleted", required = false) Boolean isDeleted,
                                    @RequestParam(value = "columnName", required = false, defaultValue = "")String columnName,
                                    @RequestParam(value = "orderType", required = false) String orderType,
                                    @RequestParam(value = "agentId", required = false) Long agentId,
                                   @RequestParam(value = "isMy", required = false) Boolean isMy
    ) {
        return new ResponseEntity<>(realEstateService.countRecords(
                type, dealType, subDistricts, minPrice, maxPrice,
                series, apartmentComplexes, roomsAmount, commercialRealEstateTypes, realEstateStates,
                minArea, maxArea, minPlotArea, maxPlotArea, search, page, isDeleted, columnName, orderType, agentId, isMy), HttpStatus.OK);
    }

    @DeleteMapping("/communication/{id}")
    public ResponseEntity<?> deleteRealEstateCommunication(@PathVariable Long id){
        return new ResponseEntity<>(realEstateCommunicationService.delete(id), HttpStatus.OK);
    }

    @DeleteMapping("/image")
    public ResponseEntity<?> deleteImage(@RequestParam("realEstateId") Long realEstateId, @RequestParam("imageId") Long imageId){
        return new ResponseEntity<>(realEstateService.deleteRealEstateImage(realEstateId, imageId), HttpStatus.OK);
    }

    @GetMapping("/img")
    public void getImage(@RequestParam("realEstateId") Long realEstateId, @RequestParam("imageName") String imageName, HttpServletResponse response) throws IOException {
        InputStream inputStream = realEstateService.getImage(realEstateId, imageName);
        response.setContentType(MediaType.IMAGE_JPEG_VALUE);
        StreamUtils.copy(inputStream, response.getOutputStream());
    }

    @GetMapping("/histories")
    public ResponseEntity<?> getChangeHistories(@RequestParam(defaultValue = "0") Integer page){
        return new ResponseEntity<>(realEstateService.getHistoryChanges(page), HttpStatus.OK);
    }
}
