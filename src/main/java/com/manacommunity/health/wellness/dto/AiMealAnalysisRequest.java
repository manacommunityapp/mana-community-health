package com.manacommunity.health.wellness.dto;

import com.manacommunity.health.wellness.enums.WellnessEnums.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiMealAnalysisRequest {
    private String text;
    private String photoBase64;
    private MealType mealType;
}
