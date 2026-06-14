<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Detalle de Orden - LorcasDev Store" />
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
            <h1>Detalle de Orden</h1>
          </div>
          <div class="col-auto d-flex gap-2">
            <c:if test="${sessionScope.role == 'ADMIN'}">
              <c:if
                test="${order.status.name() == 'PENDING' && hasInitialPaid}"
              >
                <a
                  href="#"
                  class="btn btn-success"
                  onclick="event.preventDefault(); showConfirmModal('¿Confirmar orden?', function() { window.location.href='${pageContext.request.contextPath}/order?action=confirm&id=${order.id}'; })"
                >
                  <i class="bi bi-check-lg"></i> Confirmar
                </a>
              </c:if>
              <c:if test="${order.status.name() == 'CONFIRMED'}">
                <a
                  href="#"
                  class="btn btn-primary"
                  onclick="event.preventDefault(); showConfirmModal('¿Asignar a slot de disponibilidad?', function() { window.location.href='${pageContext.request.contextPath}/order?action=assign&id=${order.id}'; })"
                >
                  <i class="bi bi-calendar-plus"></i> Asignar Slot
                </a>
              </c:if>
              <c:if test="${order.status.name() == 'IN_PROGRESS'}">
                <a
                  href="${pageContext.request.contextPath}/order?action=panel"
                  class="btn btn-outline-info"
                >
                  <i class="bi bi-clipboard-data"></i> Panel
                </a>
              </c:if>
              <c:if
                test="${order.status.name() != 'COMPLETED' && order.status.name() != 'CANCELLED'}"
              >
                <a
                  href="#"
                  class="btn btn-danger"
                  onclick="event.preventDefault(); showConfirmModal('¿Cancelar orden? Se procesará el reembolso de pagos realizados.', function() { window.location.href='${pageContext.request.contextPath}/order?action=cancel&id=${order.id}'; })"
                >
                  <i class="bi bi-x-circle"></i> Cancelar
                </a>
              </c:if>
            </c:if>
            <a
              href="${pageContext.request.contextPath}/order?action=list"
              class="btn btn-secondary"
              >Volver a la lista</a
            >
          </div>
        </div>

        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="msgModal" />
          <jsp:param name="message" value="${param.msg}" />
          <jsp:param name="type" value="success" />
        </jsp:include>
        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="errorModal" />
          <jsp:param name="message" value="${param.error}" />
          <jsp:param name="type" value="danger" />
        </jsp:include>

        <div class="row g-4">
          <div class="col-md-6">
            <div class="card p-4 h-100">
              <h4 class="mb-3 text-info">Orden #${order.id}</h4>
              <ul class="list-group list-group-flush bg-transparent fs-5">
                <li class="list-group-item bg-transparent text-white">
                  <strong>Cliente:</strong> ${order.customer.companyName != null
                  ? order.customer.companyName : 'Cliente #' +=
                  order.customer.id}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Cotización:</strong>
                  <a
                    href="${pageContext.request.contextPath}/quote?action=detail&id=${order.quote.id}"
                    >#${order.quote.id}</a
                  >
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Estado:</strong>
                  <c:choose>
                    <c:when test="${order.status.name() == 'PENDING'}">
                      <span class="badge text-bg-warning">Pendiente</span>
                    </c:when>
                    <c:when test="${order.status.name() == 'CONFIRMED'}">
                      <span class="badge text-bg-info">Confirmada</span>
                    </c:when>
                    <c:when test="${order.status.name() == 'IN_PROGRESS'}">
                      <span class="badge text-bg-primary">En progreso</span>
                    </c:when>
                    <c:when test="${order.status.name() == 'COMPLETED'}">
                      <span class="badge text-bg-success">Completada</span>
                    </c:when>
                    <c:when test="${order.status.name() == 'CANCELLED'}">
                      <span class="badge text-bg-danger">Cancelada</span>
                    </c:when>
                    <c:otherwise>
                      <span class="badge text-bg-secondary"
                        >${order.status}</span
                      >
                    </c:otherwise>
                  </c:choose>
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Subtotal:</strong> $${order.subtotal}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Descuento:</strong> $${order.discountAmount}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Total:</strong> $${order.total}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Horas Totales:</strong> ${totalHours}h
                </li>
                <c:if
                  test="${order.status.name() == 'IN_PROGRESS' or order.status.name() == 'COMPLETED'}"
                >
                  <li class="list-group-item bg-transparent text-white">
                    <strong>Horas Asignadas:</strong>
                    <span class="text-success">${assignedHours}h</span>
                  </li>
                  <li class="list-group-item bg-transparent text-white">
                    <strong>Horas Completadas:</strong>
                    <span class="text-info">${completedHours}h</span>
                    <span class="badge text-bg-info ms-2"
                      >${completedPercentage}%</span
                    >
                  </li>
                  <li class="list-group-item bg-transparent text-white">
                    <strong>Horas por Asignar:</strong>
                    <c:choose>
                      <c:when test="${remainingHours > 0}">
                        <span class="text-warning">${remainingHours}h</span>
                      </c:when>
                      <c:otherwise>
                        <span class="text-success">0h (completo)</span>
                      </c:otherwise>
                    </c:choose>
                  </li>
                </c:if>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Creada:</strong> ${order.createdAt}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Inicio:</strong> ${order.startDate != null ?
                  order.startDate : 'N/A'}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Entrega Estimada:</strong>
                  ${order.estimatedDeliveryDate != null ?
                  order.estimatedDeliveryDate : 'N/A'}
                </li>
              </ul>
            </div>
          </div>

          <div class="col-md-6">
            <div class="card p-4 h-100">
              <h4 class="mb-3 text-info">Pagos</h4>
              <c:choose>
                <c:when test="${empty payments}">
                  <div class="text-center text-muted py-3">
                    No hay pagos registrados
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="table-responsive">
                    <table
                      class="table table-dark table-sm align-middle text-start border-secondary"
                    >
                      <thead>
                        <tr>
                          <th>Hito</th>
                          <th>Monto</th>
                          <th>Estado</th>
                          <th>Ref</th>
                          <c:if test="${sessionScope.role == 'ADMIN'}">
                            <th>Acción</th>
                          </c:if>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="p" items="${payments}">
                          <tr>
                            <td>${p.milestone}</td>
                            <td>$${p.amount} (${p.percentage}%)</td>
                            <td>
                              <c:choose>
                                <c:when test="${p.status.name() == 'PAID'}">
                                  <span class="badge text-bg-success"
                                    >Pagado</span
                                  >
                                </c:when>
                                <c:when test="${p.status.name() == 'PENDING'}">
                                  <span class="badge text-bg-warning"
                                    >Pendiente</span
                                  >
                                </c:when>
                                <c:when test="${p.status.name() == 'REFUNDED'}">
                                  <span class="badge text-bg-info"
                                    >Reembolsado</span
                                  >
                                </c:when>
                                <c:otherwise>
                                  <span class="badge text-bg-danger"
                                    >${p.status}</span
                                  >
                                </c:otherwise>
                              </c:choose>
                            </td>
                            <td><small>${p.transactionReference}</small></td>
                            <c:if test="${sessionScope.role == 'ADMIN'}">
                              <td>
                                <c:if test="${p.status.name() == 'PENDING'}">
                                  <a
                                    href="#"
                                    class="btn btn-sm btn-success"
                                    onclick="event.preventDefault(); showConfirmModal('¿Validar pago?', function() { window.location.href='${pageContext.request.contextPath}/payment?action=validate&id=${p.id}&status=paid'; })"
                                    title="Validar"
                                    ><i class="bi bi-check-lg"></i
                                  ></a>
                                  <a
                                    href="#"
                                    class="btn btn-sm btn-danger"
                                    onclick="event.preventDefault(); showConfirmModal('¿Rechazar pago?', function() { window.location.href='${pageContext.request.contextPath}/payment?action=validate&id=${p.id}&status=failed'; })"
                                    title="Rechazar"
                                    ><i class="bi bi-x-lg"></i
                                  ></a>
                                </c:if>
                                <a
                                  href="${pageContext.request.contextPath}/payment?action=detail&id=${p.id}"
                                  class="btn btn-sm btn-info text-white"
                                  title="Ver"
                                  ><i class="bi bi-eye"></i
                                ></a>
                              </td>
                            </c:if>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                </c:otherwise>
              </c:choose>

              <c:if
                test="${sessionScope.role == 'COMERCIAL' && order.status.name() == 'PENDING' && !hasInitialPaid && !hasInitialExists}"
              >
                <hr class="border-secondary" />
                <h5 class="mb-3">Realizar pago inicial</h5>
                <a
                  href="${pageContext.request.contextPath}/payment?action=pay&orderId=${order.id}&milestone=initial"
                  class="btn btn-warning w-100"
                >
                  <i class="bi bi-credit-card"></i> Pagar inicial 30%
                  ($${order.total * 30 / 100})
                </a>
              </c:if>
              <c:if
                test="${hasInitialExists && !hasInitialPaid && !hasInitialFailed}"
              >
                <div class="text-info text-center py-2">
                  <small
                    ><i class="bi bi-hourglass-split"></i> Pago inicial
                    pendiente de validación por admin</small
                  >
                </div>
              </c:if>
              <c:if test="${hasInitialFailed}">
                <hr class="border-secondary" />
                <h5 class="mb-3">Realizar pago inicial</h5>
                <div class="text-warning text-center py-2 mb-2">
                  <small
                    ><i class="bi bi-exclamation-triangle"></i> Pago inicial
                    rechazado. Puede intentar nuevamente.</small
                  >
                </div>
                <a
                  href="${pageContext.request.contextPath}/payment?action=pay&orderId=${order.id}&milestone=initial"
                  class="btn btn-warning w-100"
                >
                  <i class="bi bi-credit-card"></i> Pagar inicial 30%
                  ($${order.total * 30 / 100})
                </a>
              </c:if>

              <c:if
                test="${sessionScope.role == 'COMERCIAL' && order.status.name() == 'IN_PROGRESS'}"
              >
                <hr class="border-secondary" />
                <h5 class="mb-3">Realizar pago</h5>
                <c:if
                  test="${completedPercentage >= 45 && !hasProgress50Paid && (!hasProgress50Exists || hasProgress50Failed)}"
                >
                  <a
                    href="${pageContext.request.contextPath}/payment?action=pay&orderId=${order.id}&milestone=progress_50"
                    class="btn btn-outline-warning w-100 mb-2"
                  >
                    <i class="bi bi-credit-card"></i> Pagar avance 50%
                    ($${order.total * 30 / 100})
                  </a>
                </c:if>
                <c:if
                  test="${completedPercentage >= 85 && !hasProgress100Paid && (!hasProgress100Exists || hasProgress100Failed)}"
                >
                  <a
                    href="${pageContext.request.contextPath}/payment?action=pay&orderId=${order.id}&milestone=progress_100"
                    class="btn btn-outline-success w-100"
                  >
                    <i class="bi bi-credit-card"></i> Pagar saldo final 100%
                    ($${order.total * 40 / 100})
                  </a>
                </c:if>
                <c:if
                  test="${completedPercentage < 45 && !hasProgress50Paid && !hasProgress50Exists}"
                >
                  <div class="text-muted text-center py-2">
                    <small
                      >El pago del 50% se desbloquea al completar el 45% de las
                      horas</small
                    >
                  </div>
                </c:if>
                <c:if
                  test="${hasProgress50Exists && !hasProgress50Paid && !hasProgress50Failed}"
                >
                  <div class="text-info text-center py-2">
                    <small
                      ><i class="bi bi-hourglass-split"></i> Pago del 50%
                      pendiente de validación por admin</small
                    >
                  </div>
                </c:if>
                <c:if test="${hasProgress50Failed}">
                  <div class="text-warning text-center py-2">
                    <small
                      ><i class="bi bi-exclamation-triangle"></i> Pago del 50%
                      rechazado. Puede intentar nuevamente.</small
                    >
                  </div>
                </c:if>
                <c:if
                  test="${completedPercentage >= 50 && completedPercentage < 85 && hasProgress50Paid && !hasProgress100Paid && !hasProgress100Exists}"
                >
                  <div class="text-muted text-center py-2">
                    <small
                      >El pago del 100% se desbloquea al completar el 85% de las
                      horas</small
                    >
                  </div>
                </c:if>
                <c:if
                  test="${hasProgress100Exists && !hasProgress100Paid && !hasProgress100Failed}"
                >
                  <div class="text-info text-center py-2">
                    <small
                      ><i class="bi bi-hourglass-split"></i> Pago del 100%
                      pendiente de validación por admin</small
                    >
                  </div>
                </c:if>
                <c:if test="${hasProgress100Failed}">
                  <div class="text-warning text-center py-2">
                    <small
                      ><i class="bi bi-exclamation-triangle"></i> Pago del 100%
                      rechazado. Puede intentar nuevamente.</small
                    >
                  </div>
                </c:if>
              </c:if>
            </div>
          </div>
        </div>

        <c:if test="${not empty slotAssignments}">
          <c:if
            test="${order.status.name() == 'IN_PROGRESS' or order.status.name() == 'COMPLETED'}"
          >
            <div class="card p-4 mt-4">
              <h4 class="mb-3 text-info">
                <i class="bi bi-calendar3"></i> Slots Asignados
              </h4>
              <div class="table-responsive">
                <table
                  class="table table-dark table-sm align-middle text-start border-secondary"
                >
                  <thead>
                    <tr>
                      <th>Fecha</th>
                      <th>Horas Asignadas</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="ois" items="${slotAssignments}">
                      <tr>
                        <td class="fw-bold">${ois.slotDate}</td>
                        <td>${ois.assignedHours} hrs</td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </div>
          </c:if>
        </c:if>

        <c:if
          test="${order.status.name() == 'CONFIRMED' or order.status.name() == 'IN_PROGRESS'}"
        >
          <c:if test="${sessionScope.role == 'ADMIN' and remainingHours > 0}">
            <div class="card p-4 mt-4">
              <h4 class="mb-3 text-info">
                <i class="bi bi-calendar-plus"></i> Asignar Horas
              </h4>
              <p class="text-muted">
                Quedan ${remainingHours} horas por asignar.
              </p>
              <div class="d-flex gap-2">
                <a
                  href="${pageContext.request.contextPath}/order?action=assign&id=${order.id}"
                  class="btn btn-primary"
                >
                  <i class="bi bi-calendar-range"></i> Auto-llenar
                </a>
                <a
                  href="${pageContext.request.contextPath}/order?action=specificSlot&id=${order.id}"
                  class="btn btn-outline-primary"
                >
                  <i class="bi bi-calendar-date"></i> Slot específico
                </a>
              </div>
            </div>
          </c:if>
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
