<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<section id="study-meeting" class="card study-application">
    <h2>다음 스터디 일정</h2>
    <c:if test="${not empty meetingMessage}">
        <p role="status"><c:out value="${meetingMessage}"/></p>
    </c:if>
    <c:if test="${not empty meetingError}">
        <p role="alert"><c:out value="${meetingError}"/></p>
    </c:if>
    <c:choose>
        <c:when test="${not empty studyMeeting}">
            <dl>
                <dt>일시 (한국 시간)</dt>
                <dd><c:out value="${studyMeeting.meetingAt().toLocalDate()}"/> <c:out value="${studyMeeting.meetingAt().toLocalTime()}"/></dd>
                <c:if test="${not empty studyMeeting.location()}">
                    <dt>장소</dt><dd><c:out value="${studyMeeting.location()}"/></dd>
                </c:if>
                <c:if test="${not empty studyMeeting.meetingUrl()}">
                    <dt>온라인 모임</dt>
                    <dd><a href="<c:out value='${studyMeeting.meetingUrl()}'/>" rel="noreferrer">모임 링크 열기 ↗</a></dd>
                </c:if>
                <c:if test="${not empty studyMeeting.preparation()}">
                    <dt>준비물</dt><dd><c:out value="${studyMeeting.preparation()}"/></dd>
                </c:if>
            </dl>
        </c:when>
        <c:otherwise><p>아직 등록된 모임 일정이 없어요.</p></c:otherwise>
    </c:choose>
    <c:if test="${sessionScope.loginMemberIdx eq board.memberIdx}">
        <details ${empty studyMeeting or not empty meetingError ? 'open' : ''}>
            <summary>${empty studyMeeting ? '일정 등록' : '일정 수정'}</summary>
            <form method="post" action="<c:url value='/board/study/meeting'/>">
                <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                <label for="meetingAt">모임 일시 (한국 시간)</label>
                <input id="meetingAt" name="meetingAt" type="datetime-local" required
                       value="<c:if test='${not empty studyMeeting}'><c:out value='${studyMeeting.meetingAt()}'/></c:if>">
                <p>장소 또는 온라인 링크를 입력해주세요.</p>
                <label for="meeting-location">장소</label>
                <input id="meeting-location" name="location" maxlength="200"
                       value="<c:if test='${not empty studyMeeting}'><c:out value='${studyMeeting.location()}'/></c:if>">
                <label for="meeting-url">온라인 링크</label>
                <input id="meeting-url" name="meetingUrl" type="url" maxlength="1000"
                       value="<c:if test='${not empty studyMeeting}'><c:out value='${studyMeeting.meetingUrl()}'/></c:if>">
                <label for="meeting-preparation">준비물</label>
                <textarea id="meeting-preparation" name="preparation" maxlength="1000"><c:if test="${not empty studyMeeting}"><c:out value="${studyMeeting.preparation()}"/></c:if></textarea>
                <button class="button button-dark" type="submit">일정 저장</button>
            </form>
        </details>
    </c:if>
</section>
