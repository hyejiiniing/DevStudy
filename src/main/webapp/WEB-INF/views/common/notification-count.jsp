<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${unreadNotificationCount gt 0}">
    <strong aria-label="읽지 않은 알림 ${unreadNotificationCount}개">(${unreadNotificationCount})</strong>
</c:if>
