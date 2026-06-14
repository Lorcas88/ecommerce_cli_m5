<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<nav class="navbar navbar-expand-lg navbar-custom">
  <div class="container">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/"
      >LorcasDev</a
    >

    <button
      class="navbar-toggler"
      data-bs-toggle="collapse"
      data-bs-target="#menu"
    >
      <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="menu">
      <ul class="navbar-nav ms-auto align-items-center">
        <%-- Admin-only links --%>
        <c:if test="${sessionScope.role == 'ADMIN'}">
          <li class="nav-item">
            <a
              href="${pageContext.request.contextPath}/catalog"
              class="nav-link ${param.activePage == 'catalog' ? 'active' : ''}"
              >Catálogo</a
            >
          </li>
          <li class="nav-item">
            <a
              href="${pageContext.request.contextPath}/item"
              class="nav-link ${param.activePage == 'item' ? 'active' : ''}"
              >Ítems</a
            >
          </li>
        </c:if>

        <%-- Shared links --%>
        <li class="nav-item">
          <a
            href="${pageContext.request.contextPath}/customer"
            class="nav-link ${param.activePage == 'customer' ? 'active' : ''}"
            >Clientes</a
          >
        </li>
        <li class="nav-item">
          <a
            href="${pageContext.request.contextPath}/quote"
            class="nav-link ${param.activePage == 'quote' ? 'active' : ''}"
            >Cotizaciones</a
          >
        </li>
        <li class="nav-item">
          <a
            href="${pageContext.request.contextPath}/order"
            class="nav-link ${param.activePage == 'order' ? 'active' : ''}"
            >Órdenes</a
          >
        </li>
        <li class="nav-item">
          <a
            href="${pageContext.request.contextPath}/payment"
            class="nav-link ${param.activePage == 'payment' ? 'active' : ''}"
            >Pagos</a
          >
        </li>

        <%-- Admin-only: user management --%>
        <c:if test="${sessionScope.role == 'ADMIN'}">
          <li class="nav-item">
            <a
              href="${pageContext.request.contextPath}/user"
              class="nav-link ${param.activePage == 'user' ? 'active' : ''}"
              >Usuarios</a
            >
          </li>
          <li class="nav-item">
            <a
              href="${pageContext.request.contextPath}/order?action=panel"
              class="nav-link ${param.activePage == 'panel' ? 'active' : ''}"
              >Panel</a
            >
          </li>
        </c:if>

        <%-- Shopping cart (comercial only) --%>
        <c:if test="${sessionScope.role == 'COMERCIAL'}">
          <li class="nav-item">
            <a
              class="nav-link position-relative ${param.activePage == 'cart' ? 'active' : ''}"
              href="${pageContext.request.contextPath}/quote?action=items"
            >
              <i class="bi bi-cart4"></i>
              <c:if
                test="${not empty sessionScope.cart and sessionScope.cart.size() > 0}"
              >
                <span
                  class="position-absolute start-100 translate-middle badge rounded-pill bg-danger"
                >
                  ${sessionScope.cart.size()}
                  <span class="visually-hidden">productos en carrito</span>
                </span>
              </c:if>
            </a>
          </li>
        </c:if>

        <%-- User session --%>
        <c:choose>
          <c:when test="${not empty sessionScope.userId}">
            <li class="nav-item dropdown">
              <a
                class="nav-link dropdown-toggle"
                href="#"
                role="button"
                data-bs-toggle="dropdown"
                aria-expanded="false"
              >
                <i class="bi bi-person-circle"></i>
                ${sessionScope.fullName}
              </a>
              <ul class="dropdown-menu dropdown-menu-end">
                <li>
                  <span class="dropdown-item-text text-muted"
                    >Rol: ${sessionScope.role}</span
                  >
                </li>
                <li><hr class="dropdown-divider" /></li>
                <li>
                  <a
                    class="dropdown-item"
                    href="${pageContext.request.contextPath}/logout"
                    ><i class="bi bi-box-arrow-right"></i> Cerrar sesión</a
                  >
                </li>
              </ul>
            </li>
          </c:when>
          <c:otherwise>
            <li class="nav-item">
              <a
                href="${pageContext.request.contextPath}/login"
                class="nav-link ${param.activePage == 'login' ? 'active' : ''}"
                >Iniciar sesión</a
              >
            </li>
          </c:otherwise>
        </c:choose>
      </ul>
    </div>
  </div>
</nav>
