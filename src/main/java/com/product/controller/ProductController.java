package com.product.controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import com.product.model.ProductVO;
import com.product.service.ProductService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/product/controller")
@MultipartConfig(maxFileSize = 1024 * 1024 * 5)
public class ProductController extends HttpServlet {
    
    private ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) 
            throws ServletException, IOException {
        doProcess(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) 
            throws ServletException, IOException {
        doProcess(req, res);
    }

    private void doProcess(HttpServletRequest req, HttpServletResponse res) 
            throws ServletException, IOException {
        
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action"); 
        
      
        // 1. 處理查詢全部 
       
        if ("getAll".equals(action)) {
            try {
            	
            	/***************************1.接收請求參數 - 輸入格式的錯誤處理**********************/
            	
            	
            	
            	
            	/***************************2.開始查詢資料****************************************/
                List<ProductVO> list = productService.getAll(); 
                req.setAttribute("productList", list); 
            	/***************************3.查詢完成,準備轉交(Send the Success view)************/
             
                req.getRequestDispatcher("/listAllProduct.jsp").forward(req, res);
            } catch (Exception e) {
                e.printStackTrace();
                res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "查詢失敗");
            }
            return; 
        }
        
        // ========================================================
        // 2. 處理「新增商品」 
        // ========================================================
        if ("insert".equals(action)) {
            try {
            	
               	/***************************1.接收請求參數 - 輸入格式的錯誤處理**********************/
                String name = req.getParameter("product_name");
                String description = req.getParameter("description");
                String unit = req.getParameter("unit_pricing_measure");
                
                // 💡 這裡如果填非數字，會自動觸發 NumberFormatException 掉入底下 catch
                Integer price = Integer.valueOf(req.getParameter("retail_price"));
                Integer groupPrice = Integer.valueOf(req.getParameter("group_price"));
                
                // 💡 這裡如果填負數，我們主動丟出 IllegalArgumentException 掉入底下 catch
                if (price < 0 || groupPrice < 0) {
                    throw new IllegalArgumentException("商品價格或團購價格不能為負數！");
                }
                
                String isGroupBuyParam = req.getParameter("is_group_buy");
                Boolean isGroupBuy = "true".equals(isGroupBuyParam);

                Part filePart = req.getPart("product_image");
                byte[] productImage = null;
                if (filePart != null && filePart.getSize() > 0) {
                    try (InputStream is = filePart.getInputStream()) {
                        productImage = is.readAllBytes();
                    }
                }
                /***************************2.開始修改資料*****************************************/
                ProductVO productVO = new ProductVO();
                productVO.setProduct_name(name);
                productVO.setRetail_price(price);
                productVO.setGroup_price(groupPrice);
                productVO.setDescription(description);
                productVO.setIs_group_buy(isGroupBuy);
                productVO.setProduct_image(productImage);
                productVO.setUnit_pricing_measure(unit);

                productService.insert(productVO);
            	/***************************3.修改完成,準備轉交(Send the Success view)*************/
                // 新增完畢後重新導向到全查路由
                res.sendRedirect(req.getContextPath() + "/product/controller?action=getAll");
                
            } catch (Exception e) {
                e.printStackTrace();
                // 💡 這裡會動態抓到「不能為負數」或「NumberFormatException」的錯誤訊息
                String errorMsg = e instanceof IllegalArgumentException ? e.getMessage() : "輸入格式錯誤或填寫不完整";
                req.setAttribute("errorMsg", "新增失敗：" + errorMsg);
                
                // 如果失敗，退回到根目錄的 "/addProduct.jsp"
                req.getRequestDispatcher("/addProduct.jsp").forward(req, res);
            }
            return; 
        }
        
        
        // ========================================================
        // 💡 3. 新增路由：點擊列表修改按鈕時，先查出單筆舊資料並轉交
        // ========================================================
        if ("getOne_For_Update".equals(action)) {
            try {
                /***************************1.接收請求參數***************************************/
                Integer productId = Integer.valueOf(req.getParameter("product_id"));
                
                /***************************2.開始查詢資料***************************************/
                // 呼叫 Service 查出這一筆商品的完整資料
                // ⚠️ 請確認您的 ProductService 裡面查詢單筆的方法名稱是否為 getOneProduct
                ProductVO productVO = productService.getOneProduct(productId); 
                
                /***************************3.查詢完成,準備轉交***********************************/
                req.setAttribute("productVO", productVO); // 將查到的資料存入 request
                
                // 轉發到修改頁面 (如果您的 updateProduct.jsp 在 product 資料夾內，請改成 "/product/updateProduct.jsp")
                req.getRequestDispatcher("/updateProduct.jsp").forward(req, res);
                
            } catch (Exception e) {
                e.printStackTrace();
                // 如果查詢失敗，彈回全查列表頁
                res.sendRedirect(req.getContextPath() + "/product/controller?action=getAll");
            }
            return;
        }

        
        
        
        
        if ("update".equals(action)) {
            ProductVO productVO = new ProductVO(); 
            
            try {
                /***************************1.接收請求參數 - 輸入格式的錯誤處理**********************/
                // 💡 使用防禦性讀取，避免一開始或 catch 裡轉換失敗
                String reqProductId = req.getParameter("product_id");
                String reqPrice = req.getParameter("retail_price");
                String reqGroupPrice = req.getParameter("group_price");
                
                Integer productId = (reqProductId != null && !reqProductId.trim().isEmpty()) ? Integer.valueOf(reqProductId.trim()) : null;
                Integer price = (reqPrice != null && !reqPrice.trim().isEmpty()) ? Integer.valueOf(reqPrice.trim()) : 0;
                Integer groupPrice = (reqGroupPrice != null && !reqGroupPrice.trim().isEmpty()) ? Integer.valueOf(reqGroupPrice.trim()) : 0;
                
                // 先把資料塞進 VO 物件做為基礎備份
                productVO.setProduct_id(productId);
                productVO.setRetail_price(price);
                productVO.setGroup_price(groupPrice);
                productVO.setProduct_name(req.getParameter("product_name"));
                productVO.setUnit_pricing_measure(req.getParameter("unit_pricing_measure"));
                
                // 💡 負數檢查邏輯
                if (price < 0 || groupPrice < 0) {
                    throw new IllegalArgumentException("商品價格或團購價格不能為負數！");
                }
                
                /***************************2.開始修改資料*****************************************/
                productService.update(productVO);
                
                /***************************3.修改完成,準備轉交***********************************/
                res.sendRedirect(req.getContextPath() + "/product/controller?action=getAll");
                return; 
                
            } catch (Exception e) {
                e.printStackTrace(); // 💡 請去 Eclipse 的 Console 主控台看這裡印出的紅字報錯！
                
                String errorMsg = e instanceof IllegalArgumentException ? e.getMessage() : "輸入格式錯誤（請輸入有效數字）";
                req.setAttribute("errorMsg", "修改失敗：" + errorMsg);
                
                // 💡 最安全的補件防線：如果上面有缺，用最保險的方式把字串塞回去，絕對不允許二次噴錯
                try {
                    if (productVO.getProduct_id() == null && req.getParameter("product_id") != null) {
                        productVO.setProduct_id(Integer.valueOf(req.getParameter("product_id").trim()));
                    }
                } catch(Exception ex) {}
                
                productVO.setProduct_name(req.getParameter("product_name"));
                productVO.setUnit_pricing_measure(req.getParameter("unit_pricing_measure"));
                
                // 再度把打錯的字串嘗試塞回，讓頁面能夠回顯
                try { productVO.setRetail_price(Integer.valueOf(req.getParameter("retail_price").trim())); } catch(Exception ex) {}
                try { productVO.setGroup_price(Integer.valueOf(req.getParameter("group_price").trim())); } catch(Exception ex) {}
                
                req.setAttribute("productVO", productVO); 
                
                // 💡 終極確認：請確認您的 updateProduct.jsp 是否在根目錄 webapp 底下。
                // 如果是在某個資料夾內（例如 webapp/product/updateProduct.jsp），請改成 "/product/updateProduct.jsp"
                req.getRequestDispatcher("/updateProduct.jsp").forward(req, res);
            }
            return; 
        }

        
        
    }
}
