const deleteModal = document.getElementById('deleteModal');

if (deleteModal) {
  // Evita errores en páginas que no contengan el componente
  deleteModal.addEventListener('show.bs.modal', function (event) {
    const button = event.relatedTarget;

    const itemId = button.getAttribute('data-id');
    const itemName = button.getAttribute('data-name');

    document.getElementById('deleteItemId').value = itemId;
    document.getElementById('deleteItemName').textContent = itemName;
  });
}
