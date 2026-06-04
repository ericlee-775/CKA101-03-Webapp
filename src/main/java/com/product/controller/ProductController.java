package com.product.controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedList;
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
         // 1. 建立一個清單，用來收集所有的錯誤訊息
         List<String> errorMsgs = new LinkedList<String>();
         
         try {
             /***************************1. 接收請求參數與欄位驗證**********************/
             String name = req.getParameter("product_name");
             String description = req.getParameter("description");
             String unit = req.getParameter("unit_pricing_measure");
             String reqPrice = req.getParameter("retail_price");
             String reqGroupPrice = req.getParameter("group_price");

             // 🛑 驗證 1：檢查商品名稱
             if (name == null || name.trim().isEmpty()) {
                 errorMsgs.add("商品名稱不能為空白！");
             }
             
             // 🛑 驗證 2：檢查計價單位
             if (unit == null || unit.trim().isEmpty()) {
                 errorMsgs.add("計價單位不能為空白！");
             }
             
             // 🛑 驗證 3：檢查價格是否空白與格式
             Integer price = null;
             Integer groupPrice = null;
             
             if (reqPrice == null || reqPrice.trim().isEmpty()) {
                 errorMsgs.add("零售價格不能為空白！");
             } else {
                 try {
                     price = Integer.valueOf(reqPrice.trim());
                     // 🛑 驗證 4：如果數字格式正確，再檢查是不是負數
                     if (price < 0) {
                         errorMsgs.add("零售價格不能為負數！");
                     }
                 } catch (NumberFormatException e) {
                     errorMsgs.add("零售價格請輸入有效的整數數字！");
                 }
             }
             
             if (reqGroupPrice == null || reqGroupPrice.trim().isEmpty()) {
                 errorMsgs.add("團購價格不能為空白！");
             } else {
                 try {
                     groupPrice = Integer.valueOf(reqGroupPrice.trim());
                     // 🛑 驗證 5：如果數字格式正確，再檢查是不是負數
                     if (groupPrice < 0) {
                         errorMsgs.add("團購價格不能為負數！");
                     }
                 } catch (NumberFormatException e) {
                     errorMsgs.add("團購價格請輸入有效的整數數字！");
                 }
             }

             // 🚨 終極檢查：如果上面的驗證有任何一項沒過，立刻主動拋出例外，阻止程式往下執行新增
             if (!errorMsgs.isEmpty()) {
                 throw new IllegalArgumentException("欄位資料有誤");
             }

             // 處理其他參數
             String isGroupBuyParam = req.getParameter("is_group_buy");
             Boolean isGroupBuy = "true".equals(isGroupBuyParam);

             // 處理圖片
             Part filePart = req.getPart("product_image");
             byte[] productImage = null;
             if (filePart != null && filePart.getSize() > 0) {
                 try (InputStream is = filePart.getInputStream()) {
                     productImage = is.readAllBytes();
                 }
             }

             /***************************2. 開始新增資料*****************************************/
             ProductVO productVO = new ProductVO();
             productVO.setProduct_name(name);
             productVO.setRetail_price(price);
             productVO.setGroup_price(groupPrice);
             productVO.setDescription(description);
             productVO.setIs_group_buy(isGroupBuy);
             productVO.setProduct_image(productImage);
             productVO.setUnit_pricing_measure(unit);

             productService.insert(productVO);

             /***************************3. 新增完成, 重新導向***********************************/
             res.sendRedirect(req.getContextPath() + "/product/controller?action=getAll");
             return; 

         } catch (Exception e) {
             e.printStackTrace(); // 在主控台印出紅字報錯
             
             // 💡 關鍵：把剛剛收集到的所有錯誤訊息，用 <br>（網頁換行標籤）串接在一起
             String finalErrorMsg = "";
             
             if (!errorMsgs.isEmpty()) {
                 // 如果是我們自己檢查出來的錯誤，把 list 裡面的內容全部串起來
                 finalErrorMsg = String.join("<br> ⚠️ ", errorMsgs);
             } else {
                 // 如果是其他突發的系統錯誤（例如圖片讀取失敗），給予預設提示
                 finalErrorMsg = "系統錯誤或填寫不完整：" + e.getMessage();
             }
             
             // 🎯 傳遞這串「包含多個錯誤」的大字串給 JSP
             req.setAttribute("errorMsg", "新增失敗：<br> ⚠️ " + finalErrorMsg);
             
             // ↩️ 安全退回新增頁面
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
            List<String> errorMsgs = new LinkedList<String>(); // 1. 建立用來收集所有錯誤的清單
            
            try {
                /***************************1. 接收請求參數與完整欄位檢查**********************/
                String reqProductId = req.getParameter("product_id");
                String reqPrice = req.getParameter("retail_price");
                String reqGroupPrice = req.getParameter("group_price");
                String reqName = req.getParameter("product_name");
                String reqUnit = req.getParameter("unit_pricing_measure");
                
                // 💡 預先將不用轉型的字串，以及編號塞進 VO 做備份（確保退回頁面時欄位不會不見）
                Integer productId = (reqProductId != null && !reqProductId.trim().isEmpty()) ? Integer.valueOf(reqProductId.trim()) : null;
                productVO.setProduct_id(productId);
                productVO.setProduct_name(reqName);
                productVO.setUnit_pricing_measure(reqUnit);

                // 🛑 檢查 1：零售價格是否空白與格式、負數
                Integer price = 0;
                if (reqPrice == null || reqPrice.trim().isEmpty()) {
                    errorMsgs.add("零售價格不能為空白！");
                } else {
                    try {
                        price = Integer.valueOf(reqPrice.trim());
                        if (price < 0) {
                            errorMsgs.add("零售價格不能為負數！");
                        }
                    } catch (NumberFormatException e) {
                        errorMsgs.add("零售價格請輸入有效的整數數字！");
                    }
                }
                
                // 🛑 檢查 2：團購價格是否空白與格式、負數
                Integer groupPrice = 0;
                if (reqGroupPrice == null || reqGroupPrice.trim().isEmpty()) {
                    errorMsgs.add("團購價格不能為空白！");
                } else {
                    try {
                        groupPrice = Integer.valueOf(reqGroupPrice.trim());
                        if (groupPrice < 0) {
                            errorMsgs.add("團購價格不能為負數！");
                        }
                    } catch (NumberFormatException e) {
                        errorMsgs.add("團購價格請輸入有效的整數數字！");
                    }
                }
                
                // 將這次檢查完（或轉換成功）的價格塞回 VO，供頁面回顯
                productVO.setRetail_price(price);
                productVO.setGroup_price(groupPrice);

                // 🚨 終極檢查點：如果清單裡面有任何一條錯誤，才主動拋出例外，阻斷往下的 update 執行！
                if (!errorMsgs.isEmpty()) {
                    throw new IllegalArgumentException("欄位資料驗證失敗");
                }
                
                /***************************2. 開始修改資料*****************************************/
                productService.update(productVO);
                
                /***************************3. 修改完成, 準備轉交***********************************/
                res.sendRedirect(req.getContextPath() + "/product/controller?action=getAll");
                return; 
                
            } catch (Exception e) {
                e.printStackTrace(); 
                
                // 💡 關鍵：把剛剛 List 收集到的所有錯誤訊息，用網頁的換行標籤 <br> 串接成一大串字串
                String finalErrorMsg = "";
                if (!errorMsgs.isEmpty()) {
                    finalErrorMsg = String.join("<br> ⚠️ ", errorMsgs);
                } else {
                    finalErrorMsg = "輸入格式錯誤（請輸入有效數字）";
                }
                
                // 🎯 將這一整串「打包了所有錯誤」的字串，塞給 JSP 的 ${errorMsg}
                req.setAttribute("errorMsg", "修改失敗：<br> ⚠️ " + finalErrorMsg);
                
                // 💡 將備份好資料的 productVO 重新傳回，對接 JSP 讓資料欄位維持原樣（回顯）
                req.setAttribute("productVO", productVO); 
                
                req.getRequestDispatcher("/updateProduct.jsp").forward(req, res);
            }
            return; 
        }

        
        
    }
}
