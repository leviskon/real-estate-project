package com.real_estate.main.models.enums;

public enum RealEstateFurniture {
    WITH_FURNITURE{
        @Override
        public String toString() {
            return "С мебелью";
        }
    },
    WITHOUT_FURNITURE{
        @Override
        public String toString() {
            return "Без мебели";
        }
    },
    WITH_FURNITURE_AND_TECHNIQUE{
        @Override
        public String toString() {
            return "С мебелью и техникой";
        }
    },
    PARTLY_WITH_FURNITURE{
        @Override
        public String toString() {
            return "Частично с мебелью";
        }
    }
}
