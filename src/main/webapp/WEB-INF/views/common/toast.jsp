<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 一次性提示消息：展示后立即从 Session 移除 --%>
<c:if test="${not empty sessionScope.flash}">
    <div class="toast" id="pageToast">${sessionScope.flash}</div>
    <c:remove var="flash" scope="session"/>
</c:if>
<script>
    (function () {
        var toast = document.getElementById('pageToast');
        if (!toast) {
            return;
        }
        setTimeout(function () { toast.classList.add('out'); }, 2600);
        setTimeout(function () {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 3300);
    })();
</script>
