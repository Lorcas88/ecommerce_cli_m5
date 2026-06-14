<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="es" data-bs-theme="dark">
  <head>
    <jsp:include page="/WEB-INF/components/head.jsp">
      <jsp:param name="title" value="Realizar Pago - LorcasDev Store" />
    </jsp:include>
    <style>
      .payment-card {
        max-width: 520px;
        margin: 0 auto;
        border: 1px solid rgba(255, 255, 255, 0.12);
        border-radius: 1rem;
        background: linear-gradient(135deg, #1a1d23 0%, #21252b 100%);
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
      }
      .payment-header {
        background: linear-gradient(135deg, #0d6efd 0%, #6610f2 100%);
        border-radius: 1rem 1rem 0 0;
        padding: 1.5rem;
        text-align: center;
      }
      .payment-header i {
        font-size: 2.5rem;
      }
      .payment-body {
        padding: 1.5rem;
      }
      .payment-footer {
        border-top: 1px solid rgba(255, 255, 255, 0.08);
        padding: 1rem 1.5rem;
        text-align: center;
      }
    </style>
  </head>
  <body class="d-flex flex-column min-vh-100">
    <header class="sticky-top">
      <jsp:include page="/WEB-INF/components/navbar.jsp">
        <jsp:param name="activePage" value="payment" />
      </jsp:include>
    </header>

    <main class="flex-fill mt-5">
      <section class="container">
        <div class="row mb-4 align-items-center">
          <div class="col">
            <h1>Realizar Pago</h1>
          </div>
          <div class="col-auto">
            <a
              href="${pageContext.request.contextPath}/order?action=detail&id=${order.id}"
              class="btn btn-secondary"
            >
              <i class="bi bi-arrow-left"></i> Volver
            </a>
          </div>
        </div>

        <jsp:include page="/WEB-INF/components/alertModal.jsp">
          <jsp:param name="modalId" value="alertModal" />
          <jsp:param name="message" value="${error}" />
          <jsp:param name="type" value="danger" />
        </jsp:include>

        <div class="payment-card">
          <div class="payment-header">
            <i class="bi bi-credit-card-2-front text-white"></i>
            <h4 class="text-white mb-0 mt-2">Pago: ${milestone}</h4>
            <small class="text-white-50"
              >Orden #${order.id} — Total: $${order.total}</small
            >
          </div>

          <form
            action="${pageContext.request.contextPath}/payment"
            method="post"
          >
            <div class="payment-body">
              <input type="hidden" name="action" value="pay" />
              <input type="hidden" name="orderId" value="${order.id}" />
              <input type="hidden" name="milestone" value="${milestone}" />

              <div class="mb-3 text-center">
                <div class="text-muted mb-1">Monto a pagar</div>
                <div class="display-6 fw-bold text-white">$${amount}</div>
                <div class="text-muted">${percentage}% del total</div>
              </div>

              <div class="mb-3">
                <label for="paymentMethod" class="form-label"
                  >Método de pago</label
                >
                <select
                  name="paymentMethod"
                  id="paymentMethod"
                  class="form-select"
                  required
                >
                  <option value="">-- Seleccionar --</option>
                  <option value="cash">Efectivo</option>
                  <option value="bank_transfer">Transferencia bancaria</option>
                  <option value="debit_card">Tarjeta débito</option>
                  <option value="credit_card">Tarjeta crédito</option>
                  <option value="other">Otro</option>
                </select>
              </div>
            </div>

            <div class="payment-footer">
              <button type="submit" class="btn btn-primary btn-lg w-100">
                <i class="bi bi-lock"></i> Confirmar Pago
              </button>
              <small class="text-muted d-block mt-2"
                >El pago será validado por un administrador</small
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
