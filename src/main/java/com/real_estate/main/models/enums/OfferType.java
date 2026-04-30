package com.real_estate.main.models.enums;

public enum OfferType {
    BROKER{
        @Override
        public String toString() {
            return "Посредник";
        }
    }, //(ПОСРЕДНИК)
    REALTOR{
        @Override
        public String toString() {
            return "Риелтор";
        }
    },
    CONTRACTOR{
        @Override
        public String toString() {
            return "Подрядчик";
        }
    }, //ПОДРЯДЧИК(БАРТЕРШИК)
    OWNER{
        @Override
        public String toString() {
            return "Собственник";
        }
    } //ХОЗЯИН
}
