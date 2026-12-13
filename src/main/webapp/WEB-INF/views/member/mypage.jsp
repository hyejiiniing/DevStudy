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
            <a href="#posts">작성한 게시글</a>
            <a href="#my-comments">작성한 댓글</a>
            <a href="#bookmarks">저장한 게시글</a>
            <a href="#my-studies">신청한 스터디</a>
            <a href="#my-recruitments">내가 모집한 스터디</a>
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
        <section id="posts">
            <h2>작성한 게시글 <small>${postCount}개</small></h2>
            <c:if test="${empty posts}">
                <p class="posts-empty">아직 작성한 게시글이 없어요.
                    <a href="<c:url value='/board/write?boardType=1'/>">첫 글 쓰기 →</a>
                </p>
            </c:if>
            <c:forEach var="post" items="${posts}">
                <a class="my-post" href="<c:url value='/board/detail?boardIdx=${post.boardIdx}'/>">
                    <span>${boardNames[post.boardType]}</span>
                    <strong><c:out value="${post.title}"/></strong>
                    <span>${post.createdAt.toLocalDate()} · 조회 ${post.viewCount}</span>
                </a>
            </c:forEach>
            <c:if test="${totalPages gt 1}">
                <nav class="post-pages" aria-label="작성한 게시글 페이지">
                    <c:if test="${startPage gt 1}">
                        <a href="?page=${startPage - 1}&amp;commentPage=${currentCommentPage}&amp;bookmarkPage=${currentBookmarkPage}#posts" aria-label="이전 5페이지">←</a>
                    </c:if>
                    <c:forEach var="n" begin="${startPage}" end="${endPage}">
                        <a href="?page=${n}&amp;commentPage=${currentCommentPage}&amp;bookmarkPage=${currentBookmarkPage}#posts" aria-current="${n eq currentPage ? 'page' : 'false'}">${n}</a>
                    </c:forEach>
                    <c:if test="${endPage lt totalPages}">
                        <a href="?page=${endPage + 1}&amp;commentPage=${currentCommentPage}&amp;bookmarkPage=${currentBookmarkPage}#posts" aria-label="다음 5페이지">→</a>
                    </c:if>
                </nav>
            </c:if>
        </section>
        <section id="my-comments">
            <h2>작성한 댓글 <small>${commentCount}개</small></h2>
            <c:if test="${empty myComments}">
                <p class="posts-empty">아직 작성한 댓글이 없어요.</p>
            </c:if>
            <c:forEach var="comment" items="${myComments}">
                <c:url var="commentPostUrl" value="/board/detail">
                    <c:param name="boardIdx" value="${comment.boardIdx}"/>
                </c:url>
                <a class="my-comment" href="<c:out value='${commentPostUrl}'/>#comment-${comment.commentIdx}">
                    <strong><c:out value="${comment.preview}"/></strong>
                    <span><c:out value="${comment.boardTitle}"/> · ${comment.createdAt.toLocalDate()}</span>
                </a>
            </c:forEach>
            <c:if test="${totalCommentPages gt 1}">
                <nav class="post-pages" aria-label="작성한 댓글 페이지">
                    <c:if test="${currentCommentPage gt 1}">
                        <a href="?page=${currentPage}&amp;commentPage=${currentCommentPage - 1}&amp;bookmarkPage=${currentBookmarkPage}#my-comments">이전</a>
                    </c:if>
                    <span aria-current="page">${currentCommentPage} / ${totalCommentPages}</span>
                    <c:if test="${currentCommentPage lt totalCommentPages}">
                        <a href="?page=${currentPage}&amp;commentPage=${currentCommentPage + 1}&amp;bookmarkPage=${currentBookmarkPage}#my-comments">다음</a>
                    </c:if>
                </nav>
            </c:if>
        </section>
        <section id="bookmarks">
            <h2>저장한 게시글 <small>${bookmarkCount}개</small></h2>
            <c:if test="${empty bookmarkedPosts}">
                <p class="posts-empty">저장한 게시글이 없어요.</p>
            </c:if>
            <c:forEach var="post" items="${bookmarkedPosts}">
                <c:url var="savedPostUrl" value="/board/detail">
                    <c:param name="boardIdx" value="${post.boardIdx}"/>
                </c:url>
                <a class="my-comment" href="<c:out value='${savedPostUrl}'/>">
                    <strong><c:out value="${post.title}"/></strong>
                </a>
            </c:forEach>
            <c:if test="${totalBookmarkPages gt 1}">
                <nav class="post-pages" aria-label="저장한 게시글 페이지">
                    <c:if test="${currentBookmarkPage gt 1}">
                        <a href="?page=${currentPage}&amp;commentPage=${currentCommentPage}&amp;bookmarkPage=${currentBookmarkPage - 1}#bookmarks">이전</a>
                    </c:if>
                    <span aria-current="page">${currentBookmarkPage} / ${totalBookmarkPages}</span>
                    <c:if test="${currentBookmarkPage lt totalBookmarkPages}">
                        <a href="?page=${currentPage}&amp;commentPage=${currentCommentPage}&amp;bookmarkPage=${currentBookmarkPage + 1}#bookmarks">다음</a>
                    </c:if>
                </nav>
            </c:if>
        </section>
        <section id="my-studies">
            <h2>신청한 스터디</h2>
            <c:if test="${not empty studyMessage}">
                <p class="study-feedback" role="status"><c:out value="${studyMessage}"/></p>
            </c:if>
            <c:if test="${not empty studyError}">
                <p class="study-feedback" role="alert"><c:out value="${studyError}"/></p>
            </c:if>
            <c:if test="${empty myStudyApplications}">
                <p class="posts-empty">아직 신청한 스터디가 없어요.</p>
            </c:if>
            <ul class="my-studies">
                <c:forEach var="application" items="${myStudyApplications}">
                    <c:url var="studyUrl" value="/board/detail">
                        <c:param name="boardIdx" value="${application.boardIdx}"/>
                    </c:url>
                    <li>
                        <div class="study-info">
                            <a href="<c:out value='${studyUrl}'/>#study-application">
                                <c:out value="${application.boardTitle}"/>
                            </a>
                            <span>${application.createdAt.toLocalDate()} · ${application.statusLabel}</span>
                        </div>
                        <c:if test="${application.pending}">
                            <form method="post" action="<c:url value='/member/mypage/study/cancel'/>">
                                <input type="hidden" name="boardIdx" value="${application.boardIdx}">
                                <input type="hidden" name="profileToken" value="${sessionScope.profileToken}">
                                <button type="submit">신청 취소</button>
                            </form>
                        </c:if>
                    </li>
                </c:forEach>
            </ul>
        </section>
        <section id="my-recruitments">
            <h2>내가 모집한 스터디</h2>
            <c:choose>
                <c:when test="${empty myStudyRecruitments}">
                    <p class="posts-empty">아직 올린 스터디 모집 글이 없어요.
                        <a href="<c:url value='/board/write?boardType=4'/>">모집 글 쓰기 →</a>
                    </p>
                </c:when>
                <c:otherwise>
                    <ul class="my-studies">
                        <c:forEach var="study" items="${myStudyRecruitments}">
                            <c:url var="recruitmentUrl" value="/board/detail">
                                <c:param name="boardIdx" value="${study.boardIdx}"/>
                            </c:url>
                            <li>
                                <div class="study-info">
                                    <a href="<c:out value='${recruitmentUrl}'/>"><c:out value="${study.title}"/></a>
                                    <span>${study.studyClosed ? '모집 마감' : '모집 중'} · 확정 ${study.approvedCount}<c:if test="${not empty study.studyCapacity}"> / ${study.studyCapacity}</c:if>명</span>
                                    <span class="${study.pendingCount gt 0 ? 'study-pending' : ''}">승인 대기 ${study.pendingCount}건</span>
                                </div>
                                <a class="study-manage-link" href="<c:out value='${recruitmentUrl}'/>#study-applicants">신청 관리 →</a>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</body>
</html>
