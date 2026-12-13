<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>알림 | DevStudy</title>
    <link rel="stylesheet" href="<c:url value='/resources/css/header.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/mypage.css'/>">
    <style>
        .notification-page { display: block; max-width: 760px; }
        .notification-toolbar { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
        .notification-toolbar h1, .notification-toolbar form { margin: 0; }
        .notification-page ul { list-style: none; margin: 0; padding: 0; }
        .notification-page li + li { margin-top: 8px; }
        .notification-page .notification-item {
            width: 100%; height: auto; display: grid; gap: 6px;
            padding: 14px; text-align: left; color: #171717; background: #fafafa;
            border: 1px solid #e5e5e5; overflow-wrap: anywhere;
        }
        .notification-page .notification-item:hover { background: #eee; }
        .notification-page .notification-item.unread { border-left: 4px solid #171717; }
        .notification-item small, .notification-item span { font-weight: 400; color: #595959; }
    </style>
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<main class="mypage notification-page">
    <div class="notification-toolbar">
        <h1>알림</h1>
        <c:if test="${hasUnreadNotifications}">
            <form method="post" action="<c:url value='/notifications/read-all'/>">
                <input type="hidden" name="token" value="${sessionScope.notificationToken}">
                <input type="hidden" name="page" value="${page}">
                <button type="submit">모두 읽음</button>
            </form>
        </c:if>
    </div>
    <c:if test="${not empty readAllMessage}">
        <p role="status"><c:out value="${readAllMessage}"/></p>
    </c:if>
    <section aria-label="스터디 알림">
        <c:if test="${empty notifications}"><p>아직 받은 알림이 없어요.</p></c:if>
        <ul>
            <c:forEach var="notification" items="${notifications}">
                <li>
                    <form method="post" action="<c:url value='/notifications/open'/>">
                        <input type="hidden" name="notificationIdx" value="${notification.notificationIdx}">
                        <input type="hidden" name="token" value="${sessionScope.notificationToken}">
                        <button type="submit" class="notification-item ${notification.unread ? 'unread' : ''}">
                            <strong><c:out value="${notification.message}"/></strong>
                            <span><c:out value="${notification.title}"/></span>
                            <small>${notification.createdAt.toLocalDate()}<c:if test="${notification.unread}"> · 읽지 않음</c:if></small>
                        </button>
                    </form>
                </li>
            </c:forEach>
        </ul>
        <c:if test="${pages gt 1}">
            <nav class="post-pages" aria-label="알림 페이지">
                <c:if test="${page gt 1}"><a href="?page=${page - 1}">이전</a></c:if>
                <span aria-current="page">${page} / ${pages}</span>
                <c:if test="${page lt pages}"><a href="?page=${page + 1}">다음</a></c:if>
            </nav>
        </c:if>
    </section>
</main>
</body>
</html>
