/**
 * UI Element Display Manager
 * Controls visibility of UI components based on content availability
 */
document.addEventListener("DOMContentLoaded", function() {
  toggleUIElementsVisibility();
});

/**
 * Toggle visibility of UI elements based on chart content
 */
function toggleUIElementsVisibility() {
  const svgElement = document.getElementById("chart");
  const treeHeader = document.getElementById("tree-header");
  const toxicityCell = document.getElementById("toxicity-cell");

  if (!svgElement || !treeHeader || !toxicityCell) {
    console.warn("Some UI elements not found in the DOM");
    return;
  }

  const hasChartContent = svgElement.querySelectorAll("*").length > 0;

  if (hasChartContent) {
    treeHeader.classList.add("visible");
    toxicityCell.classList.add("visible");
  } else {
    treeHeader.classList.remove("visible");
    toxicityCell.classList.remove("visible");
  }

  console.log(
    hasChartContent
      ? "Chart content detected: showing tree header and toxicity bar"
      : "No chart content detected: hiding tree header and toxicity bar"
  );
}