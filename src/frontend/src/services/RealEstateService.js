import axios from "axios";
import CommunicationService from "./CommunicationService";

class RealEstateService{
    create(request, images, authorizationHeader){
        let req = JSON.parse(JSON.stringify(request));
        switch(req.type){
            case 'APARTMENT':
                req.seriesId = req.seriesId.id;
                req.apartmentComplexId = req.apartmentComplexId && req.apartmentComplexId ? req.apartmentComplexId.id : null;
                req.furniture = req.furniture ? req.furniture.value : null;
                break;
            case 'HOUSE':
                req.furniture = req.furniture ? req.furniture.value : null;
                break;
            case 'COMMERCIAL':
                req.commercialRealEstateType = req.commercialRealEstateType ? req.commercialRealEstateType.value : null;
                req.furniture = req.furniture ? req.furniture.value : null;
                break;
        }
        if(req.realtorId){
            req.realtorId = req.realtorId.id;
        }
        req.communicationIds = CommunicationService.getCommunicationIdFromSelectedCommunications(req.communicationIds);
        req.subDistrictId = req.subDistrictId.id;
        req.dealType = req.dealType ? req.dealType.value : null;
        req.paymentType = req.paymentType ? req.paymentType.value : null;
        req.documentType = req.documentType ? req.documentType.value : null;
        req.state = req.state ? req.state.value : null;
        req.offerType = req.offerType ? req.offerType.value : null;
        req.status = req.status ? req.status.value : null;

        const formData = new FormData();

        images.forEach(image => formData.append('images', image));

        let realEstate = JSON.stringify(req);

        const blob = new Blob(
            [realEstate],
            {
                type: 'application/json'
            }
        );
        formData.append('createRealEstate', blob);

        return axios.post(
            '/api/real-estate',
            formData,
            {
                headers: {
                    'Authorization':authorizationHeader,
                    'Content-Type':'multipart/form-data, boundary=<calculated when request is sent>'
                }
            }
        );
    }
    update(id, request, images, authorizationHeader){
        let req = JSON.parse(JSON.stringify(request));
        switch(req.type){
            case 'APARTMENT':
                req.seriesId = req.seriesId.id;
                req.apartmentComplexId = req.apartmentComplexId && req.apartmentComplexId ? req.apartmentComplexId.id : null;
                req.furniture = req.furniture ? req.furniture.value : null;
                break;
            case 'HOUSE':
                req.furniture = req.furniture ? req.furniture.value : null;
                break;
            case 'COMMERCIAL':
                req.commercialRealEstateType = req.commercialRealEstateType ? req.commercialRealEstateType.value : null;
                req.furniture = req.furniture ? req.furniture.value : null;
                break;
        }
        req.communicationIds = CommunicationService.getCommunicationIdFromSelectedCommunications(req.communicationIds);
        req.subDistrictId = req.subDistrictId.id;
        req.paymentType = req.paymentType ? req.paymentType.value : null;
        req.documentType = req.documentType ? req.documentType.value : null;
        req.state = req.state ? req.state.value : null;
        req.offerType = req.offerType ? req.offerType.value : null;
        req.status = req.status ? req.status.value : null;
        req.realtorId = req.realtorId ? req.realtorId.id : null;

        const formData = new FormData();

        images.forEach(image => formData.append('images', image));

        let realEstate = JSON.stringify(req);

        const blob = new Blob(
            [realEstate],
            {
                type: 'application/json'
            }
        );
        formData.append('updateRealEstate', blob);

        return axios.put(
            '/api/real-estate/' + id,
            formData,
            {
                headers: {
                    'Authorization':authorizationHeader,
                    'Content-Type':'multipart/form-data, boundary=<calculated when request is sent>'
                }
            }
        );
    }
    deleteById(id, authorizationHeader){
        return axios.delete(
            '/api/real-estate/'+id,
            {
                headers:{
                    Authorization:authorizationHeader
                }
            }
        );
    }
    resumeById(id, authorizationHeader){
        return axios.put(
            '/api/real-estate/'+id+'/resume',
            {},
            {
                headers:{
                    Authorization:authorizationHeader
                }
            }
        );
    }
    getById(id){
        return axios.get(
            '/api/real-estate/'+id
        );
    }
    getByIdSpec(id, authorizationHeader){
        return axios.get(
            '/api/real-estate/'+id+'/spec',
            {
                headers:{
                    Authorization:authorizationHeader
                }
            }
        );
    }
    getAll(authorizationHeader){
        return axios.get(
            '/api/real-estate',
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        );
    }
    getAllByFilters(
        type, subDistricts, minPrice, maxPrice,
        series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
        realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea, search,
        page, agentId, isDeleted, authorizationHeader) {
        
        let params = "?";

        if (type == 'Квартира') {
            params += 'type=APARTMENT&';
        } else if (type == 'Дома / Особняк') {
            params += 'type=HOUSE&';
        } else if (type == 'Коммерческая недвижимость') {
            params += 'type=COMMERCIAL&';
        } else if (type == 'Участок') {
            params += 'type=PLOT&';
        }

        if (subDistricts.length > 0) {
            subDistricts = subDistricts.map(i => i.id);
            params += 'subDistricts=' + subDistricts + '&';
        }

        if (Number.isInteger(minPrice)) {
            params += 'minPrice=' + minPrice + '&';
        }

        if (Number.isInteger(maxPrice)) {
            params += 'maxPrice=' + maxPrice + '&';
        }

        if (series.length != 0) {
            series = series.map(i => i.id);
            params += 'series=' + series + '&';
        }

        if (apartmentComplexes.length != 0) {
            apartmentComplexes = apartmentComplexes.map(i => i.id);
            params += 'apartmentComplexes=' + apartmentComplexes + '&';
        }

        let roomsAmountList = [];
        if (roomsAmount['1']) {
            roomsAmountList.push('1');
        }
        if (roomsAmount['2']) {
            roomsAmountList.push('2');
        }
        if (roomsAmount['3']) {
            roomsAmountList.push('3');
        }
        if (roomsAmount['4+']) {
            roomsAmountList.push('4');
            roomsAmountList.push('5');
            roomsAmountList.push('6');
            roomsAmountList.push('7');
            roomsAmountList.push('8');
            roomsAmountList.push('9');
            roomsAmountList.push('10');
        }

        if (roomsAmountList.length != 0) {
            params += 'roomsAmount=' + roomsAmountList + '&';
        }

        let commercialRealEstateTypesList = [];
        if (commercialRealEstateTypes['Офис']) {
            commercialRealEstateTypesList.push('OFFICE');
        }
        if (commercialRealEstateTypes['Готовый бизнес']) {
            commercialRealEstateTypesList.push('READY_BUSINESS');
        }
        if (commercialRealEstateTypes['Магазин']) {
            commercialRealEstateTypesList.push('SHOP');
        }
        if (commercialRealEstateTypes['Подвальное помещение / Цокольный этаж']) {
            commercialRealEstateTypesList.push('BASEMENT');
        }

        if (commercialRealEstateTypesList.length != 0) {
            params += 'commercialRealEstateTypes=' + commercialRealEstateTypesList + '&';
        }

        if (realEstateStates.length != 0) {
            realEstateStates = realEstateStates.map(i => i.value);
            params += 'realEstateStates=' + realEstateStates + '&';
        }

        if (Number.isInteger(minArea)) {
            params += 'minArea=' + minArea +'&';
        }

        if (Number.isInteger(maxArea)) {
            params += 'maxArea=' + maxArea +'&';
        }

        if (Number.isInteger(minPlotArea)) {
            params += 'minPlotArea=' + minPlotArea +'&';
        }

        if (Number.isInteger(maxPlotArea)) {
            params += 'maxPlotArea=' + maxPlotArea +'&';
        }

        if (search != '') {
            params += 'search=' + search + '&';
        }

        if (Number.isInteger(page)) {
            params += 'page=' + (page - 1) + '&';
        }

        if(authorizationHeader){
            if(agentId){
                params += 'agentId=' + agentId.id + '&';
            }
            if(isDeleted !== null){
                params += 'isDeleted=' + isDeleted;
            }
        }
        else{
            params += '&isDeleted=false';
        }
        params+='&orderType=desc';

        window.scrollTo(0, 0);

        return axios.get(
            '/api/real-estate' + params,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        );
    }
    getAllMy(authorizationHeader){
        let params = "?";
        params += "orderType=desc&";
        params += 'isDeleted=false';

        return axios.get(
            '/api/real-estate/my' + params,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        );
        
    }
    getAllMyByFiltering(
        type, subDistricts, minPrice, maxPrice,
        series, apartmentComplexes, roomsAmount, commercialRealEstateTypes,
        realEstateStates, minArea, maxArea, minPlotArea, maxPlotArea, search,
        page, isDeleted, authorizationHeader) {
        
        let params = "?";

        if (type == 'Квартира') {
            params += 'type=APARTMENT&';
        } else if (type == 'Дома / Особняк') {
            params += 'type=HOUSE&';
        } else if (type == 'Коммерческая недвижимость') {
            params += 'type=COMMERCIAL&';
        } else if (type == 'Участок') {
            params += 'type=PLOT&';
        }

        
        if (Number.isInteger(page)) {
            params += 'page=' + (page - 1) + '&';
        }

        if (subDistricts.length > 0) {
            subDistricts = subDistricts.map(i => i.id);
            params += 'subDistricts=' + subDistricts + '&';
        }

        if (Number.isInteger(minPrice)) {
            params += 'minPrice=' + minPrice + '&';
        }

        if (Number.isInteger(maxPrice)) {
            params += 'maxPrice=' + maxPrice + '&';
        }

        if (series.length != 0) {
            series = series.map(i => i.id);
            params += 'series=' + series + '&';
        }

        if (apartmentComplexes.length != 0) {
            apartmentComplexes = apartmentComplexes.map(i => i.id);
            params += 'apartmentComplexes=' + apartmentComplexes + '&';
        }

        let roomsAmountList = [];
        if (roomsAmount['1']) {
            roomsAmountList.push('1');
        }
        if (roomsAmount['2']) {
            roomsAmountList.push('2');
        }
        if (roomsAmount['3']) {
            roomsAmountList.push('3');
        }
        if (roomsAmount['4+']) {
            roomsAmountList.push('4');
            roomsAmountList.push('5');
            roomsAmountList.push('6');
            roomsAmountList.push('7');
            roomsAmountList.push('8');
            roomsAmountList.push('9');
            roomsAmountList.push('10');
        }

        if (roomsAmountList.length != 0) {
            params += 'roomsAmount=' + roomsAmountList + '&';
        }

        let commercialRealEstateTypesList = [];
        if (commercialRealEstateTypes['Офис']) {
            commercialRealEstateTypesList.push('OFFICE');
        }
        if (commercialRealEstateTypes['Готовый бизнес']) {
            commercialRealEstateTypesList.push('READY_BUSINESS');
        }
        if (commercialRealEstateTypes['Магазин']) {
            commercialRealEstateTypesList.push('SHOP');
        }
        if (commercialRealEstateTypes['Подвальное помещение / Цокольный этаж']) {
            commercialRealEstateTypesList.push('BASEMENT');
        }

        if (commercialRealEstateTypesList.length != 0) {
            params += 'commercialRealEstateTypes=' + commercialRealEstateTypesList + '&';
        }

        if (realEstateStates.length != 0) {
            realEstateStates = realEstateStates.map(i => i.value);
            params += 'realEstateStates=' + realEstateStates + '&';
        }

        if (Number.isInteger(minArea)) {
            params += 'minArea=' + minArea +'&';
        }

        if (Number.isInteger(maxArea)) {
            params += 'maxArea=' + maxArea +'&';
        }

        if (Number.isInteger(minPlotArea)) {
            params += 'minPlotArea=' + minPlotArea +'&';
        }

        if (Number.isInteger(maxPlotArea)) {
            params += 'maxPlotArea=' + maxPlotArea +'&';
        }

        if (search != '') {
            params += 'search=' + search + '&';
        }

        if(isDeleted != null){
            params += 'isDeleted=' + isDeleted;
        }

        params+='&orderType=desc';

        window.scrollTo(0, 0);

        return axios.get(
            '/api/real-estate/my' + params,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        );
    }
    getImage(realEstateId, imageName){
        return axios.get(
            '/api/real-estate/img?realEstateId='+realEstateId+"&imageName="+imageName
        );
    }
    getHistories(page, authorizationHeader){
        return axios.get(
            '/api/real-estate/histories?page='+page,
            {
                headers: {
                    Authorization:authorizationHeader
                }  
            }
        );
    }
}

export default new RealEstateService();