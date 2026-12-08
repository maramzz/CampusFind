package com.campusfind.claimservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.campusfind.claimservice.dto.ItemResponse;

@FeignClient(name = "ITEM-SERVICE")
public interface ItemClient {

    @GetMapping("/api/items/{id}")
    ItemResponse getItemById(@PathVariable("id") Long id);
}