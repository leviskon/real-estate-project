package com.real_estate.main.models.enums;

public enum RealEstateStatus {
    USUAL{
        @Override
        public String toString() {
            return "";
        }
    },  //ОБЫЧНЫЙ
    URGENT{
        @Override
        public String toString() {
            return "Срочный";
        }
    },
    REDEMPTION{
        @Override
        public String toString() {
            return "Выкупной";
        }
    },
    EXCLUSIVE{
        @Override
        public String toString() {
            return "Эксклюзивный";
        }
    },
    ALTERNATIVE{
        @Override
        public String toString() {
            return "Альтернативный";
        }
    }
}
