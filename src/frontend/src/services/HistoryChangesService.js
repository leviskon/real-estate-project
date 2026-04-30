import axios from "axios";

class HistoryChangesService{
    getAll(page, authorizationHeader){
        return axios.get(
            '/api/real-estate/histories?page='+page,
            {
                headers:{
                    Authorization: authorizationHeader
                }
            }
        );
    }
}

export default new HistoryChangesService();