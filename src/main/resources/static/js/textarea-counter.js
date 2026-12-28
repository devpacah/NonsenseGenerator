/**
 * Textarea Character Counter
 * Updates a counter element showing characters used/available in a textarea
 */
document.addEventListener("DOMContentLoaded", () => {
  initializeCharacterCounter();
});

/**
 * Initialize and setup the character counter functionality
 */
function initializeCharacterCounter() {
  // Get the necessary elements
  const textarea = document.getElementById('text-area');
  const counter = document.getElementById('char-count');
  
  // Exit if elements aren't found
  if (!textarea || !counter) {
    console.warn("Textarea or counter element not found in the DOM");
    return;
  }
  
  // Get the maximum allowed characters
  const maxLength = parseInt(textarea.getAttribute('maxlength'), 10) || 150;
  
  // Update counter on input
  textarea.addEventListener('input', () => updateCharacterCount(textarea, counter, maxLength));
  
  // Initialize counter with current value
  updateCharacterCount(textarea, counter, maxLength);
}

//Update the character count display
function updateCharacterCount(textarea, counter, maxLength) {
  const currentLength = textarea.value.length;
  counter.textContent = `${currentLength}/${maxLength}`;

}