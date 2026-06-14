<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Formulario de Item - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="item" />
      </jsp:include>
    </header>
    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">Gestión de Items</h1>

        <div class="card p-5">
          <div class="mx-auto">
            <h2>${item != null ? 'Editar Item' : 'Agregar nuevo Item'}</h2>
          </div>

          <jsp:include page="/WEB-INF/components/alertModal.jsp">
            <jsp:param name="modalId" value="alertModal" />
            <jsp:param name="message" value="${error}" />
            <jsp:param name="type" value="danger" />
          </jsp:include>

          <form
            action="${pageContext.request.contextPath}/item"
            method="post"
            class="card border border-info px-0 py-5"
          >
            <input
              type="hidden"
              name="action"
              value="${item != null ? 'update' : 'save'}"
            />
            <c:if test="${item != null}">
              <input type="hidden" name="id" value="${item.id}" />
            </c:if>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param name="placeholder" value="Ej: Consultoría" />
              <jsp:param name="label" value="Nombre" />
              <jsp:param name="name" value="name" />
              <jsp:param name="maxlength" value="120" />
              <jsp:param name="value" value="${item.name}" />
              <jsp:param name="required" value="true" />
            </jsp:include>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param name="placeholder" value="Descripción detallada" />
              <jsp:param name="label" value="Descripción" />
              <jsp:param name="name" value="description" />
              <jsp:param name="value" value="${item.description}" />
            </jsp:include>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="number" />
              <jsp:param name="label" value="Precio Unitario Base" />
              <jsp:param name="name" value="baseUnitPrice" />
              <jsp:param name="value" value="${item.baseUnitPrice}" />
            </jsp:include>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="number" />
              <jsp:param name="label" value="Horas Base Estimadas" />
              <jsp:param name="name" value="baseEstimatedHours" />
              <jsp:param name="step" value="any" />
              <jsp:param name="value" value="${item.baseEstimatedHours}" />
            </jsp:include>

            <div class="mx-4 mb-3 form-check form-switch text-start">
              <input class="form-check-input" type="checkbox" role="switch"
              name="isActive" id="isActive" ${item == null || item.active ?
              'checked' : ''}>
              <label class="form-check-label" for="isActive">Activo</label>
            </div>

            <div class="d-flex gap-3 mt-4 mx-auto">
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
                  value="${pageContext.request.contextPath}/item"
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
