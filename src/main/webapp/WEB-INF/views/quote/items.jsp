<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param
        name="title"
        value="Agregar Ítems Opcionales - LorcasDev Store"
      />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="cart" />
      </jsp:include>
    </header>
    <main class="flex-fill mt-5">
      <section class="container text-center">
        <c:choose>
          <c:when test="${not empty quote}">
            <h1 class="mb-4">
              Cotización #${quote.id} - Agregar Ítems Opcionales
            </h1>
          </c:when>
          <c:otherwise>
            <h1 class="mb-4">Agregar Ítems Opcionales</h1>
          </c:otherwise>
        </c:choose>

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
          <form action="${pageContext.request.contextPath}/quote" method="post">
            <c:choose>
              <c:when test="${not empty quote}">
                <input type="hidden" name="action" value="addItems" />
                <input type="hidden" name="id" value="${quote.id}" />
              </c:when>
              <c:otherwise>
                <input type="hidden" name="action" value="create" />
              </c:otherwise>
            </c:choose>

            <div class="mx-auto mb-3">
              <h2>Ítems obligatorios incluidos</h2>
              <p class="text-muted">
                Estos ítems se incluirán automáticamente en la cotización.
              </p>
            </div>

            <c:choose>
              <c:when test="${empty quote and not empty cartItems}">
                <div class="table-responsive">
                  <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                      <tr>
                        <th>Catálogo</th>
                        <th>Ítem</th>
                        <th>Precio</th>
                        <th>Horas</th>
                        <th></th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:set var="lastCatName" value="" />
                      <c:forEach var="ci" items="${cartItems}">
                        <tr>
                          <td>${ci.catalogName}</td>
                          <td>${ci.itemName}</td>
                          <td>$${ci.price}</td>
                          <td>${ci.hours}h</td>
                          <td class="text-end">
                            <c:if test="${ci.catalogName != lastCatName}">
                              <a
                                href="#"
                                class="btn btn-sm btn-outline-danger"
                                title="Quitar catálogo"
                                onclick="event.preventDefault(); showConfirmModal('¿Quitar todo el catálogo ${ci.catalogName} del carrito?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=removeCatalogFromCart&catalogName=${ci.catalogName}'; })"
                              >
                                <i class="bi bi-x-lg"></i>
                              </a>
                            </c:if>
                            <c:set
                              var="lastCatName"
                              value="${ci.catalogName}"
                            />
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>
              </c:when>
              <c:when test="${not empty quote and not empty requiredItems}">
                <div class="table-responsive">
                  <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                      <tr>
                        <th>Catálogo</th>
                        <th>Ítem</th>
                        <th>Precio</th>
                        <th>Horas</th>
                        <th></th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:set var="lastCatId" value="0" />
                      <c:forEach var="qi" items="${requiredItems}">
                        <tr>
                          <td>${qi.catalogItem.catalog.name}</td>
                          <td>${qi.catalogItem.item.name}</td>
                          <td>$${qi.unitPrice}</td>
                          <td>${qi.estimatedHours}h</td>
                          <td class="text-end">
                            <c:if
                              test="${qi.catalogItem.catalog.id != lastCatId}"
                            >
                              <a
                                href="#"
                                class="btn btn-sm btn-outline-danger"
                                title="Quitar catálogo"
                                onclick="event.preventDefault(); showConfirmModal('¿Quitar todo el catálogo ${qi.catalogItem.catalog.name} de la cotización?', function() { window.location.href='${pageContext.request.contextPath}/quote?action=removeCatalog&id=${quote.id}&catalogId=${qi.catalogItem.catalog.id}'; })"
                              >
                                <i class="bi bi-x-lg"></i>
                              </a>
                            </c:if>
                            <c:set
                              var="lastCatId"
                              value="${qi.catalogItem.catalog.id}"
                            />
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>
              </c:when>
              <c:otherwise>
                <div
                  class="text-center card border border-secondary px-0 py-5 mb-4"
                >
                  No hay ítems obligatorios.
                </div>
              </c:otherwise>
            </c:choose>

            <div class="mx-auto mt-4 mb-3">
              <h2>Agregar ítems opcionales</h2>
              <p class="text-muted">
                Seleccione ítems opcionales adicionales para incluir en la
                cotización.
              </p>
            </div>

            <c:if test="${not empty quote}">
              <div class="text-end mb-3">
                <a
                  href="${pageContext.request.contextPath}/quote?action=new&quoteId=${quote.id}"
                  class="btn btn-outline-info btn-sm"
                >
                  <i class="bi bi-plus-circle"></i> Agregar más catálogos
                </a>
              </div>
            </c:if>

            <c:choose>
              <c:when test="${not empty optionalItems}">
                <div class="table-responsive">
                  <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                      <tr>
                        <th style="width: 40px;"></th>
                        <th>Catálogo</th>
                        <th>Ítem</th>
                        <th>Precio</th>
                        <th>Horas</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="ci" items="${optionalItems}">
                        <tr>
                          <td>
                            <input
                              class="form-check-input"
                              type="checkbox"
                              name="selectedOptionalItems"
                              value="${ci.id}"
                              id="opt-${ci.id}"
                              data-price="${ci.finalPrice}"
                              data-hours="${ci.finalEstimatedHours}"
                            />
                          </td>
                          <td>${ci.catalog.name}</td>
                          <td class="fw-bold">${ci.item.name}</td>
                          <td>$${ci.finalPrice}</td>
                          <td>${ci.finalEstimatedHours}h</td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>

                <div class="mt-4">
                  <div class="row">
                    <div class="col-md-4">
                      <div class="form-floating mb-3">
                        <input
                          type="number"
                          class="form-control"
                          id="optSubtotal"
                          readonly
                          value="0"
                        />
                        <label for="optSubtotal">Subtotal Opcionales ($)</label>
                      </div>
                    </div>
                    <div class="col-md-4">
                      <div class="form-floating mb-3">
                        <input
                          type="number"
                          class="form-control"
                          id="quoteTotal"
                          readonly
                          value="${not empty quote ? quote.total : cartSubtotal}"
                        />
                        <label for="quoteTotal">Total Cotización ($)</label>
                      </div>
                    </div>
                    <div class="col-md-4">
                      <div class="form-floating mb-3">
                        <input
                          type="number"
                          class="form-control"
                          id="optHours"
                          readonly
                          value="0"
                          step="0.5"
                        />
                        <label for="optHours">Horas Adicionales</label>
                      </div>
                    </div>
                  </div>
                </div>
              </c:when>
              <c:otherwise>
                <div
                  class="text-center card border border-secondary px-0 py-5 mb-4"
                >
                  No hay ítems opcionales.
                </div>
              </c:otherwise>
            </c:choose>

            <div class="mt-4">
              <c:choose>
                <c:when test="${not empty quote}">
                  <a
                    href="${pageContext.request.contextPath}/quote?action=detail&id=${quote.id}"
                    class="btn btn-outline-secondary me-2"
                    ><i class="bi bi-arrow-left"></i> Volver al detalle</a
                  >
                  <button type="submit" class="btn btn-primary">
                    Agregar Seleccionados
                  </button>
                </c:when>
                <c:otherwise>
                  <a
                    href="${pageContext.request.contextPath}/quote?action=new"
                    class="btn btn-outline-secondary me-2"
                    ><i class="bi bi-arrow-left"></i> Volver a Seleccionar
                    Servicios</a
                  >
                  <a
                    href="#"
                    class="btn btn-outline-danger me-2"
                    onclick="event.preventDefault(); showConfirmModal('¿Limpiar el carrito? Se eliminarán todos los ítems seleccionados.', function() { window.location.href='${pageContext.request.contextPath}/quote?action=clearcart'; })"
                    ><i class="bi bi-trash"></i> Limpiar carrito</a
                  >
                  <button type="submit" class="btn btn-primary">
                    <i class="bi bi-check-circle"></i> Crear Cotización
                  </button>
                </c:otherwise>
              </c:choose>
            </div>
          </form>
        </div>
      </section>
    </main>
    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/confirmModal.jsp" />
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>

    <script>
      document.addEventListener("DOMContentLoaded", function () {
        var checkboxes = document.querySelectorAll(
          'input[name="selectedOptionalItems"]'
        );
        var optSubtotalField = document.getElementById("optSubtotal");
        var quoteTotalField = document.getElementById("quoteTotal");
        var optHoursField = document.getElementById("optHours");
        var baseTotal = parseInt(quoteTotalField.value) || 0;

        function updateTotals() {
          var optSubtotal = 0;
          var optHours = 0;
          checkboxes.forEach(function (checkbox) {
            if (checkbox.checked) {
              var priceAttr = checkbox.getAttribute("data-price");
              var hoursAttr = checkbox.getAttribute("data-hours");
              if (priceAttr) {
                optSubtotal += parseInt(priceAttr) || 0;
              }
              if (hoursAttr) {
                optHours += parseFloat(hoursAttr) || 0;
              }
            }
          });
          optSubtotalField.value = optSubtotal;
          quoteTotalField.value = baseTotal + optSubtotal;
          optHoursField.value = optHours;
        }

        checkboxes.forEach(function (checkbox) {
          checkbox.addEventListener("change", updateTotals);
        });

        updateTotals();
      });
    </script>
  </body>
</html>
