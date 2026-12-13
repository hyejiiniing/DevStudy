<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>마이페이지 | DevStudy</title>
    <link rel="stylesheet" href="<c:url value='/resources/css/header.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/mypage.css'/>">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<main class="mypage">
    <aside>
        <p>MY ACCOUNT</p>
        <h1>마이페이지</h1>
        <nav aria-label="마이페이지 메뉴">
            <a href="#profile">내 프로필</a>
            <a href="#account">계정 정보</a>
        </nav>
    </aside>
    <div>
        <section id="profile">
            <h2>내 프로필</h2>
            <form method="post" action="<c:url value='/member/mypage/nickname'/>">
                <input type="hidden" name="profileToken" value="${sessionScope.profileToken}">
                <label for="nickname">닉네임</label>
                <div class="nickname-row">
                    <input id="nickname" name="nickname" required aria-describedby="nick-help"
                           value="<c:out value='${profile.nickname}'/>">
                    <button type="submit">변경 저장</button>
                </div>
                <p id="nick-help">커뮤니티에 표시할 이름을 2~30자로 입력해주세요.</p>
                <c:if test="${not empty errorMessage}">
                    <p role="alert"><c:out value="${errorMessage}"/></p>
                </c:if>
                <c:if test="${not empty successMessage}">
                    <p role="status"><c:out value="${successMessage}"/></p>
                </c:if>
            </form>
        </section>
        <section id="account">
            <h2>계정 정보</h2>
            <dl>
                <dt>가입 방식</dt><dd><c:out value="${provider}"/></dd>
                <dt>이메일</dt><dd><c:out value="${empty profile.email ? '미등록' : profile.email}"/></dd>
                <dt>가입일</dt><dd><c:out value="${joined}"/></dd>
            </dl>
        </section>
    </div>
</main>
</body>
</html>
