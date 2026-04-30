package com.real_estate.main.models.enums;

public enum RealEstateChangeAction {
    CREATED{
        @Override
        public String toString() {
            return "Создана";
        }
    },
    UPDATED{
        @Override
        public String toString() {
            return "Отредактирована";
        }
    },
    DELETED{
        @Override
        public String toString() {
            return "Удалена";
        }
    },
    RESUMED{
        @Override
        public String toString() {
            return "Возобновлена";
        }
    }
}
