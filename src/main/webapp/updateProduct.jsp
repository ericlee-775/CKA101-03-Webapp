<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>修改商品價格</title>
<style>
    body { font-family: Arial, sans-serif; margin: 30px; background-color: #f9f9f9; }
    .form-container { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 0 10px rgba(0,0,0,0.1); max-width: 500px; }
    .form-group { margin-bottom: 15px; }
    .form-group label { display: block; margin-bottom: 5px; font-weight: bold; }
    .form-group input[type="text"], .form-group input[type="number"] { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #ccc; border-radius: 4px; }
    .form-group input[readonly] { background-color: #eee; cursor: not-allowed; }
    .error-block { color: red; font-weight: bold; margin-bottom: 15px; }
    .btn-submit { background-color: #4CAF50; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; }
    .btn-submit:hover { background-color: #45a049; }
    .info-text { padding: 8px; background: #f0f0f0; border-radius: 4px; color: #555; }
</style>
</head>
<body>

<div class="form-container">
    <h2>修改商品價格</h2>

    <%-- 💡 顯示來自 Controller catch 區塊的錯誤訊息 --%>
    <c:if test="${not empty errorMsg}">
        <div class="error-block">
            ${errorMsg}
        </div>
    </c:if>

    <%-- 💡 表單發送到您的 product controller --%>
    <form action="${pageContext.request.contextPath}/product/controller" method="post">
        
        <%-- 💡 隱藏欄位：帶上 action=update 與 product_id，讓 Controller 知道要改哪一筆 --%>
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="product_id" value="${productVO.product_id}">
        
        
         <!-- 💡 補上這兩行隱藏欄位，確保退回頁面時，唯讀資料不會變不見 -->
        <input type="hidden" name="product_name" value="${productVO.product_name}">
        <input type="hidden" name="unit_pricing_measure" value="${productVO.unit_pricing_measure}">

        <div class="form-group">
            <label>商品編號</label>
            <div class="info-text">${productVO.product_id}</div>
        </div>

        <div class="form-group">
            <label>商品名稱 (不可修改)</label>
            <input type="text" value="${productVO.product_name}" readonly>
        </div>

        <%-- 💡 欄位 1：允許修改的零售價（前端加上 min="0" 同步防呆） --%>
        <div class="form-group">
            <label>零售價格 <span style="color:red;">*</span></label>
            <input type="number" name="retail_price" value="${productVO.retail_price}" min="0" required>
        </div>

        <%-- 💡 欄位 2：允許修改的團購價（前端加上 min="0" 同步防呆） --%>
        <div class="form-group">
            <label>團購價格 <span style="color:red;">*</span></label>
            <input type="number" name="group_price" value="${productVO.group_price}" min="0" required>
        </div>

        <div class="form-group">
            <label>計價單位</label>
            <input type="text" value="${productVO.unit_pricing_measure}" readonly>
        </div>

        <button type="submit" class="btn-submit">確認修改</button>
        <a href="${pageContext.request.contextPath}/product/controller?action=getAll" style="margin-left: 10px; color: #666;">取消返回</a>
    </form>
</div>

</body>
</html>
