<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Gestión de Items - LorcasDev Store" />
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
            <h2>Lista de Items</h2>
          </div>

          <div class="me-auto mb-4">
            <jsp:include page="/WEB-INF/components/button.jsp">
              <jsp:param name="isButton" value="false" />
              <jsp:param
                name="href"
                value="${pageContext.request.contextPath}/item?action=new"
              />
              <jsp:param name="variant" value="primary" />
              <jsp:param name="text" value="+ Agregar Item" />
            </jsp:include>
          </div>

          <c:choose>
            <c:when test="${empty items}">
              <div class="text-center card border border-info px-0 py-5">
                No hay items registrados.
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
                      <th>Nombre</th>
                      <th>Descripción</th>
                      <th>Precio Base</th>
                      <th>Horas Base</th>
                      <th>Estado</th>
                      <th class="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="item" items="${items}">
                      <tr>
                        <td>${item.id}</td>
                        <td class="fw-bold">${item.name}</td>
                        <td
                          class="text-truncate"
                          style="max-width: 200px;"
                          title="${item.description}"
                        >
                          ${item.description}
                        </td>
                        <td>$${item.baseUnitPrice}</td>
                        <td>${item.baseEstimatedHours} hrs</td>
                        <td>
                          <span
                            class="badge ${item.active ? 'text-bg-success' : 'text-bg-danger'}"
                          >
                            ${item.active ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td class="text-end text-nowrap">
                          <a
                            href="${pageContext.request.contextPath}/item?action=detail&id=${item.id}"
                            class="btn btn-sm btn-info text-white"
                            title="Ver"
                            ><i class="bi bi-eye"></i
                          ></a>
                          <a
                            href="${pageContext.request.contextPath}/item?action=edit&id=${item.id}"
                            class="btn btn-sm btn-warning"
                            title="Editar"
                            ><i class="bi bi-pencil"></i
                          ></a>
                          <button
                            type="button"
                            class="btn btn-sm btn-danger"
                            data-bs-toggle="modal"
                            data-bs-target="#deleteModal"
                            data-id="${item.id}"
                            data-name="${item.name}"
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
                    value="${pageContext.request.contextPath}/item"
                  />
                  <jsp:param name="entityLabel" value="el item" />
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
