<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Pagos - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="payment" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">Pagos</h1>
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
            <h2>Historial de Pagos</h2>
          </div>

          <c:choose>
            <c:when test="${empty payments}">
              <div class="text-center card border border-info px-0 py-5">
                No hay pagos registrados.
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
                      <th>Orden</th>
                      <th>Hito</th>
                      <th>Monto</th>
                      <th>%</th>
                      <th>Método</th>
                      <th>Estado</th>
                      <th>Referencia</th>
                      <th class="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="payment" items="${payments}">
                      <tr>
                        <td>${payment.id}</td>
                        <td class="fw-bold">${payment.order.id}</td>
                        <td>${payment.milestone}</td>
                        <td>$${payment.amount}</td>
                        <td>${payment.percentage}%</td>
                        <td>${payment.paymentMethod}</td>
                        <td>
                          <c:choose>
                            <c:when test="${payment.status.name() == 'PAID'}">
                              <span class="badge text-bg-success">Pagado</span>
                            </c:when>
                            <c:when
                              test="${payment.status.name() == 'PENDING'}"
                            >
                              <span class="badge text-bg-warning"
                                >Pendiente</span
                              >
                            </c:when>
                            <c:when
                              test="${payment.status.name() == 'REFUNDED'}"
                            >
                              <span class="badge text-bg-info"
                                >Reembolsado</span
                              >
                            </c:when>
                            <c:otherwise>
                              <span class="badge text-bg-danger"
                                >${payment.status}</span
                              >
                            </c:otherwise>
                          </c:choose>
                        </td>
                        <td><small>${payment.transactionReference}</small></td>
                        <td class="text-end text-nowrap">
                          <a
                            href="${pageContext.request.contextPath}/payment?action=detail&id=${payment.id}"
                            class="btn btn-sm btn-info text-white"
                            title="Ver"
                            ><i class="bi bi-eye"></i
                          ></a>
                          <c:if
                            test="${sessionScope.role == 'ADMIN' && payment.status.name() == 'PENDING'}"
                          >
                            <a
                              href="#"
                              class="btn btn-sm btn-success"
                              onclick="event.preventDefault(); showConfirmModal('¿Validar pago?', function() { window.location.href='${pageContext.request.contextPath}/payment?action=validate&id=${payment.id}&status=paid'; })"
                              title="Validar"
                              ><i class="bi bi-check-lg"></i
                            ></a>
                            <a
                              href="#"
                              class="btn btn-sm btn-danger"
                              onclick="event.preventDefault(); showConfirmModal('¿Rechazar pago?', function() { window.location.href='${pageContext.request.contextPath}/payment?action=validate&id=${payment.id}&status=failed'; })"
                              title="Rechazar"
                              ><i class="bi bi-x-lg"></i
                            ></a>
                          </c:if>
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
    <jsp:include page="/WEB-INF/components/confirmModal.jsp" />
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
