package com.real_estate.main.models.enums;

public enum PaymentType {
    INSTALLMENTS_POSSIBLE{
        @Override
        public String toString() {
            return "Возможна рассрочка";
        }
    },
    HOME_BARTER{
        @Override
        public String toString() {
            return "Бартер на дом";
        }
    },
    APARTMENT_BARTER{
        @Override
        public String toString() {
            return "Бартер на квартиру";
        }
    },
    CAR_BARTER{
        @Override
        public String toString() {
            return "Бартер на машину";
        }
    },
    CASH{
        @Override
        public String toString() {
            return "Наличка";
        }
    }
}
