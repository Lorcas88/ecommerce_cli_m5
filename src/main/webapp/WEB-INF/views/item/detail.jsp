<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Detalle de Item - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="item" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Detalle del Item</h1>
          </div>
          <div class="col-auto d-flex gap-2">
            <a
              href="${pageContext.request.contextPath}/item?action=edit&id=${item.id}"
              class="btn btn-warning"
              >Editar</a
            >
            <button
              type="button"
              class="btn btn-danger"
              data-bs-toggle="modal"
              data-bs-target="#deleteModal"
              data-id="${item.id}"
              data-name="${item.name}"
            >
              Eliminar
            </button>
            <a
              href="${pageContext.request.contextPath}/item?action=list"
              class="btn btn-secondary"
              >Volver a la lista</a
            >
          </div>
        </div>

        <div class="card p-4 mx-auto" style="max-width: 800px;">
          <div class="card-body">
            <h2 class="mb-3 text-info">${item.name}</h2>
            <p class="text-muted fs-5 mb-4">${item.description}</p>

            <ul class="list-group list-group-flush mb-3 bg-transparent fs-5">
              <li class="list-group-item bg-transparent text-white">
                <strong>Precio Base Unitario:</strong> $${item.baseUnitPrice}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Horas Estimadas Base:</strong>
                ${item.baseEstimatedHours} hrs
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Estado:</strong>
                <span
                  class="badge ${item.active ? 'text-bg-success' : 'text-bg-danger'}"
                >
                  ${item.active ? 'Activo' : 'Inactivo'}
                </span>
              </li>
            </ul>
          </div>
        </div>
      </section>
    </main>

    <jsp:include page="/WEB-INF/components/deleteModal.jsp">
      <jsp:param
        name="actionUrl"
        value="${pageContext.request.contextPath}/item"
      />
      <jsp:param name="entityLabel" value="el item" />
    </jsp:include>
    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
