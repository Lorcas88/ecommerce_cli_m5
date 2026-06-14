<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Detalle de Cotización - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="quote" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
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
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Detalle de Cotización</h1>
          </div>
          <div class="col-auto d-flex gap-2">
            <c:if
              test="${quote.status.name() == 'DRAFT' && sessionScope.role == 'COMERCIAL'}"
            >
              <a
                href="${pageContext.request.contextPath}/quote?action=edit&id=${quote.id}"
                class="btn btn-warning"
                >Editar</a
              >
              <a
                href="#"
                class="btn btn-success"
                onclick="event.preventDefault(); showConfirmModal('¿Enviar cotización para revisión?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=send&id=${quote.id}'; })"
                >Enviar</a
              >
            </c:if>
            <c:if
              test="${quote.status.name() == 'SENT' && sessionScope.role == 'ADMIN'}"
            >
              <a
                href="#"
                class="btn btn-success"
                onclick="event.preventDefault(); showConfirmModal('¿Aprobar cotización? Se creará una orden automáticamente?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=approve&id=${quote.id}'; })"
                >Aprobar</a
              >
              <a
                href="#"
                class="btn btn-danger"
                onclick="event.preventDefault(); showConfirmModal('¿Rechazar cotización?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=reject&id=${quote.id}'; })"
                >Rechazar</a
              >
            </c:if>
            <c:if
              test="${sessionScope.role == 'ADMIN' && quote.status.name() != 'APPROVED' && quote.status.name() != 'REJECTED'}"
            >
              <a
                href="${pageContext.request.contextPath}/quote?action=discount&id=${quote.id}"
                class="btn btn-info"
                >Descuento</a
              >
            </c:if>
            <a
              href="${pageContext.request.contextPath}/quote?action=list"
              class="btn btn-secondary"
              >Volver a la lista</a
            >
          </div>
        </div>

        <div class="card p-4 mx-auto" style="max-width: 800px;">
          <div class="card-body">
            <h2 class="mb-3 text-info">Cotización #${quote.id}</h2>

            <ul class="list-group list-group-flush mb-3 bg-transparent fs-5">
              <li class="list-group-item bg-transparent text-white">
                <strong>Cliente:</strong> ${quote.customer != null ?
                (quote.customer.companyName != null ? quote.customer.companyName
                : 'Cliente #' += quote.customer.id) : 'Invitado'}
              </li>
              <c:if test="${quote.customer == null}">
                <li class="list-group-item bg-transparent text-white">
                  <strong>Nombre Invitado:</strong> ${quote.guestName}
                </li>
              </c:if>
              <li class="list-group-item bg-transparent text-white">
                <strong>Estado:</strong>
                <c:choose>
                  <c:when test="${quote.status.name() == 'DRAFT'}">
                    <span class="badge text-bg-secondary">Borrador</span>
                  </c:when>
                  <c:when test="${quote.status.name() == 'SENT'}">
                    <span class="badge text-bg-info">Enviada</span>
                  </c:when>
                  <c:when test="${quote.status.name() == 'APPROVED'}">
                    <span class="badge text-bg-success">Aprobada</span>
                  </c:when>
                  <c:when test="${quote.status.name() == 'REJECTED'}">
                    <span class="badge text-bg-danger">Rechazada</span>
                  </c:when>
                  <c:when test="${quote.status.name() == 'EXPIRED'}">
                    <span class="badge text-bg-warning">Expirada</span>
                  </c:when>
                  <c:otherwise>
                    <span class="badge text-bg-secondary">${quote.status}</span>
                  </c:otherwise>
                </c:choose>
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Subtotal:</strong> $${quote.subtotal}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Descuento:</strong> $${quote.discountAmount}
                (${quote.discountType})
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Total:</strong> $${quote.total}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Horas Estimadas:</strong> ${quote.estimatedHours}h
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Creada:</strong> ${quote.createdAt}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Válido hasta:</strong> ${quote.validUntil}
              </li>
            </ul>

            <c:if test="${not empty quoteItems}">
              <h4 class="mt-4 mb-3">Ítems de la cotización</h4>
              <div class="table-responsive">
                <table
                  class="table table-dark table-striped table-hover align-middle text-start border-secondary"
                >
                  <thead>
                    <tr>
                      <th>Catálogo</th>
                      <th>Ítem</th>
                      <th>Cantidad</th>
                      <th>Precio Unitario</th>
                      <th>Horas Est.</th>
                      <th>Total</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="qi" items="${quoteItems}">
                      <tr>
                        <td>${qi.catalogItem.catalog.name}</td>
                        <td class="fw-bold">${qi.catalogItem.item.name}</td>
                        <td>${qi.quantity}</td>
                        <td>$${qi.unitPrice}</td>
                        <td>${qi.estimatedHours}h</td>
                        <td>$${qi.lineTotal}</td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:if>
          </div>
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
