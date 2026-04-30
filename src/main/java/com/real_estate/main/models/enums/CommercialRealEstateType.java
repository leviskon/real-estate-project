package com.real_estate.main.models.enums;

public enum CommercialRealEstateType {
    OFFICE{
        @Override
        public String toString() {
            return "Офис";
        }
    },
    READY_BUSINESS{
        @Override
        public String toString() {
            return "Готовый бизнес";
        }
    },
    SHOP{
        @Override
        public String toString() {
            return "Магазин";
        }
    },
    BASEMENT{
        @Override
        public String toString() {
            return "Подвальное помещение";
        }
    }
}
