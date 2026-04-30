import axios from "axios";

class UserService {
    signIn(email, password) {
        return axios.post(
            '/api/user/login', 
            {
                'email': email,
                'password': password
            }
        );
    }
    createUser(user, authorizationHeader){
        return axios.post(
            '/api/user',
            user,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        );
    }
    getAllUsersForAdmin(page, authorizationHeader){
        return axios.get(
            '/api/user/for-admin?page=' + page,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        )
    }
    getAllAgents(page, authorizationHeader){
        return axios.get(
            '/api/user/realtors?page=' + page,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        )
    }
    getAllAgentsList(){
        return axios.get(
            '/api/user/realtors-list'
        )
    }
    deleteUserById(id, authorizationHeader){
        return axios.delete(
            '/api/user/' + id,
            {
                headers: {
                    Authorization: authorizationHeader
                }
            }
        )
    }
    findUserByIdForSelect(id, userList){
        return userList.find(user => user.id === id);
    }
}

export default new UserService();