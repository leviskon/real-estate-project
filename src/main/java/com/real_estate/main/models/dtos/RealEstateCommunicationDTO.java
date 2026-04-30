package com.real_estate.main.models.dtos;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealEstateCommunicationDTO {
    Long id;
    Long communicationId;
    String communicationName;
}
