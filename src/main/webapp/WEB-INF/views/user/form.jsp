<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Formulario de Usuario - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="user" />
      </jsp:include>
    </header>
    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">
          ${user != null ? 'Editar Usuario' : 'Nuevo Usuario'}
        </h1>

        <div class="card p-5 mx-auto" style="max-width: 600px;">
          <div class="mx-auto">
            <h2>${user != null ? 'Actualizar Datos' : 'Crear Usuario'}</h2>
          </div>

          <jsp:include page="/WEB-INF/components/alertModal.jsp">
            <jsp:param name="modalId" value="alertModal" />
            <jsp:param name="message" value="${error}" />
            <jsp:param name="type" value="danger" />
          </jsp:include>

          <form
            action="${pageContext.request.contextPath}/user"
            method="post"
            class="card border border-info px-0 py-5"
          >
            <input
              type="hidden"
              name="action"
              value="${user != null ? 'update' : 'save'}"
            />
            <c:if test="${user != null}">
              <input type="hidden" name="id" value="${user.id}" />
            </c:if>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Nombre de usuario</label>
              <input
                type="text"
                name="username"
                class="form-control"
                required
                value="${user != null ? user.username : ''}"
                ${user
                !="null"
                ?
                'readonly'
                :
                ''}
              />
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Email</label>
              <input
                type="email"
                name="email"
                class="form-control"
                required
                value="${user != null ? user.email : ''}"
              />
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Nombre completo</label>
              <input
                type="text"
                name="fullName"
                class="form-control"
                required
                value="${user != null ? user.fullName : ''}"
              />
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1"
                >Contraseña ${user != null ? '(dejar vacío para no cambiar)' :
                ''}</label
              >
              <input type="password" name="password" class="form-control" ${user
              == null ? 'required' : ''} minlength="6" />
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Rol</label>
              <select name="role" class="form-select" required>
                <option
                  value="comercial"
                  ${user
                  !="null"
                  &&
                  user.comercial
                  ?
                  'selected'
                  :
                  ''}
                >
                  Comercial
                </option>
                <option
                  value="admin"
                  ${user
                  !="null"
                  &&
                  user.role.name() == 'ADMIN'
                  ?
                  'selected'
                  :
                  ''}
                >
                  Administrador
                </option>
              </select>
            </div>

            <div class="mx-4 mb-3 form-check form-switch text-start">
              <input class="form-check-input" type="checkbox" role="switch"
              name="isActive" id="isActive" ${user == null || (user != null &&
              user.active) ? 'checked' : ''}>
              <label class="form-check-label" for="isActive">Activo</label>
            </div>

            <div class="d-flex justify-content-center gap-3 mt-4 mx-4">
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="true" />
                <jsp:param name="type" value="submit" />
                <jsp:param name="variant" value="primary" />
                <jsp:param name="text" value="Guardar" />
              </jsp:include>
              <a
                href="${pageContext.request.contextPath}/user?action=list"
                class="btn btn-secondary"
                >Cancelar</a
              >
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
