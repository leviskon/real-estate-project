package com.real_estate.main.models.enums;

public enum RealEstateDealType {
    SALE{
        @Override
        public String toString() {
            return "Продажа";
        }
    },
    RENT{
        @Override
        public String toString() {
            return "Аренда";
        }
    },
//    TAKE_RENT{
//        @Override
//        public String toString() {
//            return "Сниму";
//        }
//    },
    BUY{
        @Override
        public String toString() {
            return "Купля";
        }
    }
}
