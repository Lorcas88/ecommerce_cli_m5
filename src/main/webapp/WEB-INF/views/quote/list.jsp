<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param
        name="title"
        value="Gestión de Cotizaciones - LorcasDev Store"
      />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="quote" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">Gestión de Cotizaciones</h1>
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
            <h2>Lista de Cotizaciones</h2>
          </div>

          <c:if test="${sessionScope.role == 'COMERCIAL'}">
            <div class="me-auto mb-4">
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="false" />
                <jsp:param
                  name="href"
                  value="${pageContext.request.contextPath}/quote?action=new"
                />
                <jsp:param name="variant" value="primary" />
                <jsp:param name="text" value="+ Nueva Cotización" />
              </jsp:include>
            </div>
          </c:if>

          <c:choose>
            <c:when test="${empty quotes}">
              <div class="text-center card border border-info px-0 py-5">
                No hay cotizaciones registradas.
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
                      <th>Estado</th>
                      <th>Horas</th>
                      <th>Subtotal</th>
                      <th>Descuento</th>
                      <th>Total</th>
                      <th>Creada</th>
                      <th class="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="quote" items="${quotes}">
                      <tr>
                        <td>${quote.id}</td>
                        <td class="fw-bold">
                          ${quote.customer != null ? (quote.customer.companyName
                          != null ? quote.customer.companyName : 'Cliente #' +=
                          quote.customer.id) : quote.guestName}
                        </td>
                        <td>
                          <c:choose>
                            <c:when test="${quote.status.name() == 'DRAFT'}">
                              <span class="badge text-bg-secondary"
                                >Borrador</span
                              >
                            </c:when>
                            <c:when test="${quote.status.name() == 'SENT'}">
                              <span class="badge text-bg-info">Enviada</span>
                            </c:when>
                            <c:when test="${quote.status.name() == 'APPROVED'}">
                              <span class="badge text-bg-success"
                                >Aprobada</span
                              >
                            </c:when>
                            <c:when test="${quote.status.name() == 'REJECTED'}">
                              <span class="badge text-bg-danger"
                                >Rechazada</span
                              >
                            </c:when>
                            <c:when test="${quote.status.name() == 'EXPIRED'}">
                              <span class="badge text-bg-warning"
                                >Expirada</span
                              >
                            </c:when>
                            <c:otherwise>
                              <span class="badge text-bg-secondary"
                                >${quote.status}</span
                              >
                            </c:otherwise>
                          </c:choose>
                        </td>
                        <td>${quote.estimatedHours}h</td>
                        <td>$${quote.subtotal}</td>
                        <td>$${quote.discountAmount}</td>
                        <td>$${quote.total}</td>
                        <td>${quote.createdAt}</td>
                        <td class="text-end text-nowrap">
                          <a
                            href="${pageContext.request.contextPath}/quote?action=detail&id=${quote.id}"
                            class="btn btn-sm btn-info text-white"
                            title="Ver"
                            ><i class="bi bi-eye"></i
                          ></a>

                          <c:if
                            test="${quote.status.name() == 'DRAFT' && sessionScope.role == 'COMERCIAL'}"
                          >
                            <a
                              href="${pageContext.request.contextPath}/quote?action=edit&id=${quote.id}"
                              class="btn btn-sm btn-warning"
                              title="Editar"
                              ><i class="bi bi-pencil"></i
                            ></a>
                            <a
                              href="#"
                              class="btn btn-sm btn-success"
                              title="Enviar"
                              onclick="event.preventDefault(); showConfirmModal('¿Enviar cotización para revisión?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=send&id=${quote.id}'; })"
                              ><i class="bi bi-send"></i
                            ></a>
                          </c:if>

                          <c:if
                            test="${quote.status.name() == 'SENT' && sessionScope.role == 'ADMIN'}"
                          >
                            <a
                              href="#"
                              class="btn btn-sm btn-success"
                              title="Aprobar"
                              onclick="event.preventDefault(); showConfirmModal('¿Aprobar cotización? Se creará una orden automáticamente?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=approve&id=${quote.id}'; })"
                              ><i class="bi bi-check-lg"></i
                            ></a>
                            <a
                              href="#"
                              class="btn btn-sm btn-danger"
                              title="Rechazar"
                              onclick="event.preventDefault(); showConfirmModal('¿Rechazar cotización?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=reject&id=${quote.id}'; })"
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
