const form = document.getElementById('generate-form');
const text = document.getElementById('text');
const counter = document.getElementById('char-count');
const templateField = document.getElementById('template-field');
const template = document.getElementById('template');
const preview = document.getElementById('template-preview');
const generate = document.getElementById('generate');

function updateCounter() {
  counter.textContent = `${text.value.length}/${text.maxLength}`;
}

function updateTemplate() {
  const isTemplate = form.elements.generationType.value === 'TEMPLATE';
  templateField.hidden = !isTemplate;
  template.disabled = !isTemplate;
  preview.textContent = template.selectedOptions[0].dataset.preview;
}

function setLoading(loading) {
  generate.disabled = loading;
  generate.textContent = loading ? 'Generating…' : 'Generate';
}

text.addEventListener('input', updateCounter);
form.addEventListener('change', updateTemplate);
form.addEventListener('submit', () => setLoading(true));
// Also runs when the browser restores the page after pressing Back
window.addEventListener('pageshow', () => {
  setLoading(false);
  updateCounter();
  updateTemplate();
});

const copy = document.getElementById('copy');
if (copy && navigator.clipboard) {
  copy.hidden = false;
  copy.addEventListener('click', async () => {
    try {
      await navigator.clipboard.writeText(document.getElementById('sentence').textContent);
      copy.textContent = 'Copied';
    } catch {
      copy.textContent = 'Could not copy';
    }
    setTimeout(() => { copy.textContent = 'Copy'; }, 2000);
  });
}
