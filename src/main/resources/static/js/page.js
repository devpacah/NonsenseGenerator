// Small helpers for both pages. Every part looks for its elements first and does nothing without them.

const text = document.getElementById('text');
const counter = document.getElementById('char-count');

function updateCounter() {
  if (text && counter) {
    counter.textContent = `${text.value.length}/${text.maxLength}`;
  }
}

const generateForm = document.getElementById('generate-form');
const templateField = document.getElementById('template-field');
const template = document.getElementById('template');
const templateGroups = [...(template?.children ?? [])];

function updateTemplate() {
  if (generateForm) {
    const isTemplate = generateForm.elements.generationType.value === 'TEMPLATE';
    const group = templateGroups.find(g => g.dataset.theme === generateForm.elements.theme.value);
    if (template.children.length !== 1 || template.firstElementChild !== group) {
      const number = template.value;
      template.replaceChildren(group);
      template.value = number; // stay on the same number in the new list
    }
    templateField.hidden = !isTemplate;
    template.disabled = !isTemplate;
    document.getElementById('template-preview').textContent = template.selectedOptions[0]?.dataset.preview ?? '';
  }
}

const loadingButtons = document.querySelectorAll('button[data-loading]');
loadingButtons.forEach(button => { button.dataset.label = button.textContent; });

function setLoading(loading) {
  loadingButtons.forEach(button => {
    button.disabled = loading;
    button.textContent = loading ? button.dataset.loading : button.dataset.label;
  });
}

text?.addEventListener('input', updateCounter);
generateForm?.addEventListener('change', updateTemplate);
generateForm?.addEventListener('submit', () => setLoading(true));
// Also runs when the browser restores the page after pressing Back
window.addEventListener('pageshow', () => {
  setLoading(false);
  updateCounter();
  updateTemplate();
});

const copy = document.getElementById('copy');
if (copy && navigator.clipboard) {
  const label = copy.textContent;
  copy.hidden = false;
  copy.addEventListener('click', async () => {
    try {
      await navigator.clipboard.writeText(document.getElementById('sentence').textContent);
      copy.textContent = copy.dataset.done;
    } catch {
      copy.textContent = copy.dataset.failed;
    }
    setTimeout(() => { copy.textContent = label; }, 2000);
  });
}
