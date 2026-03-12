package com.albion.market.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ItemPriceDTO {
    

    @JsonProperty("item_id")
    private String itemId;

    @JsonProperty("city")
    private String City;

    @JsonProperty("sell_price_min") 
    private Integer sellPriceMin;


}
