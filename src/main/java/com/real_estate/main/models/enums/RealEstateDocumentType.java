package com.real_estate.main.models.enums;

public enum RealEstateDocumentType {
    DDU{
        @Override
        public String toString() {
            return "ДДУ";
        }
    },
    TECH_PASSPORT{
        @Override
        public String toString() {
            return "Тех. паспорт";
        }
    },
    SALE_BUY_DEAL{
        @Override
        public String toString() {
            return "Договор купли-продажи";
        }
    },
    RED_BOOK{
        @Override
        public String toString() {
            return "Красная книга";
        }
    },
    GREEN_BOOK{
        @Override
        public String toString() {
            return "Зеленая книга";
        }
    }
}
