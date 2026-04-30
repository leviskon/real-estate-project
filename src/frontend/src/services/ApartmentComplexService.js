import axios from "axios";

class ApartmentComplexService{
    getAll(){
        return axios.get(
            '/api/apartment-complex'
        );
    }
    findApartmentComplexByIdForSelect(id, apartmentComplexes){
        return apartmentComplexes ? apartmentComplexes.find(apartmentComplex => apartmentComplex.id === id) : null;
    }
    getApartmentComplexIdsFromList(apartmentComplexList){
        return apartmentComplexList.map(apartmentComplex => apartmentComplex.id);
    }

    create(name, authorizationHeader) {
        return axios.post(
            '/api/apartment-complex',
            {
                name: name
            },
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        )
    }
    edit(id, name, authorizationHeader) {
        return axios.put(
            '/api/apartment-complex/' + id,
            {
                name: name
            },
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        )
    }
}

export default new ApartmentComplexService();