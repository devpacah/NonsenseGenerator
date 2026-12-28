document.addEventListener('DOMContentLoaded', () => {
  // Run on initial page load
  toggleTemplateSelection();

  // Attach event listeners to radio buttons
  const radios = document.getElementsByName('generationType');
  radios.forEach(radio => {
    radio.addEventListener('change', toggleTemplateSelection);
  });
});

function toggleTemplateSelection() {
  const templateSelection = document.getElementById('template-selection');
  const templateSelect = document.getElementById('templates');
  const templateRadios = document.getElementsByName('generationType');

  if (!templateSelection || !templateSelect || !templateRadios.length) {
    console.warn("Required elements for template selection not found");
    return;
  }

  // Check if the "Template" radio is selected by value
  const isTemplateSelected = Array.from(templateRadios).some(
    radio => radio.checked && radio.value === 'Template'
  );

  // Enable/disable the select element accordingly
  templateSelect.disabled = !isTemplateSelected;
  templateSelect.required = isTemplateSelected;

  // Toggle visibility class for animation
  if (isTemplateSelected) {
    templateSelection.classList.add('visible');
  } else {
    templateSelection.classList.remove('visible');
  }
}
