package com.product.service;

import java.util.List;

import com.product.model.ProductDAO;
import com.product.model.ProductDAOImpl;
import com.product.model.ProductVO;

public class ProductService {
	ProductDAO productDAO = new ProductDAOImpl();
	
	public void insert(ProductVO productVO) {
		productDAO.insert(productVO);
	}
	
	public List<ProductVO> getAll() {
		
		return productDAO.getAll();
	}
	public ProductVO getOneProduct(Integer productId) {
	    // 💡 直接呼叫您剛剛寫好的精簡版 DAO 查詢方法並回傳
	    return productDAO.findByPrimaryKey(productId); 
	}
	public void update(ProductVO productVO) {
	    // 呼叫 DAO 的 update 方法，將資料寫入資料庫
		productDAO.update(productVO);
	}
}
