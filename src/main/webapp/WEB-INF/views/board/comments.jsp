<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<section id="comments" class="card board-comments">
    <h2>댓글 <small>${comments.size()}</small></h2>
    <c:if test="${not empty commentError}">
        <p class="message" role="alert"><c:out value="${commentError}"/></p>
    </c:if>

    <c:if test="${empty comments}"><p class="comment-empty">아직 댓글이 없어요.</p></c:if>
    <c:forEach var="comment" items="${comments}">
        <article id="comment-${comment.commentIdx}" class="board-comment">
            <div class="comment-meta">
                <strong><c:out value="${empty comment.nickname ? '알 수 없는 회원' : comment.nickname}"/></strong>
                <time datetime="${comment.createdAt}">${comment.createdAt.toLocalDate()}</time>
                <c:if test="${not empty comment.updatedAt}"><small>수정됨</small></c:if>
            </div>
            <p class="comment-content"><c:out value="${comment.content}"/></p>
            <c:if test="${not empty sessionScope.loginMemberIdx and sessionScope.loginMemberIdx eq comment.memberIdx}">
                <div class="comment-actions">
                    <details>
                        <summary>수정</summary>
                        <form method="post" action="<c:url value='/board/comment/update'/>">
                            <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                            <input type="hidden" name="commentIdx" value="${comment.commentIdx}">
                            <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                            <label for="edit-comment-${comment.commentIdx}">댓글 수정</label>
                            <textarea id="edit-comment-${comment.commentIdx}" name="content" maxlength="1000" required><c:out value="${comment.content}"/></textarea>
                            <button class="button" type="submit">저장</button>
                        </form>
                    </details>
                    <form method="post" action="<c:url value='/board/comment/delete'/>"
                          onsubmit="return confirm('댓글을 삭제할까요?');">
                        <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                        <input type="hidden" name="commentIdx" value="${comment.commentIdx}">
                        <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                        <button class="button" type="submit">삭제</button>
                    </form>
                </div>
            </c:if>
        </article>
    </c:forEach>

    <c:choose>
        <c:when test="${not empty sessionScope.loginMemberIdx}">
            <form class="comment-create" method="post" action="<c:url value='/board/comment/create'/>">
                <input type="hidden" name="boardIdx" value="${board.boardIdx}">
                <input type="hidden" name="actionToken" value="${sessionScope.boardActionToken}">
                <label for="new-comment">댓글 작성</label>
                <textarea id="new-comment" name="content" maxlength="1000"
                          placeholder="댓글을 입력해주세요." required></textarea>
                <div class="comment-submit">
                    <button class="button button-dark" type="submit">댓글 등록</button>
                </div>
            </form>
        </c:when>
        <c:otherwise>
            <p><a href="<c:url value='/member/signin'/>">로그인</a>하면 댓글을 작성할 수 있어요.</p>
        </c:otherwise>
    </c:choose>
</section>
