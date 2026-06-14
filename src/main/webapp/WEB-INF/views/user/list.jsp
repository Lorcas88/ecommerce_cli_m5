<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Gestión de Usuarios - LorcasDev Store" />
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
        <h1 class="mb-4">Gestión de Usuarios</h1>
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
            <h2>Usuarios Registrados</h2>
          </div>

          <div class="me-auto mb-4">
            <jsp:include page="/WEB-INF/components/button.jsp">
              <jsp:param name="isButton" value="false" />
              <jsp:param
                name="href"
                value="${pageContext.request.contextPath}/user?action=new"
              />
              <jsp:param name="variant" value="primary" />
              <jsp:param name="text" value="+ Agregar Usuario" />
            </jsp:include>
          </div>

          <c:choose>
            <c:when test="${empty users}">
              <div class="text-center card border border-info px-0 py-5">
                No hay usuarios registrados.
              </div>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table
                  class="table table-dark table-striped table-hover align-middle text-start border-secondary"
                >
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Usuario</th>
                      <th>Nombre Completo</th>
                      <th>Rol</th>
                      <th>Estado</th>
                      <th class="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="u" items="${users}">
                      <tr>
                        <td>${u.id}</td>
                        <td class="fw-bold">${u.username}</td>
                        <td>${u.fullName}</td>
                        <td>
                          <span
                            class="badge ${u.role.name() == 'ADMIN' ? 'text-bg-warning' : 'text-bg-info'}"
                          >
                            ${u.role}
                          </span>
                        </td>
                        <td>
                          <span
                            class="badge ${u.active ? 'text-bg-success' : 'text-bg-danger'}"
                          >
                            ${u.active ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td class="text-end text-nowrap">
                          <a
                            href="${pageContext.request.contextPath}/user?action=edit&id=${u.id}"
                            class="btn btn-sm btn-warning"
                            title="Editar"
                            ><i class="bi bi-pencil"></i
                          ></a>
                          <button
                            type="button"
                            class="btn btn-sm btn-danger"
                            data-bs-toggle="modal"
                            data-bs-target="#deleteModal"
                            data-id="${u.id}"
                            data-name="${u.username}"
                            title="Eliminar"
                          >
                            <i class="bi bi-trash"></i>
                          </button>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>

                <jsp:include page="/WEB-INF/components/deleteModal.jsp">
                  <jsp:param
                    name="actionUrl"
                    value="${pageContext.request.contextPath}/user"
                  />
                  <jsp:param name="entityLabel" value="el usuario" />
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
