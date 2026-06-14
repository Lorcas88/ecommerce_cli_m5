<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Detalle del Servicio - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="catalog" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Detalle del Servicio</h1>
          </div>
          <div class="col-auto d-flex gap-2">
            <a
              href="${pageContext.request.contextPath}/catalog?action=edit&id=${catalog.id}"
              class="btn btn-warning"
              >Editar</a
            >
            <button
              type="button"
              class="btn btn-danger"
              data-bs-toggle="modal"
              data-bs-target="#deleteModal"
              data-id="${catalog.id}"
              data-name="${catalog.name}"
            >
              Eliminar
            </button>
            <a
              href="${pageContext.request.contextPath}/catalog?action=list"
              class="btn btn-secondary"
              >Volver al catálogo</a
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
          <jsp:param
            name="message"
            value="${param.error != null ? param.error : error}"
          />
          <jsp:param name="type" value="danger" />
        </jsp:include>

        <div class="card p-4 mb-4">
          <div class="row">
            <div class="col-md-5 mb-3 text-center">
              <c:choose>
                <c:when test="${not empty catalog.imageUrl}">
                  <img
                    src="${pageContext.request.contextPath}/${catalog.imageUrl}"
                    alt="${catalog.name}"
                    class="img-fluid rounded border border-secondary"
                  />
                </c:when>
                <c:otherwise>
                  <div
                    class="bg-secondary text-white d-flex align-items-center justify-content-center rounded"
                    style="height: 250px;"
                  >
                    <span>Sin imagen disponible</span>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>
            <div class="col-md-7">
              <h2 class="mb-3">${catalog.name}</h2>
              <p class="text-muted fs-5 mb-4">${catalog.description}</p>

              <ul class="list-group list-group-flush mb-3 bg-transparent fs-5">
                <li class="list-group-item bg-transparent text-white">
                  <strong>Precio:</strong> $${catalog.price}
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Horas base estimadas:</strong>
                  ${catalog.estimatedBaseHours} hrs
                </li>
                <li class="list-group-item bg-transparent text-white">
                  <strong>Estado:</strong>
                  <span
                    class="badge ${catalog.active ? 'text-bg-success' : 'text-bg-danger'}"
                  >
                    ${catalog.active ? 'Activo' : 'Inactivo'}
                  </span>
                </li>
              </ul>
            </div>
          </div>
        </div>

        <div class="card p-4">
          <div class="d-flex justify-content-between align-items-center mb-4">
            <h3 class="mb-0">Servicios incluidos</h3>
            <a
              href="${pageContext.request.contextPath}/catalog-item?action=new&catalogId=${catalog.id}&fromCatalog=1"
              class="btn btn-primary"
              >+ Agregar Servicio</a
            >
          </div>

          <c:choose>
            <c:when test="${empty catalogItems}">
              <div class="text-center card border border-info px-0 py-5">
                No hay servicios asociados a este catálogo.
              </div>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table
                  class="table table-dark table-striped table-hover align-middle text-start border-secondary"
                >
                  <thead>
                    <tr>
                      <th>Item</th>
                      <th>Complejidad</th>
                      <th>Opcional</th>
                      <th>Estado</th>
                      <th>Precio</th>
                      <th>Horas</th>
                      <th class="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="ci" items="${catalogItems}">
                      <tr>
                        <td class="fw-bold">${ci.item.name}</td>
                        <td>${ci.complexityLevel}</td>
                        <td>
                          <span
                            class="badge ${ci.optional ? 'text-bg-info' : 'text-bg-secondary'}"
                          >
                            ${ci.optional ? 'Sí' : 'No'}
                          </span>
                        </td>
                        <td>
                          <span
                            class="badge ${ci.active ? 'text-bg-success' : 'text-bg-danger'}"
                          >
                            ${ci.active ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td>$${ci.finalPrice}</td>
                        <td>${ci.finalEstimatedHours} hrs</td>
                        <td class="text-end text-nowrap">
                          <a
                            href="${pageContext.request.contextPath}/catalog-item?action=edit&id=${ci.id}&fromCatalog=1&catalogId=${catalog.id}"
                            class="btn btn-sm btn-warning"
                            title="Editar"
                            ><i class="bi bi-pencil"></i
                          ></a>
                          <button
                            type="button"
                            class="btn btn-sm btn-danger"
                            data-bs-toggle="modal"
                            data-bs-target="#deleteCatalogItemModal"
                            data-id="${ci.id}"
                            data-name="${ci.item.name}"
                            title="Eliminar"
                          >
                            <i class="bi bi-trash"></i>
                          </button>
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

    <jsp:include page="/WEB-INF/components/deleteModal.jsp">
      <jsp:param
        name="actionUrl"
        value="${pageContext.request.contextPath}/catalog"
      />
      <jsp:param name="entityLabel" value="el servicio" />
    </jsp:include>

    <div
      class="modal fade"
      id="deleteCatalogItemModal"
      tabindex="-1"
      aria-labelledby="deleteCatalogItemModalLabel"
      aria-hidden="true"
    >
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title" id="deleteCatalogItemModalLabel">
              Confirmar eliminación
            </h5>
            <button
              type="button"
              class="btn-close"
              data-bs-dismiss="modal"
              aria-label="Cerrar"
            ></button>
          </div>
          <div class="modal-body">
            ¿Estás seguro de que deseas eliminar
            <strong id="deleteCatalogItemName"></strong> de este catálogo?
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-secondary"
              data-bs-dismiss="modal"
            >
              Cancelar
            </button>
            <form
              id="deleteCatalogItemForm"
              method="post"
              action="${pageContext.request.contextPath}/catalog-item"
              class="d-inline"
            >
              <input type="hidden" name="action" value="delete" />
              <input type="hidden" name="id" id="deleteCatalogItemId" />
              <input type="hidden" name="fromCatalog" value="1" />
              <input type="hidden" name="catalogId" value="${catalog.id}" />
              <button type="submit" class="btn btn-danger">Eliminar</button>
            </form>
          </div>
        </div>
      </div>
    </div>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
    <script>
      document
        .getElementById("deleteCatalogItemModal")
        .addEventListener("show.bs.modal", function (event) {
          var button = event.relatedTarget;
          var id = button.getAttribute("data-id");
          var name = button.getAttribute("data-name");
          document.getElementById("deleteCatalogItemId").value = id;
          document.getElementById("deleteCatalogItemName").textContent = name;
        });
    </script>
  </body>
</html>
