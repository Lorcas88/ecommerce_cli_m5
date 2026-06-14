<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Catálogo Servicios - LorcasDev Store" />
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
        <h1 class="mb-4">Gestión de Catálogos</h1>

        <div class="card p-5">
          <div class="mx-auto">
            <h2>
              ${catalog != null ? 'Editar Servicio' : 'Agregar nuevo servicio'}
            </h2>
          </div>

          <jsp:include page="/WEB-INF/components/alertModal.jsp">
            <jsp:param name="modalId" value="alertModal" />
            <jsp:param name="message" value="${error}" />
            <jsp:param name="type" value="danger" />
          </jsp:include>

          <form
            action="${pageContext.request.contextPath}/catalog"
            method="post"
            enctype="multipart/form-data"
            class="card border border-info px-0 py-5"
          >
            <%-- Input used to help controlling actions in one Servlet --%>
            <input
              type="hidden"
              name="action"
              value="${catalog != null ? 'update' : 'save'}"
            />
            <c:if test="${catalog != null}">
              <input type="hidden" name="id" value="${catalog.id}" />
            </c:if>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param name="placeholder" value="Ej: Desarrollo web" />
              <jsp:param name="label" value="Nombre" />
              <jsp:param name="name" value="name" />
              <jsp:param name="maxlength" value="120" />
              <jsp:param name="value" value="${catalog.name}" />
              <jsp:param name="required" value="true" />
            </jsp:include>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param
                name="placeholder"
                value="Ej: Diseño y desarrollo de sitios web modernos, landing pages y aplicaciones web"
              />
              <jsp:param name="label" value="Descripción" />
              <jsp:param name="name" value="description" />
              <jsp:param name="value" value="${catalog.description}" />
            </jsp:include>

            <div class="mx-4 mb-3 text-start">
              <c:if test="${not empty catalog.imageUrl}">
                <div class="mb-3">
                  <p class="form-label ms-1 mb-1">Imagen actual:</p>
                  <img
                    src="${pageContext.request.contextPath}/${catalog.imageUrl}"
                    alt="Imagen actual"
                    class="img-thumbnail bg-dark border-secondary"
                    style="max-height: 120px;"
                  />
                </div>
              </c:if>
              <label class="form-label ms-1"
                >${not empty catalog.imageUrl ? 'Cambiar imagen (Opcional)' :
                'Imagen del servicio'}</label
              >
              <input
                type="file"
                class="form-control"
                name="image"
                accept="image/*"
              />
            </div>

            <div class="d-flex gap-3 mt-2 mx-auto">
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="true" />
                <jsp:param name="type" value="submit" />
                <jsp:param name="variant" value="primary" />
                <jsp:param name="text" value="Guardar" />
              </jsp:include>
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="false" />
                <jsp:param
                  name="href"
                  value="${pageContext.request.contextPath}/catalog"
                />
                <jsp:param name="variant" value="secondary" />
                <jsp:param name="text" value="Cancelar" />
              </jsp:include>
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
