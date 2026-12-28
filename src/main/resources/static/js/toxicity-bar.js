/**
 * Toxicity bar visualization script
 * Animates and displays toxicity level from server-provided data
 */
document.addEventListener('DOMContentLoaded', () => {
  const toxicityCell = document.getElementById('toxicity-cell');
  const toxicityBar = document.getElementById('toxicity');
  const toxicityLabel = document.querySelector('.toxicity-label');
  const resultBox = document.querySelector('.result-box pre');
  
  // Exit early if necessary elements aren't found
  if (!resultBox || !toxicityBar || !toxicityLabel) {
    console.warn("Required DOM elements for toxicity display not found");
    return;
  }
  
  try {
    // Parse toxicity data
    const toxicityData = JSON.parse(resultBox.textContent.trim());
    if (!toxicityData || typeof toxicityData.confidence !== 'number') {
      console.warn("Invalid toxicity data format");
      return;
    }
    
    // Calculate percentage for display
    const confidencePercentage = Math.min(Math.max(toxicityData.confidence * 100, 0), 100);
    const formattedPercentage = confidencePercentage.toFixed(1) + '%';
    
    // Set gradient based on toxicity level
    toxicityBar.style.backgroundImage = getGradientForConfidence(confidencePercentage);
    
    // Update label and make visible
    toxicityLabel.textContent = formattedPercentage;
    toxicityCell.style.display = 'block';
    
    // Force reflow to trigger CSS transition
    void toxicityBar.offsetWidth;
    
    // Animate the width
    toxicityBar.style.width = confidencePercentage + '%';
    
  } catch (error) {
    console.error('Error processing toxicity data:', error);
    toxicityCell.style.display = 'none';
  }
});

//Returns appropriate gradient color based on confidence percentage
function getGradientForConfidence(confidence) {
  if (confidence > 75) {
    return 'linear-gradient(to right, #8b0000, rgb(207, 60, 60))'; // Red (high toxicity)
  } else if (confidence > 40) {
    return 'linear-gradient(to right, #cc7000, rgb(219, 175, 87))'; // Orange (medium toxicity)
  } else {
    return 'linear-gradient(to right, #006400, rgb(94, 175, 94))'; // Green (low toxicity)
  }
}