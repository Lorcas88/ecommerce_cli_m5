<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Panel de Progreso - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="panel" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">
          <i class="bi bi-clipboard-data"></i> Panel de Progreso
        </h1>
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

        <c:choose>
          <c:when test="${empty inProgressOrders}">
            <div class="card p-5">
              <div class="text-center card border border-info px-0 py-5">
                No hay órdenes en progreso para mostrar.
              </div>
            </div>
          </c:when>
          <c:otherwise>
            <c:forEach var="order" items="${inProgressOrders}">
              <c:set
                var="totalHrs"
                value="${totalHoursByOrder[order.id] != null ? totalHoursByOrder[order.id] : 0}"
              />
              <c:set
                var="completedHrs"
                value="${completedHoursByOrder[order.id] != null ? completedHoursByOrder[order.id] : 0}"
              />
              <c:set
                var="progressPct"
                value="${completedPercentageByOrder[order.id] != null ? completedPercentageByOrder[order.id] : 0}"
              />
              <c:set
                var="canProgress"
                value="${canProgressByOrder[order.id]}"
              />
              <c:set
                var="p50Paid"
                value="${hasProgress50PaidByOrder[order.id]}"
              />
              <c:set
                var="p100Paid"
                value="${hasProgress100PaidByOrder[order.id]}"
              />
              <c:set var="cust" value="${customerCache[order.customer.id]}" />

              <div class="card p-4 mb-4">
                <div
                  class="d-flex justify-content-between align-items-start mb-3"
                >
                  <div class="text-start">
                    <h3 class="mb-0">Orden #${order.id}</h3>
                    <small class="text-muted">
                      ${cust != null ? cust.companyName : 'Cliente #' +=
                      order.customer.id} &mdash; $${order.total}
                    </small>
                  </div>
                  <div class="text-end">
                    <span class="badge text-bg-info fs-6">
                      ${completedHrs} / ${totalHrs} hrs
                    </span>
                    <span
                      class="badge text-bg-${progressPct >= 100 ? 'success' : 'primary'} fs-6 ms-1"
                    >
                      ${progressPct}%
                    </span>
                  </div>
                </div>

                <div class="mb-3">
                  <div class="d-flex justify-content-between mb-1">
                    <small>Progreso general</small>
                    <small>${progressPct}%</small>
                  </div>
                  <div class="progress" style="height: 12px">
                    <div
                      class="progress-bar ${progressPct >= 100 ? 'bg-success' : 'bg-info'}"
                      role="progressbar"
                      style="width: ${progressPct}%"
                      aria-valuenow="${progressPct}"
                      aria-valuemin="0"
                      aria-valuemax="100"
                    ></div>
                  </div>
                </div>

                <c:if test="${!canProgress && panelRole == 'ADMIN'}">
                  <div class="alert alert-warning py-2 mb-3">
                    <i class="bi bi-exclamation-triangle"></i>
                    <c:choose>
                      <c:when test="${progressPct > 95 && !p100Paid}">
                        Slots bloqueados al 95%. Pague el saldo final para
                        continuar.
                      </c:when>
                      <c:when test="${progressPct > 60 && !p50Paid}">
                        Slots bloqueados al 60%. Pague el avance del 50% para
                        continuar (ventana de pago: 45% - 60%).
                      </c:when>
                      <c:otherwise>
                        Slots bloqueados. Realice el pago correspondiente para
                        continuar.
                      </c:otherwise>
                    </c:choose>
                    <a
                      href="${pageContext.request.contextPath}/order?action=detail&id=${order.id}"
                      class="alert-link"
                      >Ir a la orden</a
                    >
                  </div>
                </c:if>

                <c:set var="orderSlots" value="${slotsByOrder[order.id]}" />
                <c:if test="${not empty orderSlots}">
                  <div class="table-responsive">
                    <table
                      class="table table-dark table-sm align-middle text-start border-secondary mb-0"
                    >
                      <thead>
                        <tr>
                          <th>Fecha</th>
                          <th>Cliente</th>
                          <th>Catálogo / Ítem</th>
                          <th>Horas Asignadas</th>
                          <th>Horas Completadas</th>
                          <th>Progreso</th>
                          <c:if test="${panelRole == 'ADMIN'}">
                            <th>Acciones</th>
                          </c:if>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="ois" items="${orderSlots}">
                          <c:set
                            var="slotPct"
                            value="${ois.assignedHours > 0 ? (ois.completedHours / ois.assignedHours * 100) : 0}"
                          />
                          <tr>
                            <td class="fw-bold">${ois.slotDate}</td>
                            <td>${cust != null ? cust.companyName : 'N/A'}</td>
                            <td>
                              ${ois.orderItem.catalogItem.catalog.name}
                              <br />
                              <small class="text-muted"
                                >${ois.orderItem.catalogItem.item.name}</small
                              >
                            </td>
                            <td>${ois.assignedHours} hrs</td>
                            <td>${ois.completedHours} hrs</td>
                            <td style="min-width: 120px">
                              <div class="progress" style="height: 8px">
                                <div
                                  class="progress-bar ${slotPct >= 100 ? 'bg-success' : 'bg-warning'}"
                                  role="progressbar"
                                  style="width: ${slotPct}%"
                                  aria-valuenow="${slotPct}"
                                  aria-valuemin="0"
                                  aria-valuemax="100"
                                ></div>
                              </div>
                              <small>${slotPct}%</small>
                            </td>
                            <c:if test="${panelRole == 'ADMIN'}">
                              <td>
                                <c:choose>
                                  <c:when test="${!canProgress}">
                                    <span
                                      class="text-muted"
                                      title="Pague para continuar"
                                    >
                                      <i class="bi bi-lock"></i>
                                    </span>
                                  </c:when>
                                  <c:otherwise>
                                    <form
                                      method="post"
                                      action="${pageContext.request.contextPath}/order"
                                      class="d-flex align-items-center gap-1"
                                    >
                                      <input
                                        type="hidden"
                                        name="action"
                                        value="updateProgress"
                                      />
                                      <input
                                        type="hidden"
                                        name="slotAssignmentId"
                                        value="${ois.id}"
                                      />
                                      <input
                                        type="number"
                                        name="completedHours"
                                        value="${ois.completedHours}"
                                        min="0"
                                        max="${ois.assignedHours}"
                                        step="any"
                                        class="form-control form-control-sm"
                                        style="width: 80px"
                                        required
                                      />
                                      <button
                                        type="submit"
                                        class="btn btn-sm btn-outline-success"
                                        title="Guardar"
                                      >
                                        <i class="bi bi-check-lg"></i>
                                      </button>
                                      <button
                                        type="button"
                                        class="btn btn-sm btn-outline-warning"
                                        title="Completar todas las horas"
                                        onclick="this.closest('form').querySelector('input[name=completedHours]').value='${ois.assignedHours}'; this.closest('form').submit();"
                                      >
                                        <i class="bi bi-lightning"></i>
                                      </button>
                                    </form>
                                  </c:otherwise>
                                </c:choose>
                              </td>
                            </c:if>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                </c:if>

                <div class="mt-3 text-end">
                  <a
                    href="${pageContext.request.contextPath}/order?action=detail&id=${order.id}"
                    class="btn btn-outline-info btn-sm"
                  >
                    <i class="bi bi-eye"></i> Ver detalle
                  </a>
                </div>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </section>
    </main>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/confirmModal.jsp" />
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
