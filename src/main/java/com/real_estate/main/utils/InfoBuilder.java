package com.real_estate.main.utils;

import com.real_estate.main.models.dtos.RealEstateShortDTO;
import com.real_estate.main.models.dtos.RealEstateShortWithImgDTO;
import com.real_estate.main.models.dtos.RealtorAgentDataDTO;
import com.real_estate.main.models.entities.*;
import com.real_estate.main.models.enums.RealEstateType;

import java.util.List;

public class InfoBuilder {
    public static RealEstateShortDTO buildInfo(RealEstate realEstate){
        StringBuilder info = new StringBuilder();
        info.append(realEstate.getType() + ", ");
        switch (realEstate.getType()) {
            case APARTMENT -> {
                Series series = realEstate.getSeries();
                info.append(series != null ? series.getName() + ", " : "");
                info.append(realEstate.getRoomsAmount() + " ком, ");
                info.append(realEstate.getArea() + " м², ");
                info.append(realEstate.getFloor() + "/" + realEstate.getFloorAmount() + ", ");
                info.append(realEstate.getState() != null ? "Сост: " + realEstate.getState().toString() + ", ": ", ");
            }
            case HOUSE -> {
                info.append(realEstate.getRoomsAmount() + " ком, ");
                info.append(realEstate.getPlotArea() + " соток, ");
                info.append(realEstate.getState() != null ? "Сост: " + realEstate.getState().toString() + ", " : ", ");
            }
            case COMMERCIAL -> {
                info.append(realEstate.getCommercialRealEstateType() + ", ");
                info.append(realEstate.getArea() + " м², ");
                info.append(realEstate.getFloor() + "/" + realEstate.getFloorAmount() + ", ");
                info.append(realEstate.getState() != null ? "Сост: " + realEstate.getState().toString() + ", " : "");
            }
            case PLOT -> {
                info.append(realEstate.getPlotArea() + " соток, ");
            }
        }
        info.append("$" + realEstate.getPrice());

        RealEstateShortDTO realEstateShortDTO = new RealEstateShortDTO();
        realEstateShortDTO.setInfo(info.toString());
        realEstateShortDTO.setStatus(realEstate.getStatus().toString());

        SubDistrict subDistrict = realEstate.getSubDistrict();
        realEstateShortDTO.setAddress(subDistrict.getDistrict().getName() + ", " + subDistrict.getName() + (realEstate.getAddress() != null ? ", " + realEstate.getAddress() : ""));

        User realtor = realEstate.getRealtor();
        realEstateShortDTO.setRealtor(new RealtorAgentDataDTO(realtor.getId(), realtor.getFullName(), realtor.getPhoneNumber()));

        return realEstateShortDTO;
    }

    public static RealEstateShortWithImgDTO buildInfoWithImg(RealEstate realEstate){
        StringBuilder info = new StringBuilder();
        switch (realEstate.getType()) {
            case APARTMENT -> {
                Series series = realEstate.getSeries();
                info.append(series != null ? series.getName() + ", " : "");
                info.append(realEstate.getRoomsAmount() + " ком, ");
                info.append(realEstate.getArea() + " м², ");
                info.append(realEstate.getFloor() + "/" + realEstate.getFloorAmount() + ", ");
                info.append(realEstate.getState() != null ? "Сост: " + realEstate.getState() : "");
            }
            case HOUSE -> {
                info.append(realEstate.getRoomsAmount() + " ком, ");
                info.append(realEstate.getPlotArea() + " соток, ");
                info.append(realEstate.getState() != null ? "Сост: " + realEstate.getState() : "");
            }
            case COMMERCIAL -> {
                info.append(realEstate.getCommercialRealEstateType() + ", ");
                info.append(realEstate.getArea() + " м², ");
                info.append(realEstate.getFloor() + "/" + realEstate.getFloorAmount() + ", ");
                info.append(realEstate.getState() != null ? "Сост: " + realEstate.getState() : "");
            }
            case PLOT -> {
                info.append(realEstate.getPlotArea() + " соток");
            }
        }
        RealEstateShortWithImgDTO realEstateShortWithImgDTO = new RealEstateShortWithImgDTO();
        realEstateShortWithImgDTO.setId(realEstate.getId());
        realEstateShortWithImgDTO.setType(realEstate.getType().toString());
        realEstateShortWithImgDTO.setInfo(info.toString());
        realEstateShortWithImgDTO.setIsDeleted(realEstate.getIsDeleted());
        realEstateShortWithImgDTO.setStatus(realEstate.getStatus().toString());

        SubDistrict subDistrict = realEstate.getSubDistrict();
        realEstateShortWithImgDTO.setAddress(subDistrict.getDistrict().getName() + ", " + subDistrict.getName() + (realEstate.getAddress() != null ? ", " + realEstate.getAddress() : ""));

        User realtor = realEstate.getRealtor();
        realEstateShortWithImgDTO.setPrice(realEstate.getPrice());
        realEstateShortWithImgDTO.setRealtor(new RealtorAgentDataDTO(realtor.getId(), realtor.getFullName(), realtor.getPhoneNumber()));

        List<RealEstateImage> realEstateImages = realEstate.getRealEstateImageList();
        if (realEstateImages != null && !realEstateImages.isEmpty()){
            realEstateShortWithImgDTO.setImage(String.format("?realEstateId=%s&imageName=%s", realEstate.getId(), realEstateImages.get(0).getSrc()));
        }

        return realEstateShortWithImgDTO;
    }
}
