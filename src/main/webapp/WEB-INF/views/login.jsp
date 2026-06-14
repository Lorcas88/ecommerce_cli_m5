<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Iniciar Sesión - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <main class="flex-fill d-flex align-items-center">
      <section class="container">
        <div class="row justify-content-center">
          <div class="col-md-5">
            <div class="card p-5">
              <h2 class="text-center mb-4">Iniciar Sesión</h2>

              <jsp:include page="/WEB-INF/components/alertModal.jsp">
                <jsp:param name="modalId" value="msgModal" />
                <jsp:param name="message" value="${param.msg}" />
                <jsp:param name="type" value="success" />
              </jsp:include>
              <jsp:include page="/WEB-INF/components/alertModal.jsp">
                <jsp:param name="modalId" value="errorModal" />
                <jsp:param
                  name="message"
                  value="${param.error == '1' ? 'Credenciales incorrectas o usuario inactivo' : ''}"
                />
                <jsp:param name="type" value="danger" />
              </jsp:include>

              <form
                action="${pageContext.request.contextPath}/login"
                method="post"
              >
                <div class="form-floating mb-3">
                  <input
                    type="text"
                    name="username"
                    class="form-control"
                    id="username"
                    placeholder="Usuario"
                    required
                    value="${param.username}"
                  />
                  <label for="username">Usuario</label>
                </div>

                <div class="form-floating mb-4">
                  <input
                    type="password"
                    name="password"
                    class="form-control"
                    id="password"
                    placeholder="Contraseña"
                    required
                  />
                  <label for="password">Contraseña</label>
                </div>

                <div class="d-grid">
                  <button type="submit" class="btn btn-primary py-3">
                    Ingresar
                  </button>
                </div>
              </form>

              <div class="text-center mt-4">
                <span class="text-muted">¿No tienes cuenta?</span>
                <a
                  href="${pageContext.request.contextPath}/register"
                  class="text-info text-decoration-none"
                  >Regístrate aquí</a
                >
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
