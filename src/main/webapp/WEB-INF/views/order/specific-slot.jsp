<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param
        name="title"
        value="Asignar Slot Específico - LorcasDev Store"
      />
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
            <h1>Asignar Slot Específico</h1>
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
              <h5 class="text-info mb-3">Ítems con Horas Restantes</h5>
              <ul class="list-group list-group-flush bg-transparent">
                <c:forEach var="item" items="${orderItems}">
                  <c:set
                    var="remaining"
                    value="${item.estimatedHours - itemRemaining[item.id]}"
                  />
                  <c:if test="${itemRemaining[item.id] != null}">
                    <li class="list-group-item bg-transparent text-white">
                      <strong>${item.catalogItem.item.name}</strong>
                      (${item.catalogItem.catalog.name})
                      <br />
                      <small class="text-muted"
                        >Restante: ${itemRemaining[item.id]} hrs</small
                      >
                    </li>
                  </c:if>
                </c:forEach>
              </ul>
            </div>
          </div>

          <div class="col-md-8">
            <div class="card p-4">
              <h5 class="text-info mb-3">Seleccionar Fecha, Ítem y Horas</h5>

              <c:choose>
                <c:when test="${empty availableDates}">
                  <div class="alert alert-warning" role="alert">
                    No hay fechas disponibles con capacidad.
                  </div>
                </c:when>
                <c:otherwise>
                  <form
                    action="${pageContext.request.contextPath}/order"
                    method="post"
                  >
                    <input
                      type="hidden"
                      name="action"
                      value="processSpecificSlot"
                    />
                    <input type="hidden" name="id" value="${order.id}" />

                    <div class="mb-3">
                      <label for="slotDate" class="form-label">Fecha</label>
                      <select
                        name="slotDate"
                        id="slotDate"
                        class="form-select"
                        required
                      >
                        <option value="">Seleccionar fecha...</option>
                        <c:forEach var="entry" items="${availableDates}">
                          <option value="${entry.key}">
                            ${entry.key} (disponible: ${entry.value} hrs)
                          </option>
                        </c:forEach>
                      </select>
                    </div>

                    <div class="mb-3">
                      <label for="orderItemId" class="form-label">Ítem</label>
                      <select
                        name="orderItemId"
                        id="orderItemId"
                        class="form-select"
                        required
                      >
                        <option value="">Seleccionar ítem...</option>
                        <c:forEach var="item" items="${orderItems}">
                          <c:if test="${itemRemaining[item.id] != null}">
                            <option value="${item.id}">
                              ${item.catalogItem.item.name}
                              (${item.catalogItem.catalog.name}) - Restante:
                              ${itemRemaining[item.id]} hrs
                            </option>
                          </c:if>
                        </c:forEach>
                      </select>
                    </div>

                    <div class="mb-3">
                      <label for="hours" class="form-label"
                        >Horas a asignar</label
                      >
                      <input
                        type="number"
                        name="hours"
                        id="hours"
                        class="form-control"
                        min="0.5"
                        max="8"
                        step="0.5"
                        required
                      />
                      <div class="form-text">Máximo 8 horas por día.</div>
                    </div>

                    <button type="submit" class="btn btn-success btn-lg w-100">
                      <i class="bi bi-calendar-plus"></i> Asignar Slot
                    </button>
                  </form>
                </c:otherwise>
              </c:choose>
            </div>
          </div>
        </div>
      </section>
    </main>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
