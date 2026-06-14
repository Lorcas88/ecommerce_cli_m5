<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Detalle de Cliente - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="customer" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Detalle del Cliente</h1>
          </div>
          <div class="col-auto d-flex gap-2">
            <c:if test="${sessionScope.role == 'ADMIN'}">
              <a
                href="${pageContext.request.contextPath}/customer?action=edit&id=${customer.id}"
                class="btn btn-warning"
                >Editar</a
              >
              <button
                type="button"
                class="btn btn-danger"
                data-bs-toggle="modal"
                data-bs-target="#deleteModal"
                data-id="${customer.id}"
                data-name="${customer.companyName != null ? customer.companyName : 'Cliente #' += customer.id}"
              >
                Eliminar
              </button>
            </c:if>
            <a
              href="${pageContext.request.contextPath}/customer?action=list"
              class="btn btn-secondary"
              >Volver a la lista</a
            >
          </div>
        </div>

        <div class="card p-4 mx-auto" style="max-width: 800px;">
          <div class="card-body">
            <h2 class="mb-3 text-info">
              ${customer.companyName != null ? customer.companyName : 'Cliente
              #' += customer.id}
            </h2>

            <ul class="list-group list-group-flush mb-3 bg-transparent fs-5">
              <li class="list-group-item bg-transparent text-white">
                <strong>Teléfono:</strong> ${customer.phone != null ?
                customer.phone : 'N/A'}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Dirección:</strong> ${customer.address != null ?
                customer.address : 'N/A'}
              </li>
              <li class="list-group-item bg-transparent text-white">
                <strong>Registrado:</strong> ${customer.createdAt}
              </li>
            </ul>
          </div>
        </div>
      </section>
    </main>

    <jsp:include page="/WEB-INF/components/deleteModal.jsp">
      <jsp:param
        name="actionUrl"
        value="${pageContext.request.contextPath}/customer"
      />
      <jsp:param name="entityLabel" value="el cliente" />
    </jsp:include>
    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <jsp:include page="/WEB-INF/components/scripts.jsp"></jsp:include>
  </body>
</html>
