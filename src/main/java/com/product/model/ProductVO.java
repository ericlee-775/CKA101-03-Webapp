package com.product.model;

import java.io.Serializable;

public class ProductVO implements Serializable{

	private Integer product_id;
	private Integer sub_cat_class_id;
	private Integer farmer_id;
	private Integer retail_price;
	private Integer group_price;
	private String unit_pricing_measure;
	private byte[] product_image;
	private Boolean is_group_buy;
	private String description;
	private String status;
	private String product_name;
	public Integer getProduct_id() {
		return product_id;
	}
	public void setProduct_id(Integer product_id) {
		this.product_id = product_id;
	}
	public Integer getSub_cat_class_id() {
		return sub_cat_class_id;
	}
	public void setSub_cat_class_id(Integer sub_cat_class_id) {
		this.sub_cat_class_id = sub_cat_class_id;
	}
	public Integer getFarmer_id() {
		return farmer_id;
	}
	public void setFarmer_id(Integer farmer_id) {
		this.farmer_id = farmer_id;
	}
	public Integer getRetail_price() {
		return retail_price;
	}
	public void setRetail_price(Integer retail_price) {
		this.retail_price = retail_price;
	}
	public Integer getGroup_price() {
		return group_price;
	}
	public void setGroup_price(Integer group_price) {
		this.group_price = group_price;
	}
	public String getUnit_pricing_measure() {
		return unit_pricing_measure;
	}
	public void setUnit_pricing_measure(String unit_pricing_measure) {
		this.unit_pricing_measure = unit_pricing_measure;
	}
	public byte[] getProduct_image() {
		return product_image;
	}
	public void setProduct_image(byte[] product_image) {
		this.product_image = product_image;
	}
	public Boolean getIs_group_buy() {
		return is_group_buy;
	}
	public void setIs_group_buy(Boolean is_group_buy) {
		this.is_group_buy = is_group_buy;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getProduct_name() {
		return product_name;
	}
	public void setProduct_name(String product_name) {
		this.product_name = product_name;
	}
	
	
	
}