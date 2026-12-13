<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${board.title}"/> | DevStudy</title>
    <link rel="stylesheet"
      href="${pageContext.request.contextPath}/resources/css/header.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/board.css?v=6">

</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main>
    <p class="eyebrow">
        DEVSTUDY / <c:out value="${boardName}"/>
    </p>

    <c:if test="${not empty successMessage}">
        <div class="message" role="status">
            <c:out value="${successMessage}"/>
        </div>
    </c:if>

    <article class="card">
        <h1><c:out value="${board.title}"/></h1>

        <div class="meta">
            <c:if test="${board.boardType eq 4}">
                <span>참여 확정 ${board.approvedStudyCount}<c:if test="${not empty board.studyCapacity}"> / ${board.studyCapacity}</c:if>명</span>
            </c:if>
            <c:if test="${board.boardType eq 4}">
                <span class="recruitment-status ${board.studyClosed ? 'is-closed' : ''}">
                    ${board.studyClosed ? '모집 마감' : '모집 중'}
                </span>
            </c:if>
            <span>글 번호 <c:out value="${board.boardIdx}"/></span>
            <c:if test="${not empty board.category}">
                <span><c:out value="${board.category}"/></span>
            </c:if>
        </div>

        <div class="content"><c:out value="${board.content}"/></div>
        
        <c:if test="${not empty fileList}">
		    <section class="attachments">
		        <h2>첨부파일</h2>
		
		        <ul class="attachment-list">
		            <c:forEach var="file" items="${fileList}">
		                <c:url var="downloadUrl" value="/board/download">
		                    <c:param name="boardIdx" value="${board.boardIdx}"/>
		                    <c:param name="fileIdx" value="${file.fileIdx}"/>
		                </c:url>
		
		                <li>
		                    <a class="attachment-link"
		                       href="<c:out value='${downloadUrl}'/>">
		                        <span class="attachment-name">
		                            <c:out value="${file.originalName}"/>
		                        </span>
		                        <span class="attachment-action">다운로드 ↓</span>
		                    </a>
		                </li>
		            </c:forEach>
		        </ul>
		    </section>
		</c:if>
    </article>

    <div class="actions">
        <a class="button"
           href="${pageContext.request.contextPath}/board/list?boardType=${board.boardType}">
            ← 목록
        </a>

        <c:choose>
            <c:when test="${not empty sessionScope.loginMemberIdx}">
                <form id="bookmark" method="post" action="<c:url value='/board/bookmark'/>">
                    <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                    <input type="hidden" name="saved" value="${not bookmarked}">
                    <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                    <button type="submit" class="button ${bookmarked ? 'button-dark' : ''}">
                        ${bookmarked ? '저장 취소' : '게시글 저장'}
                    </button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="button" href="<c:url value='/member/signin'/>">로그인하고 저장</a>
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty sessionScope.loginMemberIdx
                     and sessionScope.loginMemberIdx == board.memberIdx
                     and (board.boardType != 6 or sessionScope.loginRole == 'ADMIN')}">
            <div class="owner-actions">
                <a class="button"
                   href="${pageContext.request.contextPath}/board/update?boardIdx=${board.boardIdx}">
                    수정
                </a>

                <form action="${pageContext.request.contextPath}/board/delete"
                      method="post"
                      onsubmit="return confirm('게시글을 삭제할까요? 삭제 후에는 복구할 수 없습니다.');">

                    <input type="hidden" name="boardIdx"
                           value="${board.boardIdx}">
                    <input type="hidden" name="actionToken"
                           value="${sessionScope.boardActionToken}">

                    <button class="button button-dark" type="submit">
                        삭제
                    </button>
                </form>
            </div>
        </c:if>
    </div>
    <c:if test="${board.boardType eq 4 and
                  (empty sessionScope.loginMemberIdx or sessionScope.loginMemberIdx ne board.memberIdx)}">
        <section id="study-application" class="card study-application">
            <h2>스터디 참여</h2>
            <c:if test="${not empty studyApplicationMessage}">
                <p role="status"><c:out value="${studyApplicationMessage}"/></p>
            </c:if>
            <c:if test="${not empty studyApplicationError}">
                <p role="alert"><c:out value="${studyApplicationError}"/></p>
            </c:if>
            <c:choose>
                <c:when test="${studyApplicationStatus eq 'PENDING'}"><p>승인 대기 중</p></c:when>
                <c:when test="${studyApplicationStatus eq 'APPROVED'}"><p>참여 승인</p></c:when>
                <c:when test="${studyApplicationStatus eq 'REJECTED'}"><p>참여 거절</p></c:when>
                <c:when test="${board.studyClosed}"><p>참여 신청이 마감됐어요.</p></c:when>
                <c:when test="${empty sessionScope.loginMemberIdx}">
                    <a class="button" href="<c:url value='/member/signin'/>">로그인하고 신청</a>
                </c:when>
                <c:otherwise>
                    <form method="post" action="<c:url value='/board/study/apply'/>">
                        <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                        <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                        <button class="button button-dark" type="submit">참여 신청</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
    </c:if>

    <c:if test="${board.boardType eq 4 and not empty sessionScope.loginMemberIdx
                  and sessionScope.loginMemberIdx eq board.memberIdx}">
        <section id="study-applicants" class="card study-application">
            <div class="study-management-header">
                <h2>참여 신청 관리</h2>
                <form method="post" action="<c:url value='/board/study/recruitment'/>">
                    <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                    <input type="hidden" name="closed" value="${not board.studyClosed}">
                    <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                    <button class="button" type="submit" ${board.studyFull ? 'disabled' : ''}>${board.studyClosed ? '모집 다시 열기' : '모집 마감'}</button>
                </form>
            </div>
            <c:if test="${not empty studyApplicationMessage}">
                <p class="message" role="status"><c:out value="${studyApplicationMessage}"/></p>
            </c:if>
            <c:if test="${not empty studyApplicationError}">
                <p class="message" role="alert"><c:out value="${studyApplicationError}"/></p>
            </c:if>
            <c:if test="${empty studyApplicants}"><p>아직 참여 신청이 없어요.</p></c:if>
            <c:if test="${board.studyFull}">
                <p>모집 정원이 찼어요. 글 수정 화면에서 정원을 늘릴 수 있어요.</p>
            </c:if>
            <ul class="study-applicants">
                <c:forEach var="applicant" items="${studyApplicants}">
                    <li>
                        <div class="study-applicant-info">
                            <strong><c:out value="${applicant.nickname}"/></strong>
                            <span>${applicant.createdAt.toLocalDate()} · ${applicant.statusLabel}</span>
                        </div>
                        <c:if test="${applicant.pending}">
                            <form class="study-decision" method="post" action="<c:url value='/board/study/decision'/>">
                                <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                                <input type="hidden" name="applicantIdx" value="${applicant.memberIdx}">
                                <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                                <button class="button" type="submit" name="approve" value="false">거절</button>
                                <button class="button button-dark" type="submit" name="approve" value="true" ${board.studyFull ? 'disabled' : ''}>승인</button>
                            </form>
                        </c:if>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </c:if>

    <c:if test="${confirmedStudyNicknames ne null}">
        <section class="card study-application" aria-labelledby="confirmed-study-title">
            <h2 id="confirmed-study-title">참여 확정 명단 <small>${confirmedStudyNicknames.size()}명</small></h2>
            <c:if test="${empty confirmedStudyNicknames}">
                <p>아직 참여가 확정된 회원이 없어요.</p>
            </c:if>
            <c:if test="${not empty confirmedStudyNicknames}">
                <ul class="study-applicants">
                    <c:forEach var="nickname" items="${confirmedStudyNicknames}">
                        <li><c:out value="${nickname}"/></li>
                    </c:forEach>
                </ul>
            </c:if>
        </section>
    </c:if>

    <c:if test="${canViewStudyMeeting}">
        <jsp:include page="study-meeting.jsp"/>
    </c:if>
    <jsp:include page="comments.jsp"/>
</main>
</body>
</html>