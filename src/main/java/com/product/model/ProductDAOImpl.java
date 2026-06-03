package com.product.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class ProductDAOImpl implements ProductDAO{
	public static final String DRIVER="com.mysql.cj.jdbc.Driver";
	public static final String url = "jdbc:mysql://localhost:3306/farmily?serverTimezone=Asia/Taipei";
	public static final String user = "root";
	public static final String password = "123456";
	
	public static final String INSERT_STMT ="INSERT INTO product_detail (sub_cat_class_id, farmer_id, retail_price, group_price, unit_pricing_measure, product_image, is_group_buy, description, status, product_name) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	
//	一次性載入驅動
	static {
		try {
			Class.forName(DRIVER);
		}catch(ClassNotFoundException ce) {
			ce.printStackTrace();
		}
	}
	@Override
	public void insert(ProductVO productVO) {
		// TODO Auto-generated method stub
		try (Connection con = DriverManager.getConnection(url,user,password);
			PreparedStatement pstmt = con.prepareStatement(INSERT_STMT);){
			pstmt.setInt(1, 1);
	        pstmt.setInt(2, 1);
	        pstmt.setInt(3, productVO.getRetail_price());
	        pstmt.setInt(4, productVO.getGroup_price());
	        pstmt.setString(5,"元");
	        pstmt.setBytes(6, productVO.getProduct_image());
	        pstmt.setBoolean(7, productVO.getIs_group_buy());
	        pstmt.setString(8, productVO.getDescription());
	        pstmt.setString(9, "ACTIVE");
	        pstmt.setString(10, productVO.getProduct_name()); // 最後一個是第 10 個問號
	        
	        pstmt.executeUpdate();
		} catch (SQLException se) {
			// TODO Auto-generated catch block
			se.printStackTrace();
		}
	}
	@Override
	public void update(ProductVO productVO) {
	    // 1. 定義 SQL 語法（請根據你資料庫的欄位名稱調整）
	    String updatesql = "UPDATE product_detail SET  retail_price = ?, group_price = ? WHERE product_id = ?";
	    
	    // 2. 使用 try-with-resources 自動關閉資源，避免記憶體洩漏
	    try (Connection conn = DriverManager.getConnection(url,user,password);
	         PreparedStatement pstmt = conn.prepareStatement(updatesql)) {
	        
	        // 3. 依序填入 SQL 參數（注意：JDBC 的 index 從 1 開始）
	        pstmt.setInt(1, productVO.getRetail_price());
	        pstmt.setInt(2, productVO.getGroup_price());
	        pstmt.setInt(3, productVO.getProduct_id());
	     
	        
	        // 4. 執行更新
	        int rowCount = pstmt.executeUpdate();
	        
	        // (選填) 檢查是否更新成功
	        if (rowCount == 0) {
	            System.out.println("修改失敗：找不到該商品 ！");
	        } else {
	            System.out.println("修改成功，共影響了 " + rowCount + " 筆資料。");
	        }
	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	        // 實際專案中，建議拋出客製化 Exception 讓前端或 Service 層得知錯誤
	        throw new RuntimeException("資料庫修改商品失敗：" + e.getMessage());
	    }}
	@Override
	public void delete(Integer product_id) {
	  
	    }
	@Override
	public ProductVO findByPrimaryKey(Integer product_id) {
		ProductVO productVO = null;
		String GET_ONE_STMT = "SELECT product_id, product_name, retail_price, group_price FROM product_detail WHERE product_id = ?";

		// 💡 將 conn, pstmt, rs 全部放進 try () 括號中，這是 Java 最標準自動釋放資源的寫法
		try (Connection conn = DriverManager.getConnection(url, user, password);
			 PreparedStatement pstmt = conn.prepareStatement(GET_ONE_STMT)) {
			
			pstmt.setInt(1, product_id);

			// 💡 用 try-with-resources 同步控管 ResultSet
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					productVO = new ProductVO();
					// 💡 嚴格對應您的 SQL 語句，只抓這 4 個有查出來的欄位，其餘用不到的通通拿掉不抓
					productVO.setProduct_id(rs.getInt("product_id"));
					productVO.setProduct_name(rs.getString("product_name"));
					productVO.setRetail_price(rs.getInt("retail_price"));
					productVO.setGroup_price(rs.getInt("group_price"));
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		// 💡 完全不需要寫 finally 了！Java 會自動把 conn, pstmt, rs 關閉得一乾二淨。
		return productVO; 
	}


	@Override
	public List<ProductVO> getAll() {
	    List<ProductVO> list = new ArrayList<>();
	    String sql = "SELECT product_id,retail_price, group_price,product_image, description,product_name FROM product_detail";
	    
	    try (Connection conn = DriverManager.getConnection(url,user,password);
	         PreparedStatement pstmt = conn.prepareStatement(sql);
	         ResultSet rs = pstmt.executeQuery()) {
	        
	        while (rs.next()) {
	            ProductVO vo = new ProductVO();
	            vo.setProduct_id(rs.getInt("product_id"));
	            vo.setRetail_price(rs.getInt("retail_price"));
	            vo.setGroup_price(rs.getInt("group_price"));
	            vo.setProduct_image(rs.getBytes("product_image"));
	            vo.setDescription(rs.getString("description"));
	            vo.setProduct_name(rs.getString("product_name"));
	           
	            list.add(vo);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); 
	    }
	    return list;
	}
}
