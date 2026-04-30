import axios from "axios";

class DistrcictService{
    getAll(){
        return axios.get('/api/district');
    }
    getAllSubDistrictsFromDistricts(districts){
        return districts.flatMap(district => district.subDistrictDTOS.map(subDistrict => subDistrict.id));
    }
    findSubDistrictByIdForSelect(id, districts){
        let subDistrict = null;
        let isFound = false;
        
        districts.forEach(district => {
            if(isFound === false){
                subDistrict = district.subDistrictDTOS.find(subD => subD.id === id);
                if(subDistrict){
                    isFound = true; 
                }
            }
        });
        return subDistrict;

    }
    getSubDistrictIdsFromList(subDistricts){
        return subDistricts.map(subDistrict => subDistrict.id);
    }
}

export default new DistrcictService();