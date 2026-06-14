<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<div class="form-floating mx-4 mb-3">
  <input
    type="${param.type}"
    name="${param.name}"
    class="form-control"
    id="floating-${param.name}"
    placeholder="${param.placeholder}"
    <c:if test="${not empty param.value}">value="${param.value}"</c:if>
    <c:if test="${not empty param.maxlength}">maxlength="${param.maxlength}"</c:if>
    <c:if test="${not empty param.step}">step="${param.step}"</c:if>
    <c:if test="${not empty param.required}">required</c:if>
  />
  <label for="floating-${param.name}">${param.label}</label>
</div>
