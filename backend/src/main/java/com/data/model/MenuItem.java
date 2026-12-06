package com.data.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
	@Table(name = "menu_items")
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	public class MenuItem {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false, length = 150)
	    private String name;

	    @Column(length = 500)
	    private String description;

	    @Column(nullable = false, precision = 10, scale = 2)
	    private BigDecimal price;

	    @Column(length = 500)
	    private String imageUrl;

	    @Builder.Default
	    @Column(nullable = false)
	    private boolean available = true;

	    @ManyToOne(fetch = FetchType.EAGER)// used in parent child relations
	    @JoinColumn(name = "category_id", nullable = false)
	    private Category category;

	    @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "restaurant_id")
	    private Restaurant restaurant;
	}



