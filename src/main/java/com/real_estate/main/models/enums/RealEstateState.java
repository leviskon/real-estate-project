package com.real_estate.main.models.enums;

public enum RealEstateState {
    PASSED_PSO{
        @Override
        public String toString() {
            return "Сдан ПСО";
        }
    },
    UNDER_CONSTRUCTION_PSO{
        @Override
        public String toString() {
            return "Строящиеся ПСО";
        }
    },
    EURO_REPAIR{
        @Override
        public String toString() {
            return "Евроремонт";
        }
    },
    GOOD{
        @Override
        public String toString() {
            return "Хорошее";
        }
    },
    MIDDLE{
        @Override
        public String toString() {
            return "Среднее";
        }
    },
    NO_REPAIR{
        @Override
        public String toString() {
            return "Без ремонта";
        }
    },
    DESIGN{
        @Override
        public String toString() {
            return "Дизайнерский";
        }
    }
}
