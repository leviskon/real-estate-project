package com.real_estate.main.services.realEstate.impl;

import com.real_estate.main.exceptions.impl.PermissionForbiddenException;
import com.real_estate.main.exceptions.impl.ResourceDuplicateException;
import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.*;
import com.real_estate.main.models.entities.*;
import com.real_estate.main.models.enums.*;
import com.real_estate.main.models.mappers.RealEstateCommunicationMapper;
import com.real_estate.main.models.requests.realEstate.RealEstateCreateRequest;
import com.real_estate.main.models.requests.realEstate.RealEstateUpdateRequest;
import com.real_estate.main.repositories.RealEstateHistoryChangesRepository;
import com.real_estate.main.repositories.RealEstateImageRepository;
import com.real_estate.main.repositories.RealEstateRepository;
import com.real_estate.main.services.apartmentComplex.ApartmentComplexService;
import com.real_estate.main.services.communication.CommunicationService;
import com.real_estate.main.services.district.SubDistrictService;
import com.real_estate.main.services.realEstate.RealEstateService;
import com.real_estate.main.services.series.SeriesService;
import com.real_estate.main.services.user.UserService;
import com.real_estate.main.utils.InfoBuilder;
import com.real_estate.main.utils.KyrgyzPhoneValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RealEstateServiceImpl implements RealEstateService {
    private final RealEstateRepository realEstateRepository;
    private final RealEstateImageRepository realEstateImageRepository;
    private final RealEstateHistoryChangesRepository realEstateHistoryChangesRepository;
    private final UserService userService;
    private final static String uploadPath = System.getProperty("user.dir") + "/images";
    private final SubDistrictService subDistrictService;
    private final ApartmentComplexService apartmentComplexService;
    private final CommunicationService communicationService;
    private final SeriesService seriesService;


    @Override
    public RealEstateDTO create(RealEstateCreateRequest request, MultipartFile[] images) {
        checkForDuplicate(request);
        User me = userService.getMySelf();
        User realtor = null;
        if (me != null) {
            if (me.getRole() == Role.AGENT || me.getRole() == Role.HEAD) {
                realtor = me;
            } else {
                realtor = userService.getEntityById(request.getRealtorId());
            }
        }
        RealEstate realEstate = null;

        KyrgyzPhoneValidator.checkPhoneNumber(request.getOwnerPhone());
        if (request.getOwnerAdditionalPhone() != null && !request.getOwnerAdditionalPhone().isEmpty()){
            KyrgyzPhoneValidator.checkPhoneNumber(request.getOwnerAdditionalPhone());
        }

        RealEstate.RealEstateBuilder realEstateBuilder = RealEstate.builder()
                .type(request.getType())
                .dealType(request.getDealType() != null ? request.getDealType() : RealEstateDealType.SALE)
                .state(request.getState() != null ? request.getState() : null)
                .subDistrict(subDistrictService.getEntityById(request.getSubDistrictId()))
                .documentType(request.getDocumentType())
                .offerType(request.getOfferType() != null ? request.getOfferType() : OfferType.OWNER)
                .price(request.getPrice() != null && request.getPrice() >= 0 ? request.getPrice() : 0)
                .handPrice(request.getHandPrice() != null && request.getHandPrice() >= 0 ? request.getHandPrice() : request.getPrice())
                .paymentType(request.getPaymentType() != null ? request.getPaymentType() : PaymentType.CASH)
                .status(request.getStatus() != null ? request.getStatus() : RealEstateStatus.USUAL)
                .ownerFullName(request.getOwnerFullName())
                .ownerPhone(request.getOwnerPhone())
                .ownerAdditionalPhone(request.getOwnerAdditionalPhone())
                .address(request.getAddress())
                .videoLink(request.getVideoLink() != null ? request.getVideoLink() : "")
                .description(request.getDescription())
                .note(request.getNote())
                .realtor(realtor);

        switch (request.getType()) {
            case APARTMENT -> {
                realEstate = continueToCreateApartment(realEstateBuilder, request);
            }
            case HOUSE -> {
                realEstate = continueToCreateHouse(realEstateBuilder, request);
            }
            case COMMERCIAL -> {
                realEstate = continueToCreateCommercialRealEstate(realEstateBuilder, request);
            }
            case PLOT -> {
                realEstate = continueToCreatePlot(realEstateBuilder, request);
            }
        }

        realEstateRepository.save(realEstate);

        List<RealEstateCommunication> realEstateCommunications = new ArrayList<>();
        if (request.getCommunicationIds() != null) {
            if (!request.getCommunicationIds().isEmpty()) {
                for (Long communicationId : request.getCommunicationIds()) {
                    Communication communication = communicationService.getEntityById(communicationId);
                    realEstateCommunications.add(
                            RealEstateCommunication.builder()
                                    .realEstate(realEstate)
                                    .communication(communication)
                                    .build()
                    );
                }
            }
        }
        realEstate.setRealEstateCommunications(realEstateCommunications);

        List<RealEstateChangesHistory> realEstateChangesHistories = new ArrayList<>();
        RealEstateChangesHistory realEstateChangesHistory = RealEstateChangesHistory.builder()
                .action(RealEstateChangeAction.CREATED)
                .realEstate(realEstate)
                .oldData(realEstate.toString())
                .newData(realEstate.toString())
                .build();
        realEstateChangesHistories.add(realEstateChangesHistory);

        realEstate.setRealEstateChangesHistories(realEstateChangesHistories);

        StringBuilder imageErrors = new StringBuilder();
        if (images != null) {
            if (images.length > 0) {
                List<RealEstateImage> realEstateImages = new ArrayList<>();
                for (MultipartFile image : images) {
                    try {
                        saveImage(image, realEstate);
                        realEstateImages.add(RealEstateImage.builder()
                                .realEstate(realEstate)
                                .src(image.getOriginalFilename())
                                .build()
                        );
                    } catch (IOException e) {
                        imageErrors.append(image.getOriginalFilename() + " не удалось сохранить\n");
                    }
                    catch (ResourceDuplicateException rde){
                        imageErrors.append(rde.getMessage() + "\n");
                    }
                }
                if (!realEstateImages.isEmpty()) {
                    realEstate.setRealEstateImageList(realEstateImages);
                    realEstateRepository.save(realEstate);
                }
            }
        }


        RealEstateDTO realEstateDTO = toFullDTO(realEstate);
        realEstateDTO.setImageErrors(imageErrors.toString());
        return realEstateDTO;
    }

    @Override
    public RealEstateDTO updateById(Long id, RealEstateUpdateRequest request, MultipartFile[] images) {
        RealEstate realEstate = getEntityById(id);
        User me = userService.getMySelf();
        if (realEstate.getRealtor().equals(me) || me.getRole() == Role.ADMIN || me.getRole() == Role.HEAD) {
            StringBuilder oldData = new StringBuilder();
            StringBuilder newData = new StringBuilder();

            if(request != null){
                RealEstateState state = request.getState();
                Long seriesId = request.getSeriesId();
                Integer floorAmount = request.getFloorAmount();
                Integer floor = request.getFloor();
                Integer roomsAmount = request.getRoomsAmount();

                Float plotArea = request.getPlotArea();

                Float area = request.getArea();
                CommercialRealEstateType commercialRealEstateType = request.getCommercialRealEstateType();
                Long subDistrictId = request.getSubDistrictId();
                Long apartmentComplexId = request.getApartmentComplexId();
                RealEstateDocumentType documentType = request.getDocumentType();
                Float price = request.getPrice();
                Float handPrice = request.getHandPrice();
                RealEstateFurniture furniture = request.getFurniture();
                PaymentType paymentType = request.getPaymentType();
                RealEstateStatus realEstateStatus = request.getStatus();
                OfferType offerType = request.getOfferType();
                String ownerFullName = request.getOwnerFullName();
                String ownerPhoneNumber = request.getOwnerPhone();
                String ownerAdditionalPhoneNumber = request.getOwnerAdditionalPhone();
                String address = request.getAddress();
                String videoLink = request.getVideoLink();
                String description = request.getDescription();
                String note = request.getNote();
                List<Long> communicationsId = request.getCommunicationIds();

                if ((realEstate.getRealtor().equals(me) && me.getRole() == Role.HEAD) || me.getRole() == Role.ADMIN){
                    if (request.getRealtorId() != null){
                        User user = userService.getEntityById(request.getRealtorId());
                        if (user.getRole() != Role.HEAD){
                            realEstate.setRealtor(user);
                        }
                    }
                }

                if (state != null && realEstate.getState() != state) {
                    oldData.append("Сост: " + realEstate.getState() + ", ");
                    newData.append("Сост: " + state + ", ");
                    realEstate.setState(state);
                }
                switch (realEstate.getType()) {
                    case APARTMENT -> {
                        updateApartment(realEstate, seriesId, floorAmount, floor, roomsAmount, area, apartmentComplexId, furniture, oldData, newData);
                    }
                    case HOUSE -> {
                        updateHouse(realEstate, floorAmount, roomsAmount, area, plotArea, furniture, oldData, newData);
                    }
                    case COMMERCIAL -> {
                        updateCommercial(realEstate, commercialRealEstateType, floorAmount, floor, roomsAmount, area, plotArea, furniture, oldData, newData);
                    }
                    case PLOT -> {
                        updatePlot(realEstate, plotArea, oldData, newData);
                    }
                }
                if (subDistrictId != null){
                    SubDistrict subDistrict = realEstate.getSubDistrict();
                    if (subDistrict != null && !subDistrict.getId().equals(subDistrictId)){
                        SubDistrict newSubDistrict = subDistrictService.getEntityById(subDistrictId);
                        oldData.append(subDistrict.getName() + ", \n");
                        newData.append(newSubDistrict.getName() + ", \n");
                        realEstate.setSubDistrict(newSubDistrict);
                    }
                }
                if (documentType != null && realEstate.getDocumentType() != documentType){
                    oldData.append(realEstate.getDocumentType() + ", \n");
                    newData.append(documentType + ", \n");
                    realEstate.setDocumentType(documentType);
                }
                if (price != null && price > 0 && !price.equals(realEstate.getPrice())){
                    oldData.append(realEstate.getPrice() + "$, \n");
                    newData.append(price + "$, \n");
                    realEstate.setPrice(price);
                }
                if (handPrice != null && handPrice > 0 && !handPrice.equals(realEstate.getHandPrice())){
                    oldData.append("На руки: " + realEstate.getHandPrice() + "$, \n");
                    newData.append("На руки: " + handPrice + "$, \n");
                    realEstate.setHandPrice(handPrice);
                }
                if (paymentType != null && realEstate.getPaymentType() != paymentType){
                    oldData.append(realEstate.getPaymentType() + ", \n");
                    newData.append(paymentType + ", \n");
                    realEstate.setPaymentType(paymentType);
                }
                if (realEstateStatus != null && realEstate.getStatus() != realEstateStatus){
                    oldData.append(realEstate.getStatus() + ", \n");
                    newData.append(realEstateStatus + ", \n");
                    realEstate.setStatus(realEstateStatus);
                }
                if (offerType != null && realEstate.getOfferType() != offerType){
                    oldData.append("Тип предложения: " + realEstate.getOfferType() + ", \n");
                    newData.append("Тип предложения: " + offerType + ", \n");
                    realEstate.setOfferType(offerType);
                }
                if (ownerFullName != null && !ownerFullName.isEmpty() && !realEstate.getOwnerFullName().equals(ownerFullName)){
                    oldData.append("ФИО хоз.: "+ realEstate.getOwnerFullName() + ", \n");
                    newData.append("ФИО хоз.: "+ ownerFullName + ", \n");
                    realEstate.setOwnerFullName(ownerFullName);
                }
                if (ownerPhoneNumber != null && !ownerPhoneNumber.isEmpty() && !realEstate.getOwnerPhone().equals(ownerPhoneNumber)){
                    KyrgyzPhoneValidator.checkPhoneNumber(request.getOwnerPhone());
                    oldData.append("Тел. хоз.: "+ realEstate.getOwnerPhone() + ", \n");
                    newData.append("Тел. хоз.: "+ ownerPhoneNumber + ", \n");
                    realEstate.setOwnerPhone(ownerPhoneNumber);
                }
                if (ownerAdditionalPhoneNumber != null && !ownerAdditionalPhoneNumber.isEmpty() && !realEstate.getOwnerAdditionalPhone().equals(ownerAdditionalPhoneNumber)){
                    KyrgyzPhoneValidator.checkPhoneNumber(request.getOwnerAdditionalPhone());
                    oldData.append("Доп тел. хоз.: "+ realEstate.getOwnerAdditionalPhone() + ", \n");
                    newData.append("Доп тел. хоз.: "+ ownerAdditionalPhoneNumber + ", \n");
                    realEstate.setOwnerAdditionalPhone(ownerAdditionalPhoneNumber);
                }
                if (address != null && !address.isEmpty() && !realEstate.getAddress().equals(address)){
                    oldData.append("Адрес: " + realEstate.getAddress() + ", \n");
                    newData.append("Адрес: " + address + ", \n");
                    realEstate.setAddress(address);
                }
                if (videoLink != null && !videoLink.isEmpty() && !realEstate.getVideoLink().equals(videoLink)){
                    oldData.append("Видео: " + realEstate.getVideoLink() + ", \n");
                    newData.append("Видео: " + videoLink + ", \n");
                    realEstate.setVideoLink(videoLink);
                }
                if (description != null && !description.isEmpty() && !realEstate.getDescription().equals(description)){
                    oldData.append("Описание: " + realEstate.getDescription() + ", \n");
                    newData.append("Описание: " + description + ", \n");
                    realEstate.setDescription(description);
                }

                if (note != null && !note.isEmpty() && !realEstate.getNote().equals(note)) {
                    oldData.append("Примечание: " + realEstate.getNote() + ", \n");
                    newData.append("Примечание: " + note + ", \n");
                    realEstate.setNote(note);
                }

                if (communicationsId != null && !communicationsId.isEmpty()){
                    List<RealEstateCommunication> realEstateCommunications = new ArrayList<>();
                    String oldCommunications = "";

                    List<RealEstateCommunication> oldRealEstateCommunications = realEstate.getRealEstateCommunications();
                    List<Communication> oldComm = null;

                    if (oldRealEstateCommunications != null && !oldRealEstateCommunications.isEmpty()){
                        int size = oldRealEstateCommunications.size();
                        for (int i = 0; i < size - 1; i++){
                            oldCommunications += oldRealEstateCommunications.get(i).getCommunication().getName() + ", ";
                        }
                        oldCommunications += oldRealEstateCommunications.get(size - 1).getCommunication().getName();

                        oldComm = oldRealEstateCommunications.stream().map(RealEstateCommunication::getCommunication).collect(Collectors.toList());
                    }


                    String newCommunications = "";

                    int size = communicationsId.size();


                    for (int i = 0; i < size; i++){
                        Communication communication = communicationService.getEntityById(communicationsId.get(i));
                        if (oldComm != null && !oldComm.isEmpty()){
                            if (!oldComm.contains(communication)){
                                newCommunications += communication.getName() + ", ";
                                realEstateCommunications.add(
                                        RealEstateCommunication.builder()
                                                .realEstate(realEstate)
                                                .communication(communication)
                                                .build()
                                );
                            }
                        }
                        else {
                            newCommunications += communication.getName();
                            realEstateCommunications.add(
                                    RealEstateCommunication.builder()
                                            .realEstate(realEstate)
                                            .communication(communication)
                                            .build()
                            );
                        }
                    }
                    if (!newCommunications.isEmpty()){
                        oldData.append("Коммуникации: " + oldCommunications);
                        newData.append("Коммуникации: " + oldCommunications + ", " + newCommunications);
                        realEstate.setRealEstateCommunications(realEstateCommunications);
                    }
                }

                realEstate.getRealEstateChangesHistories().add(
                        RealEstateChangesHistory.builder()
                                .realEstate(realEstate)
                                .action(RealEstateChangeAction.UPDATED)
                                .oldData(oldData.toString())
                                .newData(newData.toString())
                                .build()
                );

                realEstateRepository.save(realEstate);
            }

            StringBuilder imageErrors = new StringBuilder();
            if (images != null){
                List<RealEstateImage> realEstateImages = realEstate.getRealEstateImageList();
                if (realEstateImages != null && !realEstateImages.isEmpty()){
                    if (images.length > 0){
                        for (MultipartFile image : images){
                            if (!realEstateImages.contains(image.getOriginalFilename())){
                                try {
                                    saveImage(image, realEstate);
                                    realEstateImages.add(RealEstateImage.builder()
                                            .realEstate(realEstate)
                                            .src(image.getOriginalFilename())
                                            .build()
                                    );
                                } catch (IOException e) {
                                    imageErrors.append(image.getOriginalFilename() + " не удалось сохранить\n");
                                }
                                catch (ResourceDuplicateException rde){
                                    imageErrors.append(rde.getMessage() + "\n");
                                }
                            }
                        }
                        realEstate.setRealEstateImageList(realEstateImages);
                        realEstateRepository.save(realEstate);
                    }
                }
                else {
                    realEstateImages = new ArrayList<>();
                    if (images.length > 0){
                        for (MultipartFile image : images) {
                            try {
                                saveImage(image, realEstate);
                                realEstateImages.add(RealEstateImage.builder()
                                        .realEstate(realEstate)
                                        .src(image.getOriginalFilename())
                                        .build()
                                );
                            } catch (IOException e) {
                                imageErrors.append(image.getOriginalFilename() + " не удалось сохранить\n");
                            }
                            catch (ResourceDuplicateException rde){
                                imageErrors.append(rde.getMessage() + "\n");
                            }
                        }
                        if (!realEstateImages.isEmpty()) {
                            realEstate.setRealEstateImageList(realEstateImages);
                            realEstateRepository.save(realEstate);
                        }
                    }
                }

            }

            RealEstateDTO realEstateDTO = toFullDTO(realEstate);
            realEstateDTO.setImageErrors(imageErrors.toString());
            return realEstateDTO;
        }
        else {
            throw new PermissionForbiddenException("Вы не можете редактировать");
        }
    }

    @Override
    public String deleteRealEstateImage(Long realEstateId, Long imageId) {
        User me = userService.getMySelf();
        RealEstate realEstate = getEntityById(realEstateId);
        RealEstateImage realEstateImage = realEstateImageRepository.findById(imageId).orElseThrow(() -> new ResourceNotFoundException("Изображение не найдено"));

        if (!(me.equals(realEstate.getRealtor()) || me.getRole() == Role.ADMIN)){
            throw new PermissionForbiddenException("Доступ запрещен!");
        }
        if (!realEstate.getRealEstateImageList().contains(realEstateImage)){
            throw new IllegalArgumentException("Изображение не принадлежит недвмижимости");
        }
        File image = new File(uploadPath + "/real_estate/" + realEstate.getId() + "/" + realEstateImage.getSrc());

        if (!image.exists()){
            throw new ResourceNotFoundException("Изображение не сущетсвует");
        }

        realEstateImageRepository.delete(realEstateImage);
        image.delete();
        return "Изображение " + realEstateImage.getSrc() + " удален";
    }

    @Override
    public String deleteFromDb(Long id) {
        RealEstate realEstate = getEntityById(id);
        realEstateRepository.delete(realEstate);
        return "Недвижимость удалена";
    }

    @Override
    public InputStream getImage(Long realEstateId, String filename) {
        String fullPath = uploadPath + "/real_estate/" + realEstateId + "/" + filename;
        try {
            return new FileInputStream(fullPath);
        }
        catch (FileNotFoundException e){
            throw new ResourceNotFoundException("Изображение не найдено");
        }
    }

    @Override
    public String delete(Long id) {
        User me = userService.getMySelf();
        RealEstate realEstate = getEntityById(id);
        if (realEstate.getRealtor().equals(me) || me.getRole() == Role.ADMIN || me.getRole() == Role.HEAD){
            realEstate.setIsDeleted(true);
            realEstate.setDeleteDateTime(LocalDateTime.now());

            realEstate.getRealEstateChangesHistories().add(
                    RealEstateChangesHistory.builder()
                            .realEstate(realEstate)
                            .oldData("")
                            .newData("")
                            .action(RealEstateChangeAction.DELETED)
                            .build()
            );
            realEstateRepository.save(realEstate);

            return "Недвижимость удалена";
        }
        else {
            throw new PermissionForbiddenException("У вас нет доступа");
        }
    }

    @Override
    public String resume(Long id) {
        User me = userService.getMySelf();
        RealEstate realEstate = findEntityById(id);

        if (realEstate.getRealtor().equals(me) || me.getRole() == Role.ADMIN || me.getRole() == Role.HEAD){
            if (realEstate.getIsDeleted()) {
                realEstate.setIsDeleted(false);

                realEstate.getRealEstateChangesHistories().add(
                        RealEstateChangesHistory.builder()
                                .realEstate(realEstate)
                                .oldData("")
                                .newData("")
                                .action(RealEstateChangeAction.RESUMED)
                                .build()
                );

                realEstateRepository.save(realEstate);
                return "Недмижимость снова активна";
            }
            return "";
        }
        else {
            throw new PermissionForbiddenException("У вас нет доступа");
        }
    }

    @Override
    public RealEstate getEntityById(Long id) {
        return realEstateRepository.customFindById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Недвижимость не найдена"));
    }

    @Override
    public RealEstate findEntityById(Long id) {
        return realEstateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Недвижимость не найдена"));
    }

    @Override
    public RealEstateDTO getDtoById(Long id) {
        RealEstate realEstate = getEntityById(id);
        return toSimpleClientDTO(realEstate);
    }

    @Override
    public RealEstateDTO getDtoByIdForEmployee(Long id) {
        RealEstate realEstate = findEntityById(id);

        User me = userService.getMySelf();
        User realtor = realEstate.getRealtor();

        if (realtor.equals(me) || me.getRole() == Role.ADMIN || me.getRole() == Role.HEAD) {
            return toFullDTO(realEstate);
        }
        else {
            return toRealtorDTO(realEstate);
        }
    }

    @Override
    public Long countRecords(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            String search,
            Integer page,
            Boolean isDeleted,
            String columnName,
            String orderType,
            Long realtorId,
            Boolean isMy
    ) {
        if (isMy != null){
            if (isMy){
                if (!(userService.getAuthentication() instanceof AnonymousAuthenticationToken)){
                    realtorId = userService.getMySelf().getId();
                }
            }
        }
        Map<String, Object> response = getAll(
                type, dealType, subDistricts, minPrice, maxPrice, series,
                apartmentComplexes, roomsAmount, commercialRealEstateTypes, realEstateStates,
                minArea, maxArea, minPlotArea, maxPlotArea, search, page, isDeleted,
                columnName, orderType, realtorId
        );

        return (Long) response.get("totalItems");
    }

    @Override
    public Map<String, Object> getAll(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            String search,
            Integer page,
            Boolean isDeleted,
            String columnName,
            String orderType,
            Long realtorId
    ) {
        Pageable pageable = PageRequest.of(page, 9);

        List<Long> realEstateIds = new ArrayList<>();
        if (search == null){
            realEstateIds.add(0L);
        }
        else {
            if (search.isEmpty()){
                realEstateIds.add(0L);
            }
            else{
                String[] searchValues;
                if (search.contains(",")){
                    searchValues = search.split(",");
                    if (searchValues.length > 1){
                        for(String value : searchValues){
                            addRealEstateIdToList(realEstateIds, value);
                        }
                    }
                    else{
                        addRealEstateIdToList(realEstateIds, search);
                    }
                }
                else {
                    addRealEstateIdToList(realEstateIds, search);
                }

            }
        }

        if (subDistricts == null){
            subDistricts = new ArrayList<>();
            subDistricts.add(0L);
        }
        else {
            if (subDistricts.isEmpty()){
                subDistricts.add(0L);
            }
        }

        if (series == null){
            series = new ArrayList<>();
            series.add(0L);
        }
        else {
            if (series.isEmpty()){
                series.add(0L);
            }
        }

        if (apartmentComplexes == null){
            apartmentComplexes = new ArrayList<>();
            apartmentComplexes.add(0L);
        }
        else {
            if (apartmentComplexes.isEmpty()){
                apartmentComplexes.add(0L);
            }
        }

        if (roomsAmount == null){
            roomsAmount = new ArrayList<>();
            roomsAmount.add(0);
        }
        else {
            if (roomsAmount.isEmpty()){
                roomsAmount.add(0);
            }
        }

        if (commercialRealEstateTypes == null){
            commercialRealEstateTypes = new ArrayList<>();
            commercialRealEstateTypes.add("");
        }
        else {
            if (commercialRealEstateTypes.isEmpty()){
                commercialRealEstateTypes.add("");
            }
        }

        if (realEstateStates == null){
            realEstateStates = new ArrayList<>();
            realEstateStates.add("");
        }
        else {
            if (realEstateStates.isEmpty()){
                realEstateStates.add("");
            }
        }

        boolean isUserLogin;
        boolean isDesc = false;

        if (orderType != null && orderType.equalsIgnoreCase("desc")){
            isDesc = true;
        }

        if (!(userService.getAuthentication() instanceof AnonymousAuthenticationToken)){
            isUserLogin = true;
        }
        else {
            isUserLogin = false;
        }


        return sendResponse(
                type, dealType, subDistricts, minPrice, maxPrice, series,
                apartmentComplexes, roomsAmount, commercialRealEstateTypes, realEstateStates,
                minArea, maxArea, minPlotArea, maxPlotArea, isDeleted, columnName, realEstateIds, pageable, isUserLogin, isDesc, getRealtorId(isUserLogin, realtorId)
        );
    }

    private void addRealEstateIdToList(List<Long> realEstateIds, String value){
        try {
            realEstateIds.add(Long.valueOf(value.trim()));
        }
        catch (Exception e){
        }
    }

    @Override
    public Map<String, Object> getMyRealEstate(String type, String dealType, List<Long> subDistricts, Float minPrice, Float maxPrice, List<Long> series, List<Long> apartmentComplexes, List<Integer> roomsAmount, List<String> commercialRealEstateTypes, List<String> realEstateStates, Float minArea, Float maxArea, Float minPlotArea, Float maxPlotArea, String search, Integer page, Boolean isDeleted, String columnName, String orderType) {
        User me = userService.getMySelf();
        return getAll(
                type, dealType, subDistricts, minPrice, maxPrice, series, apartmentComplexes, roomsAmount,
                commercialRealEstateTypes, realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea, search, page, isDeleted, columnName, orderType, me.getId()
        );
    }

    @Override
    public Map<String, Object> getHistoryChanges(Integer page) {
        Page<RealEstateChangesHistory> realEstateChangesHistories = realEstateHistoryChangesRepository
                .customFindAll(PageRequest.of(page, 25));

        Map<String, Object> response = new HashMap<>();

        response.put("histories", realEstateChangesHistories.getContent().stream()
                .map(this::toChangeHistoryDto)
                .collect(Collectors.toList())
        );
        response.put("currentPage", realEstateChangesHistories.getNumber());
        response.put("totalItems", realEstateChangesHistories.getTotalElements());
        response.put("totalPages", realEstateChangesHistories.getTotalPages());

        return response;
    }

    private RealEstateChangesHistoryDTO toChangeHistoryDto(RealEstateChangesHistory realEstateChangesHistory){
            RealEstate realEstate = realEstateChangesHistory.getRealEstate();
            RealEstateShortDTO realEstateShortDTO = InfoBuilder.buildInfo(realEstate);
            return RealEstateChangesHistoryDTO.builder()
                    .id(realEstateChangesHistory.getId())
                    .oldData(realEstateChangesHistory.getOldData())
                    .newData(realEstateChangesHistory.getNewData())
                    .action(realEstateChangesHistory.getAction().toString())
                    .realEstateId(realEstate.getId())
                    .realEstateInfo(realEstateShortDTO.getInfo())
                    .realtorFullName(realEstateShortDTO.getRealtor().getFullName())
                    .dateTime(realEstateChangesHistory.getDateTime())
                    .build();
    }

    private Map<String, Object> sendResponse(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            Boolean isDeleted,
            String columnName,
            List<Long> keyWords,
            Pageable pageable,
            Boolean isUserLogin,
            boolean isDesc,
            Long realtorId
    ){
        if (type != null){
            switch (type){
                case "APARTMENT":
                    if (!commercialRealEstateTypes.isEmpty()){
                        commercialRealEstateTypes.clear();
                        commercialRealEstateTypes.add("");
                    }
                    if (minArea != null){
                        minArea = null;
                    }
                    if (maxArea != null){
                        maxArea = null;
                    }
                    if (minPlotArea != null){
                        minPlotArea = null;
                    }
                    if (maxPlotArea != null){
                        maxPlotArea = null;
                    }
                    return toObjectDescAsc(
                            type, dealType, subDistricts, minPrice, maxPrice,
                            series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
                            realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea,
                            getIsDeletedOfUser(isUserLogin, isDeleted), columnName, keyWords, pageable, isDesc, getRealtorId(isUserLogin, realtorId)
                    );
                case "HOUSE", "PLOT":
                    if (!series.isEmpty()) {
                        series.clear();
                        series.add(0L);
                    }
                    if (!apartmentComplexes.isEmpty()){
                        apartmentComplexes.clear();
                        apartmentComplexes.add(0L);
                    }
                    if (!roomsAmount.isEmpty()){
                        roomsAmount.clear();
                        roomsAmount.add(0);
                    }
                    if (minArea != null){
                        minArea = null;
                    }
                    if (maxArea != null){
                        maxArea = null;
                    }
                    if (!commercialRealEstateTypes.isEmpty()){
                        commercialRealEstateTypes.clear();
                        commercialRealEstateTypes.add("");
                    }
                    if (type.equals("PLOT")){
                        if (!realEstateStates.isEmpty()){
                            realEstateStates.clear();
                            realEstateStates.add("");
                        }
                    }
                    return toObjectDescAsc(
                            type, dealType, subDistricts, minPrice, maxPrice,
                            series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
                            realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea,
                            getIsDeletedOfUser(isUserLogin, isDeleted), columnName, keyWords, pageable, isDesc, getRealtorId(isUserLogin, realtorId)
                    );
                case "COMMERCIAL":
                    if (!series.isEmpty()) {
                        series.clear();
                        series.add(0L);
                    }
                    if (!apartmentComplexes.isEmpty()){
                        apartmentComplexes.clear();
                        apartmentComplexes.add(0L);
                    }
                    if (!roomsAmount.isEmpty()){
                        roomsAmount.clear();
                        roomsAmount.add(0);
                    }
                    if (minPlotArea != null){
                        minPlotArea = null;
                    }
                    if (maxPlotArea != null){
                        maxPlotArea = null;
                    }
                    return toObjectDescAsc(
                            type, dealType, subDistricts, minPrice, maxPrice,
                            series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
                            realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea,
                            getIsDeletedOfUser(isUserLogin, isDeleted), columnName, keyWords, pageable, isDesc, getRealtorId(isUserLogin, realtorId)
                    );
                default:
                    return getDefaultResponse(
                            dealType, subDistricts, minPrice, maxPrice,
                            series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
                            realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea,
                            getIsDeletedOfUser(isUserLogin, isDeleted), columnName, keyWords, pageable, isUserLogin, isDesc, getRealtorId(isUserLogin, realtorId)
                    );
            }
        }
        else {
            return getDefaultResponse(
                    dealType, subDistricts, minPrice, maxPrice,
                    series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
                    realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea,
                    getIsDeletedOfUser(isUserLogin, isDeleted), columnName, keyWords, pageable, isUserLogin, isDesc, getRealtorId(isUserLogin, realtorId)
            );
        }
    }

    private Map<String, Object> getDefaultResponse(
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            Boolean isDeleted,
            String columnName,
            List<Long> keyWords,
            Pageable pageable,
            Boolean isUserLogin,
            boolean isDesc,
            Long realtorId
    ){
        if (minArea != null){
            minArea = null;
        }
        if (maxArea != null){
            maxArea = null;
        }
        if (minPlotArea != null){
            minPlotArea = null;
        }
        if (maxPlotArea != null){
            maxPlotArea = null;
        }
        if (!series.isEmpty()) {
            series.clear();
            series.add(0L);
        }
        if (!apartmentComplexes.isEmpty()){
            apartmentComplexes.clear();
            apartmentComplexes.add(0L);
        }
        if (!roomsAmount.isEmpty()){
            roomsAmount.clear();
            roomsAmount.add(0);
        }
        if (!commercialRealEstateTypes.isEmpty()){
            commercialRealEstateTypes.clear();
            commercialRealEstateTypes.add("");
        }
        if (!realEstateStates.isEmpty()){
            realEstateStates.clear();
            realEstateStates.add("");
        }
        if (!series.isEmpty()) {
            series.clear();
            series.add(0L);
        }
        if (!apartmentComplexes.isEmpty()){
            apartmentComplexes.clear();
            apartmentComplexes.add(0L);
        }
        if (!roomsAmount.isEmpty()){
            roomsAmount.clear();
            roomsAmount.add(0);
        }
        return toObjectDescAsc(
                null, dealType, subDistricts, minPrice, maxPrice,
                series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
                realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea,
                getIsDeletedOfUser(isUserLogin, isDeleted), columnName, keyWords, pageable, isDesc, getRealtorId(isUserLogin, realtorId)
        );
    }

    private Boolean getIsDeletedOfUser(Boolean isUserLogin, Boolean isDeleted){
        if (isUserLogin){
            if (isDeleted != null){
                return isDeleted;
            }
            else return null;
        }
        else return false;
    }

    private Long getRealtorId(Boolean isUserLogin, Long realtor){
        if (isUserLogin){
            if (realtor != null && realtor > 0){
                return realtor;
            }
            else return null;
        }
        else return null;
    }

    private Map<String, Object> toObjectDescAsc(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            Boolean isDeleted,
            String columnName,
            List<Long> keyWords,
            Pageable pageable,
            boolean isDesc,
            Long realtorId
    ){
        if (isDesc){
            return makeResponse(realEstateRepository.findAllByFilteringDesc(
                    type, dealType, subDistricts, minPrice, maxPrice, series, apartmentComplexes,
                    commercialRealEstateTypes, roomsAmount, realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea, keyWords, isDeleted, columnName, realtorId, pageable
            ));
        }
        else {
            return makeResponse(realEstateRepository.findAllByFilteringAsc(
                    type, dealType, subDistricts, minPrice, maxPrice, series, apartmentComplexes,
                    commercialRealEstateTypes, roomsAmount, realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea, keyWords, isDeleted, columnName, realtorId, pageable
            ));
        }
    }

    private Map<String, Object> makeResponse(Page<RealEstate> realEstatePage){
        Map<String, Object> response = new HashMap<>();

        response.put("real_estates", realEstatePage.getContent().stream()
                .map(InfoBuilder::buildInfoWithImg)
                .collect(Collectors.toList())
        );
        response.put("currentPage", realEstatePage.getNumber());
        response.put("totalItems", realEstatePage.getTotalElements());
        response.put("totalPages", realEstatePage.getTotalPages());

        return response;
    }

    private void saveImage(MultipartFile image, RealEstate realEstate) throws IOException {
        File imagesFolder = new File(uploadPath);
        if (!imagesFolder.exists()) {
            imagesFolder.mkdir();
        }
        String realEstatePath = uploadPath + "/real_estate";
        File realEstateFolder = new File(realEstatePath);
        if (!realEstateFolder.exists()) {
            realEstateFolder.mkdir();
        }
        File path = new File(realEstateFolder + "/" + realEstate.getId());
        if (!path.exists()) {
            path.mkdir();
        }

        if (!image.getOriginalFilename().equals("")){
            File imageFile = new File(path + "/" + image.getOriginalFilename());
            if (imageFile.exists()){
                throw new ResourceDuplicateException(image.getOriginalFilename() + " не удалось сохранить, так как файл с таким названием существует!");
            }
            image.transferTo(imageFile);
            System.out.println("Файл сохранен");
        }
    }


    private RealEstate continueToCreateApartment(RealEstate.RealEstateBuilder realEstateBuilder, RealEstateCreateRequest request) {
        if (request.getSeriesId() == null) {
            throw new ResourceNotFoundException("Введите ID серии");
        }
        return realEstateBuilder
                .series(seriesService.getEntityById(request.getSeriesId()))
                .floorAmount(request.getFloorAmount() != null && request.getFloorAmount() > 0 ? request.getFloorAmount() : 0)
                .floor(request.getFloor() != null && request.getFloor() > 0 ? request.getFloor() : 0)
                .roomsAmount(request.getRoomsAmount() != null && request.getRoomsAmount() > 0 ? request.getRoomsAmount() : 0)
                .plotArea(0f)
                .area(request.getArea() != null && request.getArea() >= 0 ? request.getArea() : 0f)
                .commercialRealEstateType(null)
                .apartmentComplex(request.getApartmentComplexId() != null ? apartmentComplexService.getEntityById(request.getApartmentComplexId()) : null)
                .furniture(request.getFurniture() != null ? request.getFurniture() : RealEstateFurniture.WITHOUT_FURNITURE)
                .build();
    }

    private RealEstate continueToCreateHouse(RealEstate.RealEstateBuilder realEstateBuilder, RealEstateCreateRequest request) {
        return realEstateBuilder
                .series(null)
                .floorAmount(request.getFloorAmount() != null && request.getFloorAmount() > 0 ? request.getFloorAmount() : 0)
                .floor(request.getFloorAmount() != null && request.getFloorAmount() > 0 ? request.getFloorAmount() : 0)
                .roomsAmount(request.getRoomsAmount() != null && request.getRoomsAmount() > 0 ? request.getRoomsAmount() : 0)
                .plotArea(request.getPlotArea() != null && request.getPlotArea() > 0 ? request.getPlotArea() : 0f)
                .area(request.getArea() != null && request.getArea() >= 0 ? request.getArea() : 0f)
                .commercialRealEstateType(null)
                .apartmentComplex(null)
                .furniture(request.getFurniture() != null ? request.getFurniture() : RealEstateFurniture.WITHOUT_FURNITURE)
                .build();
    }

    private RealEstate continueToCreateCommercialRealEstate(RealEstate.RealEstateBuilder realEstateBuilder, RealEstateCreateRequest request) {
        return realEstateBuilder
                .series(null)
                .floorAmount(request.getFloorAmount() != null && request.getFloorAmount() > 0 ? request.getFloorAmount() : 0)
                .floor(request.getFloor() != null && request.getFloor() > 0 ? request.getFloor() : 0)
                .roomsAmount(request.getRoomsAmount() != null && request.getRoomsAmount() > 0 ? request.getRoomsAmount() : 0)
                .plotArea(request.getPlotArea() != null && request.getPlotArea() > 0 ? request.getPlotArea() : 0f)
                .area(request.getArea() != null && request.getArea() >= 0 ? request.getArea() : 0f)
                .plotArea(request.getPlotArea() != null && request.getPlotArea() > 0 ? request.getPlotArea() : 0f)
                .commercialRealEstateType(request.getCommercialRealEstateType() != null ? request.getCommercialRealEstateType() : CommercialRealEstateType.OFFICE)
                .apartmentComplex(null)
                .furniture(request.getFurniture() != null ? request.getFurniture() : RealEstateFurniture.WITHOUT_FURNITURE)
                .build();
    }

    private RealEstate continueToCreatePlot(RealEstate.RealEstateBuilder realEstateBuilder, RealEstateCreateRequest request) {
        return realEstateBuilder
                .series(null)
                .floorAmount(0)
                .floor(0)
                .roomsAmount(0)
                .plotArea(request.getPlotArea() != null && request.getPlotArea() > 0 ? request.getPlotArea() : 0f)
                .commercialRealEstateType(null)
                .apartmentComplex(null)
                .furniture(null)
                .build();
    }

    private RealEstateDTO toFullDTO(RealEstate realEstate) {
        RealEstateType type = realEstate.getType();
        RealEstateDealType dealType = realEstate.getDealType();
        RealEstateState state = realEstate.getState();
        Series series = realEstate.getSeries();
        CommercialRealEstateType commercialRealEstateType = realEstate.getCommercialRealEstateType();
        SubDistrict subDistrict = realEstate.getSubDistrict();
        ApartmentComplex apartmentComplex = realEstate.getApartmentComplex();
        RealEstateDocumentType documentType = realEstate.getDocumentType();
        RealEstateFurniture furniture = realEstate.getFurniture();
        PaymentType paymentType = realEstate.getPaymentType();
        RealEstateStatus deal = realEstate.getStatus();
        List<RealEstateCommunication> realEstateCommunications = realEstate.getRealEstateCommunications();
        List<RealEstateCommunicationDTO> realEstateCommunicationDTOS = null;
        List<RealEstateChangesHistory> realEstateChangesHistories = realEstate.getRealEstateChangesHistories();
        List<RealEstateChangesHistoryDTO> histories = null;

        List<RealEstateImage> realEstateImages = realEstate.getRealEstateImageList();
        List<RealEstateImageDTO> realEstateImageDTOS = null;
        if (realEstateCommunications != null && !realEstateCommunications.isEmpty()) {
            realEstateCommunicationDTOS = RealEstateCommunicationMapper.INSTANCE.toDtoList(realEstateCommunications);

        }
        if (realEstateImages != null && !realEstateImages.isEmpty()) {
            realEstateImageDTOS = realEstateImages.stream().map(realEstateImage ->
                    new RealEstateImageDTO(realEstateImage.getId(), String.format("?realEstateId=%s&imageName=%s", realEstate.getId(), realEstateImage.getSrc()))
                    ).collect(Collectors.toList());
        }
        if (realEstateChangesHistories != null && !realEstateChangesHistories.isEmpty()) {
            histories = realEstateChangesHistories.stream()
                    .map(this::toChangeHistoryDto)
                    .collect(Collectors.toList());
            Collections.reverse(histories);
        }

        return RealEstateDTO.builder()
                .id(realEstate.getId())
                .type(type != null ? type.toString() : null)
                .dealType(dealType != null ? dealType.toString() : null)
                .state(state != null ? state.toString() : "")
                .seriesId(series != null ? series.getId() : null)
                .series(series != null ? series.getName() : null)
                .floorAmount(realEstate.getFloorAmount())
                .floor(realEstate.getFloor())
                .roomsAmount(realEstate.getRoomsAmount())
                .plotArea(realEstate.getPlotArea())
                .area(realEstate.getArea())
                .commercialRealEstateType(commercialRealEstateType != null ? commercialRealEstateType.toString() : null)
                .subDistrictId(subDistrict.getId())
                .districtName(subDistrict.getDistrict().getName())
                .subDistrictName(subDistrict.getName())
                .apartmentComplexId(apartmentComplex != null ? apartmentComplex.getId() : null)
                .apartmentComplexName(apartmentComplex != null ? apartmentComplex.getName() : null)
                .documentType(documentType != null ? documentType.toString() : null)
                .price(realEstate.getPrice())
                .handPrice(realEstate.getHandPrice())
                .furniture(furniture != null ? furniture.toString() : null)
                .paymentType(paymentType != null ? paymentType.toString() : null)
                .status(deal != null ? deal.toString() : null)
                .offerType(realEstate.getOfferType() != null ? realEstate.getOfferType().toString() : null)
                .ownerFullName(realEstate.getOwnerFullName())
                .ownerPhone(realEstate.getOwnerPhone())
                .ownerAdditionalPhone(realEstate.getOwnerAdditionalPhone())
                .address(realEstate.getAddress())
                .videoLink(realEstate.getVideoLink())
                .description(realEstate.getDescription())
                .note(realEstate.getNote())
                .realEstateCommunicationDTOS(realEstateCommunicationDTOS)
                .shortInfo(InfoBuilder.buildInfo(realEstate))
                .histories(histories)
                .realEstateImageDTOS(realEstateImageDTOS)
                .build();
    }

    private RealEstateDTO toRealtorDTO(RealEstate realEstate) {
        RealEstateType type = realEstate.getType();
        RealEstateDealType dealType = realEstate.getDealType();
        RealEstateState state = realEstate.getState();
        Series series = realEstate.getSeries();
        CommercialRealEstateType commercialRealEstateType = realEstate.getCommercialRealEstateType();
        SubDistrict subDistrict = realEstate.getSubDistrict();
        ApartmentComplex apartmentComplex = realEstate.getApartmentComplex();
        RealEstateDocumentType documentType = realEstate.getDocumentType();
        RealEstateFurniture furniture = realEstate.getFurniture();
        PaymentType paymentType = realEstate.getPaymentType();
        RealEstateStatus deal = realEstate.getStatus();
        List<RealEstateCommunication> realEstateCommunications = realEstate.getRealEstateCommunications();
        List<RealEstateCommunicationDTO> realEstateCommunicationDTOS = null;

        List<RealEstateImage> realEstateImages = realEstate.getRealEstateImageList();
        List<RealEstateImageDTO> realEstateImageDTOS = null;
        if (realEstateCommunications != null && !realEstateCommunications.isEmpty()) {
            realEstateCommunicationDTOS = RealEstateCommunicationMapper.INSTANCE.toDtoList(realEstateCommunications);
        }
        if (realEstateImages != null && !realEstateImages.isEmpty()) {
            realEstateImageDTOS = realEstateImages.stream().map(realEstateImage ->
                    new RealEstateImageDTO(realEstateImage.getId(), String.format("?realEstateId=%s&imageName=%s", realEstate.getId(), realEstateImage.getSrc()))
            ).collect(Collectors.toList());
        }
        return RealEstateDTO.builder()
                .id(realEstate.getId())
                .type(type != null ? type.toString() : null)
                .dealType(dealType != null ? dealType.toString() : null)
                .state(state != null ? state.toString() : null)
                .series(series != null ? series.getName() : null)
                .floorAmount(realEstate.getFloorAmount())
                .floor(realEstate.getFloor())
                .roomsAmount(realEstate.getRoomsAmount())
                .plotArea(realEstate.getPlotArea())
                .area(realEstate.getArea())
                .commercialRealEstateType(commercialRealEstateType != null ? commercialRealEstateType.toString() : null)
                .districtName(subDistrict.getDistrict().getName())
                .subDistrictName(subDistrict.getName())
                .apartmentComplexName(apartmentComplex != null ? apartmentComplex.getName() : null)
                .documentType(documentType != null ? documentType.toString() : null)
                .price(realEstate.getPrice())
                .furniture(furniture != null ? furniture.toString() : null)
                .paymentType(paymentType != null ? paymentType.toString() : null)
                .status(deal != null ? deal.toString() : null)
                .address(realEstate.getAddress())
                .videoLink(realEstate.getVideoLink())
                .description(realEstate.getDescription())
                .note(realEstate.getNote())
                .realEstateCommunicationDTOS(realEstateCommunicationDTOS)
                .shortInfo(InfoBuilder.buildInfo(realEstate))
                .realEstateImageDTOS(realEstateImageDTOS)
                .state(realEstate.getState().toString())
                .build();
    }

    private RealEstateDTO toSimpleClientDTO(RealEstate realEstate) {
        RealEstateType type = realEstate.getType();
        Series series = realEstate.getSeries();
        CommercialRealEstateType commercialRealEstateType = realEstate.getCommercialRealEstateType();
        SubDistrict subDistrict = realEstate.getSubDistrict();
        ApartmentComplex apartmentComplex = realEstate.getApartmentComplex();
        RealEstateFurniture furniture = realEstate.getFurniture();
        List<RealEstateCommunication> realEstateCommunications = realEstate.getRealEstateCommunications();
        List<RealEstateCommunicationDTO> realEstateCommunicationDTOS = null;

        List<RealEstateImage> realEstateImages = realEstate.getRealEstateImageList();
        List<RealEstateImageDTO> realEstateImageDTOS = null;
        if (realEstateCommunications != null && !realEstateCommunications.isEmpty()) {
            realEstateCommunicationDTOS = RealEstateCommunicationMapper.INSTANCE.toDtoList(realEstateCommunications);
        }
        if (realEstateImages != null && !realEstateImages.isEmpty()) {
            realEstateImageDTOS = realEstateImages.stream().map(realEstateImage ->
                    new RealEstateImageDTO(realEstateImage.getId(), String.format("?realEstateId=%s&imageName=%s", realEstate.getId(), realEstateImage.getSrc()))
            ).collect(Collectors.toList());
        }
        return RealEstateDTO.builder()
                .id(realEstate.getId())
                .type(type != null ? type.toString() : null)
                .dealType(realEstate.getDealType() != null ? realEstate.getDealType().toString() : null)
                .series(series != null ? series.getName() : null)
                .floorAmount(realEstate.getFloorAmount())
                .floor(realEstate.getFloor())
                .roomsAmount(realEstate.getRoomsAmount())
                .plotArea(realEstate.getPlotArea())
                .area(realEstate.getArea())
                .commercialRealEstateType(commercialRealEstateType != null ? commercialRealEstateType.toString() : null)
                .districtName(subDistrict.getDistrict().getName())
                .subDistrictName(subDistrict.getName())
                .apartmentComplexName(apartmentComplex != null ? apartmentComplex.getName() : null)
                .price(realEstate.getPrice())
                .furniture(furniture != null ? furniture.toString() : null)
                .status(realEstate.getStatus() != null ? realEstate.getStatus().toString() : null)
                .address(realEstate.getAddress())
                .videoLink(realEstate.getVideoLink())
                .description(realEstate.getDescription())
                .realEstateCommunicationDTOS(realEstateCommunicationDTOS)
                .realEstateImageDTOS(realEstateImageDTOS)
                .shortInfo(InfoBuilder.buildInfo(realEstate))
                .state(realEstate.getState() != null ? realEstate.getState().toString() : null)
                .build();
    }

    private void updateApartment(RealEstate realEstate, Long seriesId, Integer floorAmount, Integer floor, Integer roomsAmount,
                                 Float area, Long apartmentComplexId, RealEstateFurniture furniture,
                                 StringBuilder oldData, StringBuilder newData
    ) {
        if (seriesId != null) {
            Series series = realEstate.getSeries();
            if (series != null && !seriesId.equals(series.getId())) {
                Series newSeries = seriesService.getEntityById(seriesId);
                oldData.append(series.getName() + ", ");
                newData.append(newSeries.getName() + ", ");
                realEstate.setSeries(newSeries);
            }
        }
        if (floorAmount != null && !floorAmount.equals(realEstate.getFloorAmount())) {
            oldData.append("кол. этажей: " + realEstate.getFloorAmount() + ", ");
            newData.append("кол. этажей: " + floorAmount + ", ");
            realEstate.setFloorAmount(floorAmount);
        }
        if (floor != null && !floor.equals(realEstate.getFloor())) {
            oldData.append("этаж: " + realEstate.getFloor() + ", ");
            newData.append("кол. этажей: " + floor + ", ");
            realEstate.setFloor(floor);
        }
        if (roomsAmount != null && !realEstate.getRoomsAmount().equals(roomsAmount)) {
            oldData.append(realEstate.getRoomsAmount() + " ком, ");
            newData.append(roomsAmount + " ком, ");
            realEstate.setRoomsAmount(roomsAmount);
        }
        if (area != null && !realEstate.getArea().equals(area)) {
            oldData.append(realEstate.getArea() + " м², ");
            newData.append(area + " м², ");
            realEstate.setArea(area);
        }
        if (apartmentComplexId != null) {
            ApartmentComplex apartmentComplex = realEstate.getApartmentComplex();
            if (apartmentComplex != null && !apartmentComplexId.equals(apartmentComplex.getId())) {
                ApartmentComplex newApartmentComplex = apartmentComplexService.getEntityById(apartmentComplexId);
                oldData.append(apartmentComplex.getName() + ", ");
                newData.append(newApartmentComplex.getName() + ", ");
                realEstate.setApartmentComplex(newApartmentComplex);
            }
        }
        if (furniture != null && realEstate.getFurniture() != furniture) {
            oldData.append(realEstate.getFurniture() + ", ");
            newData.append(furniture + ", ");
            realEstate.setFurniture(furniture);
        }
    }

    private void updateHouse(RealEstate realEstate, Integer floorAmount, Integer roomsAmount,
                             Float area, Float plotArea, RealEstateFurniture furniture,
                             StringBuilder oldData, StringBuilder newData) {

        if (floorAmount != null && !floorAmount.equals(realEstate.getFloorAmount())) {
            oldData.append("кол. этажей: " + realEstate.getFloorAmount() + ", ");
            newData.append("кол. этажей: " + floorAmount + ", ");
            realEstate.setFloorAmount(floorAmount);
            realEstate.setFloor(floorAmount);
        }
        if (roomsAmount != null && !realEstate.getRoomsAmount().equals(roomsAmount)) {
            oldData.append(realEstate.getRoomsAmount() + " ком, ");
            newData.append(roomsAmount + " ком, ");
            realEstate.setRoomsAmount(roomsAmount);
        }
        if (area != null && !realEstate.getArea().equals(area)) {
            oldData.append(realEstate.getArea() + " м², ");
            newData.append(area + " м², ");
            realEstate.setArea(area);
        }
        if (plotArea != null && !realEstate.getPlotArea().equals(plotArea)) {
            oldData.append(realEstate.getPlotArea() + " соток, ");
            newData.append(plotArea + " соток, ");
            realEstate.setPlotArea(plotArea);
        }
        if (furniture != null && realEstate.getFurniture() != furniture) {
            oldData.append(realEstate.getFurniture() + ", ");
            newData.append(furniture + ", ");
            realEstate.setFurniture(furniture);
        }
    }

    private void updateCommercial(RealEstate realEstate, CommercialRealEstateType commercialRealEstateType, Integer floorAmount, Integer floor, Integer roomsAmount,
                                  Float area, Float plotArea, RealEstateFurniture furniture,
                                  StringBuilder oldData, StringBuilder newData) {

        if (commercialRealEstateType != null && realEstate.getCommercialRealEstateType() != commercialRealEstateType) {
            oldData.append(realEstate.getCommercialRealEstateType() + ", ");
            newData.append(commercialRealEstateType + ", ");
            realEstate.setCommercialRealEstateType(commercialRealEstateType);
        }
        if (floorAmount != null && !floorAmount.equals(realEstate.getFloorAmount())) {
            oldData.append("кол. этажей: " + realEstate.getFloorAmount() + ", ");
            newData.append("кол. этажей: " + floorAmount + ", ");
            realEstate.setFloorAmount(floorAmount);
        }
        if (floor != null && !floor.equals(realEstate.getFloor())) {
            oldData.append("этаж: " + realEstate.getFloor() + ", ");
            newData.append("кол. этажей: " + floor + ", ");
            realEstate.setFloor(floor);
        }
        if (roomsAmount != null && !realEstate.getRoomsAmount().equals(roomsAmount)) {
            oldData.append(realEstate.getRoomsAmount() + " ком, ");
            newData.append(roomsAmount + " ком, ");
            realEstate.setRoomsAmount(roomsAmount);
        }
        if (area != null && !realEstate.getArea().equals(area)) {
            oldData.append(realEstate.getArea() + " м², ");
            newData.append(area + " м², ");
            realEstate.setArea(area);
        }
        if (plotArea != null && !realEstate.getPlotArea().equals(plotArea)) {
            oldData.append(realEstate.getPlotArea() + " соток, ");
            newData.append(plotArea + " соток, ");
            realEstate.setPlotArea(plotArea);
        }
        if (furniture != null && realEstate.getFurniture() != furniture) {
            oldData.append(realEstate.getFurniture() + ", ");
            newData.append(furniture + ", ");
            realEstate.setFurniture(furniture);
        }
    }

    private void updatePlot(RealEstate realEstate, Float plotArea, StringBuilder oldData, StringBuilder newData) {
        if (plotArea != null && !realEstate.getPlotArea().equals(plotArea)) {
            oldData.append(realEstate.getPlotArea() + " соток, ");
            newData.append(plotArea + " соток, ");
            realEstate.setPlotArea(plotArea);
        }
    }

    private void checkForDuplicate(RealEstateCreateRequest request){
        Long subDistrict = request.getSubDistrictId();
        String ownerFullName = request.getOwnerFullName() != null ? request.getOwnerFullName() : "";
        String ownerPhone = request.getOwnerPhone();
        Integer roomsAmount = request.getRoomsAmount();
        Integer floor = request.getFloor();
        String reType = request.getType() != null ? request.getType().name() : "";
        Long rSeries = request.getSeriesId();
        Float area = request.getArea();
        Float plotArea = request.getPlotArea();

        if (realEstateRepository.isRealEstateAlreadyExisted(
                subDistrict, ownerFullName, ownerPhone, roomsAmount, floor,
                reType, rSeries, area, plotArea
        )){
            throw new ResourceDuplicateException("Недвижимость с такими параметрами уже существует в базе");
        }
    }

    private void checkForImageDuplicate(MultipartFile[] images, String message){
        if (images != null && images.length > 0){
            if (realEstateImageRepository.hasRealEstateImages(Arrays.stream(images).map(MultipartFile::getOriginalFilename).collect(Collectors.toList()))){
                throw new ResourceDuplicateException(message);
            }
        }
    }
}
