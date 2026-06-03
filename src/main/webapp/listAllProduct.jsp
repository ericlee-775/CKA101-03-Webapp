<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>商品清單列表</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { width: 95%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ccc; padding: 10px; text-align: center; }
        th { background-color: #f4f4f4; }
        img { max-width: 80px; max-height: 80px; object-fit: cover; }
        .nav-link { display: inline-block; margin-bottom: 20px; color: #4CAF50; text-decoration: none; font-weight: bold; font-size: 16px; }
        .badge-on { background-color: #e6f7ff; color: #1890ff; border: 1px solid #91d5ff; padding: 4px 8px; border-radius: 4px; font-size: 13px; }
        .badge-off { background-color: #fff1f0; color: #f5222d; border: 1px solid #ffa39e; padding: 4px 8px; border-radius: 4px; font-size: 13px; }
        
        /* 💡 新增：修改按鈕的樣式 */
        .btn-update { background-color: #ff9800; color: white; border: none; padding: 6px 12px; border-radius: 4px; cursor: pointer; font-weight: bold; font-size: 14px; }
        .btn-update:hover { background-color: #e68a00; }
    </style>
</head>
<body>

    <!-- 💡 確保超連結精準連回位於 webapp 根目錄下的新增頁面 -->
    <a class="nav-link" href="${pageContext.request.contextPath}/addProduct.jsp">➕ 前往新增商品</a>

    <h2>📦 當前現存商品清單</h2>

    <!-- 💡 條件檢查：當清單為空 -->
    <c:if test="${empty productList}">
        <p style="color: gray;">目前資料庫中沒有任何商品。</p>
    </c:if>

    <!-- 💡 條件檢查：當清單不為空 -->
    <c:if test="${not empty productList}">
        <table>
            <thead>
                <tr>
                    <th>商品編號</th>
                    <th>商品圖片</th>
                    <th>商品名稱</th>
                    <th>零售價格</th>
                     <th>團購價格</th>
                    <th>商品描述</th>
                    <!-- 💡 新增 1：操作標頭欄位 -->
                    <th>功能操作</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="product" items="${productList}">
                    <tr>
                        <!-- 💡 提示：請確認您的 VO 欄位名稱是下底線還是駝峰式 (e.g. productId) -->
                        <td>${product.product_id}</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty product.product_image}">
                                    <!-- 💡 修正關鍵：不使用 <% %> 腳本，直接利用常數 1 代表 page 作用域，完美繞過環境編譯錯誤 -->
                                    <c:set var="prod" value="${pageScope.product}" />
                                    <%
                                        try {
                                            // 使用數字 1 代替 PageContext.PAGE_SCOPE 常數，Eclipse 就不會找不到型態
                                            Object pObj = pageContext.getAttribute("product", 1);
                                            if (pObj != null) {
                                                // 使用反射動態呼交，徹底避免需要 import 或是強轉型特定 VO 類別的風險
                                                java.lang.reflect.Method getImgMethod = pObj.getClass().getMethod("getProduct_image");
                                                byte[] imgBytes = (byte[]) getImgMethod.invoke(pObj);
                                                if (imgBytes != null) {
                                                    String base64Image = java.util.Base64.getEncoder().encodeToString(imgBytes);
                                                    pageContext.setAttribute("base64Image", base64Image, 1);
                                                }
                                            }
                                        } catch (Exception e) {
                                            // 捕捉任何潛在的反射或轉碼異常
                                        }
                                    %>
                                    <c:choose>
                                        <c:when test="${not empty base64Image}">
                                            <img src="data:image/jpeg;base64,${base64Image}" alt="商品圖片">
                                        </c:when>
                                        <c:otherwise>
                                            <span style="color: #f5222d;">圖片損壞</span>
                                        </c:otherwise>
                                    </c:choose>
                                    <%-- 💡 每次迴圈結束後清除變數，防止下一筆無圖片商品誤用舊資料 --%>
                                    <c:remove var="base64Image" scope="page" />
                                </c:when>
                                <c:otherwise>
                                    <span style="color: #999;">暫無圖片</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><strong>${product.product_name}</strong></td>
                        <td style="color: red; font-weight: bold;">$ ${product.retail_price}</td>
                          <td style="color: blue; font-weight: bold;">$ ${product.group_price}</td>
                        
                        <td>${product.description}</td>
                        
                        <!-- 💡 新增 2：獨立表單送出修改請求（最符合商用規格的安全做法） -->
                        <td>
                            <form action="${pageContext.request.contextPath}/product/controller" method="POST" >
                                <!-- 告訴 Controller 目前要做 getOne_For_Update 的動作 -->
                                <input type="hidden" name="action" value="getOne_For_Update">
                                <!-- 帶入當前這一列商品的唯一編號 (主鍵) -->
                                <input type="hidden" name="name" value="productId" style="display:none;"> <!-- 預留備註 -->
                                <input type="hidden" name="product_id" value="${product.product_id}">
                                 <input type="hidden" name="unit_pricing_measure" value="${product.unit_pricing_measure}">
                                <button type="submit" class="btn-update">✏️ 修改</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:if>

</body>
</html>
