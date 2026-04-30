import axios from "axios";

class CommunicationService{
    getAll(authorizationHeader){
        return axios.get(
            '/api/communication',
            {
                headers:{
                    Authorization: authorizationHeader
                }
            }
        );
    }
    getIdFromCommunications(communications){
        return communications.map(communication => communication.id);
    }
    getCommunicationIdFromSelectedCommunications(selectedCommunications){
        return selectedCommunications.map(selectedCommunication => selectedCommunication.id);
    }
    getCommunicationIdFromRealEstateCommunications(realEstateCommunications){
        return realEstateCommunications.map(realEstateCommunication => realEstateCommunication.communicationId);
    }
    findCommunicationsByIdForSelect(ids, communications){
        return communications.filter(communication => ids.includes(communication.id));
    }
}

export default new CommunicationService();