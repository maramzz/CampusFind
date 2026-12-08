
package com.campusfind.itemservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campusfind.itemservice.models.Item;
import com.campusfind.itemservice.models.ItemStatus;
import com.campusfind.itemservice.models.ItemType;
import com.campusfind.itemservice.service.ItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;

@RestController
@Tag(
	    name = "Items",
	    description = "Management of lost and found items on campus"
	)
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // create a new item
    @PostMapping
    @Operation(summary = "Create an item", description = "Creates a new lost or found item.")
    public ResponseEntity<Item> createItem(
            @Valid @RequestBody Item item) {

        Item createdItem = itemService.createItem(item);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdItem);
    }

    // get all items
    @GetMapping
    @Operation(summary = "Get all items", description = "Retrieves all items registered in the system.")
    public ResponseEntity<List<Item>> getAllItems() {
        return ResponseEntity.ok(itemService.getAllItems());
    }

    // get one item by ID
    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID", description = "Retrieves an item using its unique identifier.")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItemById(id));
    }
    
    @GetMapping("/type/{type}")
    @Operation(summary = "Get items by type", description = "Retrieves items according to their type: LOST or FOUND.")
    public ResponseEntity<List<Item>> getItemsByType(
            @PathVariable ItemType type) {

        return ResponseEntity.ok(
                itemService.getItemsByType(type));
    }
    @GetMapping("/category/{category}")
    @Operation(summary = "Get items by category", description = "Retrieves items belonging to a specific category.")
    public ResponseEntity<List<Item>> getItemsByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                itemService.getItemsByCategory(category));
    }
    @GetMapping("/status/{status}")
    @Operation(summary = "Get items by status", description = "Retrieves items according to their current status.")
    public ResponseEntity<List<Item>> getItemsByStatus(
            @PathVariable ItemStatus status) {

        return ResponseEntity.ok(itemService.getItemsByStatus(status));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search items by title", description = "Searches for items whose title matches the provided keyword.")
    public ResponseEntity<List<Item>> searchItemsByTitle(
            @RequestParam String title) {

        return ResponseEntity.ok(itemService.searchItemsByTitle(title));
    }
    
    @GetMapping("/filter")
    @Operation(summary = "Filter items", description = "Filters items using both type and status.")
    public ResponseEntity<List<Item>> getItemsByTypeAndStatus(
            @RequestParam ItemType type,
            @RequestParam ItemStatus status) {

        return ResponseEntity.ok(
            itemService.getItemsByTypeAndStatus(type, status)
        );
    }

    // update an item
    @PutMapping("/{id}")
    @Operation(summary = "Update an item", description = "Updates the information of an existing item.")
    public ResponseEntity<Item> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody Item item) {

        return ResponseEntity.ok(
                itemService.updateItem(id, item));
    }
    

    // delete an item
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an item", description = "Permanently deletes an item using its ID.")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
