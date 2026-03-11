package com.access.productInventoryTracker.dto;

/**
 * Record is used instead of a class because DTOs are pure data carriers —
 * records provide built-in immutability, auto-generated equals/hashCode/toString,
 * and eliminate boilerplate, making the intent of "immutable data transfer" explicit at the language level.
 */
public record ProductDTO(Long id, String name, double price, String category, boolean available) {
}
