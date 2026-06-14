<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Formulario de Cliente - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="customer" />
      </jsp:include>
    </header>
    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">Gestión de Clientes</h1>

        <div class="card p-5">
          <div class="mx-auto">
            <h2>
              ${customer != null ? 'Editar Cliente' : 'Agregar nuevo Cliente'}
            </h2>
          </div>

          <jsp:include page="/WEB-INF/components/alertModal.jsp">
            <jsp:param name="modalId" value="alertModal" />
            <jsp:param name="message" value="${error}" />
            <jsp:param name="type" value="danger" />
          </jsp:include>

          <form
            action="${pageContext.request.contextPath}/customer"
            method="post"
            class="card border border-info px-0 py-5"
          >
            <input
              type="hidden"
              name="action"
              value="${customer != null ? 'update' : 'save'}"
            />
            <c:if test="${customer != null}">
              <input type="hidden" name="id" value="${customer.id}" />
            </c:if>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param name="placeholder" value="Ej: Mi Empresa SpA" />
              <jsp:param name="label" value="Empresa" />
              <jsp:param name="name" value="companyName" />
              <jsp:param name="maxlength" value="150" />
              <jsp:param name="value" value="${customer.companyName}" />
            </jsp:include>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param name="placeholder" value="Ej: +56911111111" />
              <jsp:param name="label" value="Teléfono" />
              <jsp:param name="name" value="phone" />
              <jsp:param name="maxlength" value="30" />
              <jsp:param name="value" value="${customer.phone}" />
            </jsp:include>

            <jsp:include page="/WEB-INF/components/input.jsp">
              <jsp:param name="type" value="text" />
              <jsp:param name="placeholder" value="Ej: Av. Principal 123" />
              <jsp:param name="label" value="Dirección" />
              <jsp:param name="name" value="address" />
              <jsp:param name="value" value="${customer.address}" />
            </jsp:include>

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
                  value="${pageContext.request.contextPath}/customer"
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
