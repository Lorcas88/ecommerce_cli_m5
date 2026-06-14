<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:choose>
  <c:when test="${param.isButton}">
    <button
      type="${param.type}"
      class="btn btn-${param.variant} py-3"
      style="width: 200px;"
    >
      ${param.text}
    </button>
  </c:when>
  <c:otherwise>
    <a
      href="${param.href}"
      class="btn btn-${param.variant} py-3"
      role="button"
      style="width: 200px;"
    >
      ${param.text}
    </a>
  </c:otherwise>
</c:choose>
