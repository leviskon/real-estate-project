class EnumService{
    findFromEnum(name, enumList){
        return enumList.find(enm => enm.name === name);
    }
}

export default new EnumService();