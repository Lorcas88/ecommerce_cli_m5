<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Catálogo de Servicios - LorcasDev Store" />
    </jsp:include>
    <style>
      .btn-overlay-delete {
        color: rgba(255, 255, 255, 0.8) !important;
        text-shadow: 0 0 5px rgba(0, 0, 0, 0.7); /* Sombra para que se note sobre imágenes claras */
        transition: color 0.2s ease-in-out;
      }
      .btn-overlay-delete:hover {
        color: #dc3545 !important; /* Rojo al hacer hover */
      }
    </style>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="catalog" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container text-center">
        <%-- Card producto --%>
        <h1 class="mb-4">Gestión de Catálogos</h1>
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
          <div class="mx-auto">
            <h2>Catálogo de Servicios</h2>
          </div>

          <div class="me-auto mb-4">
            <jsp:include page="/WEB-INF/components/button.jsp">
              <jsp:param name="isButton" value="false" />
              <jsp:param
                name="href"
                value="${pageContext.request.contextPath}/catalog?action=new"
              />
              <jsp:param name="variant" value="primary" />
              <jsp:param name="text" value="+ Agregar Catálogo" />
            </jsp:include>
          </div>

          <%-- Filling of service catalog --%>
          <c:choose>
            <c:when test="${empty catalogs}">
              <div class="text-center card border border-info px-0 py-5">
                No hay servicios registrados.
              </div>
            </c:when>
            <c:otherwise>
              <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-4">
                <c:forEach var="catalog" items="${catalogs}">
                  <div class="col">
                    <article class="card text-bg-secondary h-100">
                      <div class="position-relative">
                        <img
                          src="${pageContext.request.contextPath}/${catalog.imageUrl}"
                          class="card-img-top"
                        />
                        <button
                          type="button"
                          class="btn border-0 bg-transparent position-absolute top-0 end-0 m-2 btn-overlay-delete fs-4"
                          data-bs-toggle="modal"
                          data-bs-target="#deleteModal"
                          data-id="${catalog.id}"
                          data-name="${catalog.name}"
                        >
                          <i class="bi bi-trash"></i>
                        </button>
                      </div>
                      <div class="card-body">
                        <h5 class="card-title">${catalog.name}</h5>
                        <p class="card-text">${catalog.description}</p>
                        <div class="d-flex justify-content-center gap-4">
                          <a
                            href="${pageContext.request.contextPath}/catalog?action=detail&id=${catalog.id}"
                            class="btn btn-primary btn-add"
                            style="width: 120px;"
                            >Ver detalle</a
                          >
                          <a
                            href="${pageContext.request.contextPath}/catalog?action=edit&id=${catalog.id}"
                            class="btn btn-warning btn-add"
                            style="width: 120px;"
                            >Editar</a
                          >
                        </div>
                      </div>
                    </article>
                  </div>
                </c:forEach>

                <%-- Modal --%>
                <jsp:include page="/WEB-INF/components/deleteModal.jsp">
                  <jsp:param
                    name="actionUrl"
                    value="${pageContext.request.contextPath}/catalog"
                  />
                  <jsp:param name="entityLabel" value="el servicio" />
                </jsp:include>
              </div>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
    </main>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
