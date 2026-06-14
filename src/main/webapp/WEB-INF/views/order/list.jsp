<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Órdenes - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="order" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">Órdenes</h1>
        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="msgModal" />
          <jsp:param name="message" value="${param.msg}" />
          <jsp:param name="type" value="success" />
        </jsp:include>
        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="errorModal" />
          <jsp:param
            name="message"
            value="${param.error != null ? param.error : error}"
          />
          <jsp:param name="type" value="danger" />
        </jsp:include>

        <div class="card p-5">
          <div class="mx-auto">
            <h2>Lista de Órdenes</h2>
          </div>

          <c:choose>
            <c:when test="${empty orders}">
              <div class="text-center card border border-info px-0 py-5">
                No hay órdenes registradas.
              </div>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table
                  class="table table-dark table-striped table-hover align-middle text-start border-secondary"
                >
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Cliente</th>
                      <th>Cotización</th>
                      <th>Estado</th>
                      <th>Horas</th>
                      <th>Total</th>
                      <th>Creada</th>
                      <th class="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="order" items="${orders}">
                      <tr>
                        <td>${order.id}</td>
                        <td class="fw-bold">
                          ${order.customer.companyName != null ?
                          order.customer.companyName : 'Cliente #' +=
                          order.customer.id}
                        </td>
                        <td>${order.quote.id}</td>
                        <td>
                          <c:choose>
                            <c:when test="${order.status.name() == 'PENDING'}">
                              <span class="badge text-bg-warning"
                                >Pendiente</span
                              >
                            </c:when>
                            <c:when
                              test="${order.status.name() == 'CONFIRMED'}"
                            >
                              <span class="badge text-bg-info">Confirmada</span>
                            </c:when>
                            <c:when
                              test="${order.status.name() == 'IN_PROGRESS'}"
                            >
                              <span class="badge text-bg-primary"
                                >En progreso</span
                              >
                            </c:when>
                            <c:when
                              test="${order.status.name() == 'COMPLETED'}"
                            >
                              <span class="badge text-bg-success"
                                >Completada</span
                              >
                            </c:when>
                            <c:when
                              test="${order.status.name() == 'CANCELLED'}"
                            >
                              <span class="badge text-bg-danger"
                                >Cancelada</span
                              >
                            </c:when>
                            <c:otherwise>
                              <span class="badge text-bg-secondary"
                                >${order.status}</span
                              >
                            </c:otherwise>
                          </c:choose>
                        </td>
                        <td>${totalHoursMap[order.id]}h</td>
                        <td>$${order.total}</td>
                        <td>${order.createdAt}</td>
                        <td class="text-end text-nowrap">
                          <a
                            href="${pageContext.request.contextPath}/order?action=detail&id=${order.id}"
                            class="btn btn-sm btn-info text-white"
                            title="Ver"
                            ><i class="bi bi-eye"></i
                          ></a>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
    </main>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
