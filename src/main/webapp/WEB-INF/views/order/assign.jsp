<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Asignar Slots - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="order" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Asignar Slots Automáticamente</h1>
            <p class="text-muted">Orden #${order.id}</p>
          </div>
          <div class="col-auto">
            <a
              href="${pageContext.request.contextPath}/order?action=detail&id=${order.id}"
              class="btn btn-secondary"
              >Volver a la orden</a
            >
          </div>
        </div>

        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="errorModal" />
          <jsp:param name="message" value="${param.error}" />
          <jsp:param name="type" value="danger" />
        </jsp:include>

        <div class="row g-4">
          <div class="col-md-4">
            <div class="card p-4">
              <h5 class="text-info mb-3">Resumen</h5>
              <ul class="list-group list-group-flush bg-transparent">
                <li class="list-group-item bg-transparent text-white">
                  <strong>Horas por asignar:</strong> ${totalHoursNeeded} hrs
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Ítems:</strong> ${fn:length(orderItems)}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Entrega estimada:</strong> ${estimatedEndDate}
                </li>
              </ul>
            </div>
          </div>

          <div class="col-md-8">
            <div class="card p-4">
              <h5 class="text-info mb-3">Calendario de Asignación</h5>

              <c:choose>
                <c:when test="${empty preview}">
                  <div class="alert alert-warning" role="alert">
                    No hay fechas disponibles con capacidad suficiente.
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="table-responsive">
                    <table
                      class="table table-dark table-sm align-middle text-start border-secondary"
                    >
                      <thead>
                        <tr>
                          <th>Ítem</th>
                          <th>Horas Necesarias</th>
                          <th>Fecha Asignada</th>
                          <th>Horas Asignadas</th>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="ap" items="${preview}">
                          <tr>
                            <td>
                              ${ap.orderItem.catalogItem.item.name}
                              (${ap.orderItem.catalogItem.catalog.name})
                            </td>
                            <td>${ap.orderItem.estimatedHours} hrs</td>
                            <td class="fw-bold">${ap.slotDate}</td>
                            <td>
                              <span class="badge text-bg-success"
                                >${ap.assignedHours} hrs</span
                              >
                            </td>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>
          </div>
        </div>

        <c:if test="${not empty preview}">
          <div class="card p-4 mt-4">
            <div class="row align-items-center">
              <div class="col">
                <h5 class="text-info mb-1">Confirmar Asignación</h5>
                <p class="text-muted mb-0">
                  Se asignarán ${fn:length(preview)} registro(s) de horas a
                  ${fn:length(preview)} día(s).
                </p>
              </div>
              <div class="col-auto">
                <form
                  action="${pageContext.request.contextPath}/order"
                  method="post"
                  class="d-inline"
                  id="assignForm"
                >
                  <input type="hidden" name="action" value="confirmAssign" />
                  <input type="hidden" name="id" value="${order.id}" />
                  <input type="hidden" name="startDate" value="${startDate}" />
                  <button
                    type="submit"
                    class="btn btn-success btn-lg"
                    onclick="event.preventDefault(); showConfirmModal('¿Confirmar asignación de slots?', function() { document.getElementById('assignForm').submit(); })"
                  >
                    <i class="bi bi-check-circle"></i> Confirmar Asignación
                  </button>
                </form>
              </div>
            </div>
          </div>
        </c:if>
      </section>
    </main>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/confirmModal.jsp" />
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
