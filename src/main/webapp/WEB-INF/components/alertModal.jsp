<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:if test="${not empty param.message}">
  <c:set var="modalId" value="${not empty param.modalId ? param.modalId : 'alertModal'}" />
  <c:set var="alertType" value="${empty param.type ? 'info' : param.type}" />

  <div class="modal fade" id="${modalId}" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header
          <c:choose>
            <c:when test="${alertType == 'success'}">bg-success text-white</c:when>
            <c:when test="${alertType == 'danger'}">bg-danger text-white</c:when>
            <c:when test="${alertType == 'warning'}">bg-warning text-dark</c:when>
            <c:otherwise>bg-info text-white</c:otherwise>
          </c:choose>
        ">
          <h5 class="modal-title">
            <c:choose>
              <c:when test="${alertType == 'success'}"><i class="bi bi-check-circle-fill me-2"></i>Éxito</c:when>
              <c:when test="${alertType == 'danger'}"><i class="bi bi-exclamation-triangle-fill me-2"></i>Error</c:when>
              <c:when test="${alertType == 'warning'}"><i class="bi bi-exclamation-circle-fill me-2"></i>Advertencia</c:when>
              <c:otherwise><i class="bi bi-info-circle-fill me-2"></i>Información</c:otherwise>
            </c:choose>
          </h5>
          <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Cerrar"></button>
        </div>
        <div class="modal-body">
          ${param.message}
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
        </div>
      </div>
    </div>
  </div>

  <script>
    document.addEventListener('DOMContentLoaded', function () {
      var modalEl = document.getElementById('${modalId}');
      if (modalEl) {
        var modal = new bootstrap.Modal(modalEl);
        modal.show();
      }
    });
  </script>
</c:if>
