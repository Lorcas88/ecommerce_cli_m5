<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Gestionar Descuento - LorcasDev Store" />
    </jsp:include>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="quote" />
      </jsp:include>
    </header>
    <main class="flex-fill mt-5">
      <section class="container text-center">
        <h1 class="mb-4">Gestionar Descuento - Cotización #${quote.id}</h1>

        <div class="card p-5 mx-auto" style="max-width: 500px;">
          <jsp:include page="/WEB-INF/components/alertModal.jsp">
            <jsp:param name="modalId" value="alertModal" />
            <jsp:param name="message" value="${error}" />
            <jsp:param name="type" value="danger" />
          </jsp:include>

          <div class="mb-3 text-start">
            <p class="text-muted">Subtotal: <strong>$${quote.subtotal}</strong></p>
          </div>

          <form action="${pageContext.request.contextPath}/quote" method="post">
            <input type="hidden" name="action" value="setdiscount" />
            <input type="hidden" name="id" value="${quote.id}" />

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Tipo de Descuento</label>
              <select name="discountType" class="form-select" id="discountType">
                <option value="none" ${quote.discountType != null && quote.discountType.name() == 'NONE' ? 'selected' : ''}>Sin descuento</option>
                <option value="percentage" ${quote.discountType != null && quote.discountType.name() == 'PERCENTAGE' ? 'selected' : ''}>Porcentaje</option>
                <option value="fixed" ${quote.discountType != null && quote.discountType.name() == 'FIXED' ? 'selected' : ''}>Monto fijo</option>
              </select>
            </div>

            <div class="mx-4 mb-3 text-start" id="valueFieldGroup">
              <label class="form-label ms-1" id="valueLabel">Valor Descuento</label>
              <input type="number" name="discountValue" class="form-control" id="discountValue"
                     value="${quote.discountValue}" min="0" step="any" />
              <small class="text-muted" id="valueHelp"></small>
            </div>

            <div class="mx-4 mb-3 text-start">
              <label class="form-label ms-1">Monto a descontar</label>
              <input type="text" class="form-control" id="discountAmountPreview" readonly />
            </div>

            <div class="d-flex gap-3 mt-4 mx-auto">
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="true" />
                <jsp:param name="type" value="submit" />
                <jsp:param name="variant" value="primary" />
                <jsp:param name="text" value="Guardar Descuento" />
              </jsp:include>
              <jsp:include page="/WEB-INF/components/button.jsp">
                <jsp:param name="isButton" value="false" />
                <jsp:param name="href" value="${pageContext.request.contextPath}/quote?action=detail&id=${quote.id}" />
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
    <script>
      var subtotal = ${quote.subtotal};
      var typeSelect = document.getElementById('discountType');
      var valueInput = document.getElementById('discountValue');
      var valueLabel = document.getElementById('valueLabel');
      var valueHelp = document.getElementById('valueHelp');
      var valueGroup = document.getElementById('valueFieldGroup');
      var preview = document.getElementById('discountAmountPreview');

      function updateForm() {
        var type = typeSelect.value;
        if (type === 'none') {
          valueGroup.classList.add('d-none');
          preview.value = '$0';
        } else {
          valueGroup.classList.remove('d-none');
          if (type === 'percentage') {
            valueLabel.textContent = 'Porcentaje (%)';
            valueHelp.textContent = 'Ej: 10 = 10% del subtotal';
            valueInput.max = 100;
            valueInput.placeholder = 'Ej: 10';
          } else {
            valueLabel.textContent = 'Monto fijo ($)';
            valueHelp.textContent = 'Se descuenta el monto exacto ingresado';
            valueInput.removeAttribute('max');
            valueInput.placeholder = 'Ej: 50000';
          }
          calculateDiscount();
        }
      }

      function calculateDiscount() {
        var type = typeSelect.value;
        var value = parseFloat(valueInput.value) || 0;
        var amount = 0;
        if (type === 'percentage') {
          amount = Math.round(subtotal * value / 100);
          preview.value = '$' + amount.toLocaleString('es-CO');
        } else if (type === 'fixed') {
          amount = value;
          preview.value = '$' + amount.toLocaleString('es-CO');
        } else {
          preview.value = '$0';
        }
      }

      typeSelect.addEventListener('change', updateForm);
      valueInput.addEventListener('input', calculateDiscount);

      updateForm();
    </script>
  </body>
</html>
