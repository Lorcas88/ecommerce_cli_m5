<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Inicio - LorcasDev Store" />
    </jsp:include>
  </head>

  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="home" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section>
        <h1 class="text-center mb-4">Servicios de Desarrollo</h1>
        <%-- Card producto --%>
        <div class="container text-center">
          <div
            class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-4"
            id="cards_container"
          >
            <%-- JS Filling --%>
          </div>
        </div>
      </section>
    </main>

    <footer class="text-center mt-5 p-4">
      <jsp:include page="/WEB-INF/components/footer.jsp"></jsp:include>
    </footer>
    <script
      src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"
      integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI"
      crossorigin="anonymous"
    ></script>
    <%-- <script type="module" src="js/app.js"></script> --%>
  </body>
</html>
