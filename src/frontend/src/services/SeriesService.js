import axios from "axios";

class SeriesService{
    getAll(){
        return axios.get(
            '/api/series'
        );
    }
    findSeriesByIdForSelect(id, seriesList){
        return seriesList.find(series => series.id === id);
    }
    getSeriesIdFromSeriesList(seriesList){
        return seriesList.map(series => series.id);
    }
}

export default new SeriesService();