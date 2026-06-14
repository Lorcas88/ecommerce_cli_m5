<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Seleccionar Servicios - LorcasDev Store" />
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
        <c:choose>
          <c:when test="${not empty quote}">
            <h1 class="mb-4">Agregar Catálogos a Cotización #${quote.id}</h1>
          </c:when>
          <c:otherwise>
            <h1 class="mb-4">Nueva Cotización - Seleccionar Servicios</h1>
          </c:otherwise>
        </c:choose>

        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="alertModal" />
          <jsp:param name="message" value="${error}" />
          <jsp:param name="type" value="danger" />
        </jsp:include>

        <div class="card p-5">
          <div class="mx-auto">
            <h2>Seleccione los servicios (catálogos)</h2>
            <p class="text-muted">
              Los ítems obligatorios de cada servicio se incluirán
              automáticamente. Podrá agregar ítems opcionales después.
            </p>
          </div>

          <form action="${pageContext.request.contextPath}/quote" method="post">
            <input type="hidden" name="action" value="preview" />
            <c:if test="${not empty quote}">
              <input type="hidden" name="quoteId" value="${quote.id}" />
            </c:if>

            <c:choose>
              <c:when test="${empty catalogs}">
                <div class="text-center card border border-info px-0 py-5">
                  No hay servicios disponibles.
                </div>
              </c:when>
              <c:otherwise>
                <div
                  class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-4 text-start"
                >
                  <c:forEach var="catalog" items="${catalogs}">
                    <div class="col">
                      <article class="card text-bg-secondary h-100">
                        <c:if test="${not empty catalog.imageUrl}">
                          <img
                            src="${pageContext.request.contextPath}/${catalog.imageUrl}"
                            class="card-img-top"
                          />
                        </c:if>
                        <div class="card-body">
                          <div class="form-check mb-2">
                            <c:set
                              var="isAlreadySelected"
                              value="${selectedCatalogIds.contains(catalog.id)}"
                            />
                            <input class="form-check-input" type="checkbox"
                            name="selectedCatalogs" value="${catalog.id}"
                            id="catalog-${catalog.id}" ${isAlreadySelected ?
                            'checked disabled' : ''} />
                            <label
                              class="form-check-label fw-bold fs-5"
                              for="catalog-${catalog.id}"
                            >
                              ${catalog.name}
                              <c:if test="${isAlreadySelected}">
                                <span class="badge bg-success ms-1"
                                  >Ya seleccionado</span
                                >
                              </c:if>
                            </label>
                          </div>
                          <p class="card-text">${catalog.description}</p>
                          <p class="card-text">
                            <small class="text-muted"
                              >Precio base: $${catalog.price}</small
                            >
                          </p>
                        </div>
                      </article>
                    </div>
                  </c:forEach>
                </div>
              </c:otherwise>
            </c:choose>

            <div class="mt-4">
              <c:choose>
                <c:when test="${not empty quote}">
                  <a
                    href="${pageContext.request.contextPath}/quote?action=edit&id=${quote.id}"
                    class="btn btn-secondary me-2"
                    >Cancelar</a
                  >
                </c:when>
                <c:otherwise>
                  <a
                    href="${pageContext.request.contextPath}/quote?action=list"
                    class="btn btn-secondary me-2"
                    >Cancelar</a
                  >
                </c:otherwise>
              </c:choose>
              <button type="submit" class="btn btn-primary">
                <c:choose>
                  <c:when test="${not empty quote}"
                    >Agregar Seleccionados</c:when
                  >
                  <c:otherwise>Siguiente</c:otherwise>
                </c:choose>
              </button>
            </div>
          </form>
        </div>
      </section>
    </main>
    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
