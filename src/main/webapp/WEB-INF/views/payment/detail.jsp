<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Detalle de Pago - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="payment" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Detalle de Pago</h1>
          </div>
          <div class="col-auto d-flex gap-2">
            <c:if
              test="${sessionScope.role == 'ADMIN' && payment.status.name() == 'PENDING'}"
            >
              <a
                href="#"
                class="btn btn-success"
                onclick="event.preventDefault(); showConfirmModal('¿Validar y confirmar este pago?', function() { window.location.href='${pageContext.request.contextPath}/payment?action=validate&id=${payment.id}&status=paid'; })"
              >
                <i class="bi bi-check-lg"></i> Validar Pago
              </a>
              <a
                href="#"
                class="btn btn-danger"
                onclick="event.preventDefault(); showConfirmModal('¿Rechazar este pago?', function() { window.location.href='${pageContext.request.contextPath}/payment?action=validate&id=${payment.id}&status=failed'; })"
              >
                <i class="bi bi-x-lg"></i> Rechazar
              </a>
            </c:if>
            <a
              href="${pageContext.request.contextPath}/payment?action=list"
              class="btn btn-secondary"
              >Volver a la lista</a
            >
          </div>
        </div>

        <div class="card p-4 mx-auto" style="max-width: 600px;">
          <div class="card-body text-center">
            <h2 class="mb-4 text-info">Pago #${payment.id}</h2>
            <ul
              class="list-group list-group-flush mb-3 bg-transparent fs-5 text-start"
            >
              <li class="list-group-item bg-transparent text-white">
                <strong>Orden:</strong>
                <a
                  href="${pageContext.request.contextPath}/order?action=detail&id=${order.id}"
                  >#${payment.order.id}</a
                >
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Hito:</strong> ${payment.milestone}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Monto:</strong> $${payment.amount}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Porcentaje:</strong> ${payment.percentage}%
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Método:</strong> ${payment.paymentMethod}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Estado:</strong>
                <c:choose>
                  <c:when test="${payment.status.name() == 'PAID'}">
                    <span class="badge text-bg-success">Pagado</span>
                  </c:when>
                  <c:when test="${payment.status.name() == 'PENDING'}">
                    <span class="badge text-bg-warning">Pendiente</span>
                  </c:when>
                  <c:when test="${payment.status.name() == 'REFUNDED'}">
                    <span class="badge text-bg-info">Reembolsado</span>
                  </c:when>
                  <c:otherwise>
                    <span class="badge text-bg-danger">${payment.status}</span>
                  </c:otherwise>
                </c:choose>
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Referencia:</strong> ${payment.transactionReference}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Fecha:</strong> ${payment.paymentDate}
              </li>
            </ul>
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
