<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<script
  src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"
  integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI"
  crossorigin="anonymous"
></script>
<script
  type="module"
  src="${pageContext.request.contextPath}/resources/js/app.js"
></script>
<script>
  var confirmModalInstance = null;
  var confirmModalAction = null;

  function showConfirmModal(message, action) {
    var modalEl = document.getElementById("confirmModal");
    if (!modalEl) return;
    document.getElementById("confirmModalBody").textContent = message;
    confirmModalAction = action;
    if (!confirmModalInstance) {
      confirmModalInstance = new bootstrap.Modal(modalEl);
    }
    confirmModalInstance.show();
  }

  document.addEventListener("DOMContentLoaded", function () {
    var btn = document.getElementById("confirmModalBtn");
    if (btn) {
      btn.addEventListener("click", function () {
        if (confirmModalInstance) confirmModalInstance.hide();
        if (confirmModalAction) confirmModalAction();
      });
    }
  });
</script>
