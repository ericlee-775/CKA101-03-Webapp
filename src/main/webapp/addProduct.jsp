<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>新增商品 - 管理後台</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; line-height: 1.6; }
        .form-group { margin-bottom: 15px; }
        label { display: inline-block; width: 100px; font-weight: bold; }
        input[type="text"], input[type="number"], select, textarea { width: 300px; padding: 5px; }
        .btn-submit { background-color: #4CAF50; color: white; border: none; padding: 10px 20px; cursor: pointer; font-size: 16px; border-radius: 4px; }
        .btn-submit:hover { background-color: #45a049; }
        .nav-link { display: inline-block; margin-bottom: 20px; color: #1890ff; text-decoration: none; font-weight: bold; }
    </style>
</head>
<body>

    <a class="nav-link" href="<c:url value='/product/controller?action=getAll'/>">🔍 查看所有現存商品</a>

    <h2>➕ 新增商品表單</h2>
    
    <%-- 💡 後端串接的錯誤訊息含有 <br> 換行標籤，直接輸出即可分行顯示 --%>
    <p style="color:red; font-weight:bold; line-height: 1.8;">${errorMsg}</p>

    <form action="<c:url value='/product/controller'/>" method="POST" enctype="multipart/form-data">
        <input type="hidden" name="action" value="insert">
        
        <div class="form-group">
            <label>商品名稱:</label>
            <%-- 💡 移除 required，並加上 value 記錄使用者剛剛輸入的內容 --%>
            <input type="text" name="product_name" value="${param.product_name}">
        </div>
        
        <div class="form-group">
            <label>零售價格:</label>
            <input type="number" name="retail_price" value="${param.retail_price}">
        </div>
        
        <div class="form-group">
            <label>團購價格:</label>
            <input type="number" name="group_price" value="${param.group_price}">
        </div>
        
        <div class="form-group">
            <label>計量單位:</label>
            <input type="text" name="unit_pricing_measure" placeholder="例如: 斤、箱" value="${param.unit_pricing_measure}">
        </div>
        
        <div class="form-group">
            <label>是否團購:</label>
            <%-- 💡 判斷剛剛是否有勾選，有的話自動補上 checked --%>
            <input type="checkbox" name="is_group_buy" value="true" ${param.is_group_buy == 'true' ? 'checked' : ''}>
        </div>
        
        <div class="form-group">
            <label>商品圖片:</label>
            <%-- ⚠️ 注意：HTML 規定檔案型態 (type="file") 無法回顯原本選的檔案，使用者必須重新選擇 --%>
            <input type="file" name="product_image" accept="image/*">
        </div>
        
        <div class="form-group">
            <label>商品描述:</label><br>
            <%-- 💡 Textarea 的回顯資料要包在標籤標籤中間 --%>
            <textarea name="description" rows="4" cols="40">${param.description}</textarea>
        </div>
        
        <input type="submit" value="送出新增" class="btn-submit">
    </form>

</body>
</html>
