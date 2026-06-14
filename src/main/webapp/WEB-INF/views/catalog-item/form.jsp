<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Formulario CatalogItem - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="catalog" />
      </jsp:include>
    </header>
    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">${fromCatalog ? 'Agregar Servicio al Catálogo' : 'Asociar Catálogo e Item'}</h1>

        <div class="card p-5 mx-auto" style="max-width: 600px;">
          <div class="mx-auto">
            <h2>${catalogItem != null ? 'Editar Relación' : 'Nueva Relación'}</h2>
          </div>

          <jsp:include page="/WEB-INF/components/alertModal.jsp">
            <jsp:param name="modalId" value="alertModal" />
            <jsp:param name="message" value="${error}" />
            <jsp:param name="type" value="danger" />
          </jsp:include>

          <form action="${pageContext.request.contextPath}/catalog-item" method="post" class="card border border-info px-0 py-5">
            <input type="hidden" name="action" value="${catalogItem != null ? 'update' : 'save'}" />
            <c:if test="${catalogItem != null}">
              <input type="hidden" name="id" value="${catalogItem.id}" />
            </c:if>
            <c:if test="${fromCatalog}">
              <input type="hidden" name="fromCatalog" value="1" />
            </c:if>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Catálogo</label>
              <select name="catalogId" class="form-select" required ${fromCatalog ? 'disabled' : ''}>
                <option value="">-- Seleccionar catálogo --</option>
                <c:forEach var="catalog" items="${catalogs}">
                  <c:set var="selected" value="${catalogItem != null && catalogItem.catalog.id == catalog.id || prefillCatalogId != null && prefillCatalogId == catalog.id}" />
                  <option value="${catalog.id}" ${selected ? 'selected' : ''}>${catalog.name}</option>
                </c:forEach>
              </select>
              <c:if test="${fromCatalog}">
                <input type="hidden" name="catalogId" value="${prefillCatalogId}" />
              </c:if>
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Item</label>
              <c:choose>
                <c:when test="${catalogItem != null}">
                  <c:set var="currentItemName" value="" />
                  <c:forEach var="item" items="${items}">
                    <c:if test="${item.id == catalogItem.item.id}">
                      <c:set var="currentItemName" value="${item.name}" />
                    </c:if>
                  </c:forEach>
                  <select name="itemId" class="form-select" required disabled>
                    <option value="${catalogItem.item.id}" selected>${currentItemName}</option>
                  </select>
                  <input type="hidden" name="itemId" value="${catalogItem.item.id}" />
                </c:when>
                <c:otherwise>
                  <select name="itemId" class="form-select" required>
                    <option value="">-- Seleccionar item --</option>
                    <c:forEach var="item" items="${items}">
                      <option value="${item.id}">${item.name}</option>
                    </c:forEach>
                  </select>
                </c:otherwise>
              </c:choose>
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Nivel de Complejidad</label>
              <select name="complexityLevel" class="form-select" required>
                <option value="low" ${catalogItem != null && catalogItem.complexityLevel.name() == 'LOW' ? 'selected' : ''}>Baja</option>
                <option value="medium" ${catalogItem == null || catalogItem.complexityLevel.name() == 'MEDIUM' ? 'selected' : ''}>Media</option>
                <option value="high" ${catalogItem != null && catalogItem.complexityLevel.name() == 'HIGH' ? 'selected' : ''}>Alta</option>
              </select>
            </div>

            <div class="mx-4 mb-3 form-check form-switch text-start">
              <input class="form-check-input" type="checkbox" role="switch" name="isOptional" id="isOptional" ${catalogItem != null && catalogItem.optional ? 'checked' : ''}>
              <label class="form-check-label" for="isOptional">Opcional</label>
            </div>

            <div class="mx-4 mb-3 form-check form-switch text-start">
              <input class="form-check-input" type="checkbox" role="switch" name="isActive" id="isActive" ${catalogItem == null || catalogItem.active ? 'checked' : ''}>
              <label class="form-check-label" for="isActive">Activo</label>
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Sobreescritura de Precio (opcional)</label>
              <input type="number" name="priceOverride" class="form-control"
                     id="priceOverride" placeholder="Precio"
                     <c:if test="${not empty catalogItem.priceOverride}">value="${catalogItem.priceOverride}"</c:if> />
              <c:if test="${catalogItem == null}">
                <small id="basePriceHelp" class="text-muted d-none">Valor base: $<span id="basePriceValue"></span></small>
              </c:if>
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Sobreescritura de Horas (opcional)</label>
              <input type="number" name="hoursOverride" class="form-control"
                     id="hoursOverride" placeholder="Horas" step="any"
                     <c:if test="${not empty catalogItem.hoursOverride}">value="${catalogItem.hoursOverride}"</c:if> />
              <c:if test="${catalogItem == null}">
                <small id="baseHoursHelp" class="text-muted d-none">Valor base: <span id="baseHoursValue"></span>h</small>
              </c:if>
            </div>

            <div class="d-flex justify-content-center gap-3 mt-4 mx-4">
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="true" />
                <jsp:param name="type" value="submit" />
                <jsp:param name="variant" value="primary" />
                <jsp:param name="text" value="Guardar" />
              </jsp:include>
              <c:choose>
                <c:when test="${fromCatalog}">
                  <a href="${pageContext.request.contextPath}/catalog?action=detail&id=${catalogItem != null ? catalogItem.catalog.id : prefillCatalogId}" class="btn btn-secondary">Cancelar</a>
                </c:when>
                <c:otherwise>
                  <a href="${pageContext.request.contextPath}/catalog-item" class="btn btn-secondary">Cancelar</a>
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
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
    <script>
      var itemData = {
        <c:forEach var="item" items="${items}" varStatus="st">
          ${item.id}: { price: ${item.baseUnitPrice}, hours: ${item.baseEstimatedHours} }<c:if test="${!st.last}">,</c:if>
        </c:forEach>
      };
      var itemSelect = document.querySelector('select[name="itemId"]');
      var basePriceHelp = document.getElementById('basePriceHelp');
      var basePriceValue = document.getElementById('basePriceValue');
      var baseHoursHelp = document.getElementById('baseHoursHelp');
      var baseHoursValue = document.getElementById('baseHoursValue');

      if (itemSelect) {
        function updateBaseValues() {
          var id = parseInt(itemSelect.value);
          if (id && itemData[id]) {
            basePriceValue.textContent = itemData[id].price.toLocaleString('es-CO');
            baseHoursValue.textContent = itemData[id].hours;
            basePriceHelp.classList.remove('d-none');
            baseHoursHelp.classList.remove('d-none');
          } else {
            basePriceHelp.classList.add('d-none');
            baseHoursHelp.classList.add('d-none');
          }
        }

        itemSelect.addEventListener('change', updateBaseValues);
        updateBaseValues();
      }
    </script>
  </body>
</html>
