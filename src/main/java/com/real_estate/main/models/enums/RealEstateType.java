package com.real_estate.main.models.enums;

public enum RealEstateType {
    APARTMENT{
        @Override
        public String toString() {
            return "Квартира";
        }
    },
    HOUSE{
        @Override
        public String toString() {
            return "Дом / Особняк";
        }
    },
    COMMERCIAL{
        @Override
        public String toString() {
            return "Коммерческая";
        }
    },
    PLOT{
        @Override
        public String toString() {
            return "Участок";
        }
    }
}
