/**
 * Syntax Tree Visualization
 * Renders a tree diagram using D3.js based on provided tree data
 */
document.addEventListener('DOMContentLoaded', () => {
  console.log('Chart.js loaded. Checking for tree data...');
  initializeTreeVisualization();

  // Add resize event listener for responsiveness
  window.addEventListener('resize', debounce(() => {
    if (window.parsedTreeData) {
      renderTree(window.parsedTreeData);
    }
  }, 250));
});

/**
 * Initialize tree visualization if data is available
 */
function initializeTreeVisualization() {
  if (!window.treeData || window.treeData === 'null') {
    console.log('No tree data available yet.');
    return;
  }

  try {
    // Store parsed data for reuse during window resize
    window.parsedTreeData = typeof window.treeData === 'object'
      ? window.treeData
      : JSON.parse(window.treeData);

    console.log('Successfully processed tree data');
    renderTree(window.parsedTreeData);
  } catch (error) {
    console.error('Error processing tree data:', error);
    displayRenderError(error.message);
  }
}

//Render the tree visualization with provided data

function renderTree(treeData) {
  console.log('Rendering tree visualization');

  // Select and clear the SVG element
  const svg = d3.select('#chart');
  svg.selectAll('*').remove();

  // Calculate responsive dimensions
  const dimensions = calculateDimensions();

  // Set SVG viewBox for better responsiveness
  svg.attr('viewBox', `0 0 ${dimensions.width} ${dimensions.height}`)
     .attr('preserveAspectRatio', 'xMidYMid meet');

  try {
    // Create and process the hierarchy
    const root = d3.hierarchy(treeData);

    // Configure tree layout
    const treeLayout = configureTreeLayout(root, dimensions);

    // Draw tree components
    drawTreeLinks(svg, root, dimensions);
    drawTreeNodes(svg, root, dimensions);

    // Show tree header
    document.getElementById('tree-header').style.display = 'block';

    console.log('Tree visualization completed successfully');
  } catch (error) {
    console.error('Error during tree rendering:', error);
    displayRenderError(error.message);
  }
}

// Calculate dimensions for the tree visualization

function calculateDimensions() {
  const containerWidth = document.querySelector('.tree-div-wrapper').clientWidth;
  const width = Math.min(containerWidth - 40, 1200); // Max width 1200px, with 40px padding
  const height = Math.min(width * 0.4, 500); // Aspect ratio with max height

  const margin = {
    top: 20,
    right: Math.max(30, width * 0.05),
    bottom: 20,
    left: Math.max(30, width * 0.05)
  };

  return { width, height, margin };
}

/**
 * Configure the D3 tree layout
 * @param {Object} root - The hierarchy root node
 * @param {Object} dimensions - Object containing width, height, and margins
 * @returns {Object} The configured tree layout
 */
function configureTreeLayout(root, dimensions) {
  const { width, height, margin } = dimensions;

  // Create tree layout with responsive sizing
  const treeLayout = d3.tree()
    .size([
      height - margin.top - margin.bottom,
      width - margin.left - margin.right
    ]);

  // Apply layout to hierarchy
  return treeLayout(root);
}

/**
 * Draw the links between tree nodes
 * @param {Object} svg - The SVG element
 * @param {Object} root - The hierarchy root node
 * @param {Object} dimensions - Object containing width, height, and margins
 */
function drawTreeLinks(svg, root, dimensions) {
  const { margin, width } = dimensions;

  // Create horizontal link generator
  const linkGenerator = d3.linkHorizontal()
    .x(d => d.y + margin.left)
    .y(d => d.x + margin.top);

  // Draw links between nodes
  svg.append('g')
    .selectAll('path')
    .data(root.links())
    .join('path')
    .attr('class', 'link')
    .attr('d', linkGenerator)
    .attr('stroke', '#5b7aab')
    .attr('stroke-width', Math.max(2, width / 600))
    .attr('fill', 'none');
}

//Draw the tree nodes and their labels

function drawTreeNodes(svg, root, dimensions) {
  const { margin, width } = dimensions;

  // Calculate responsive sizes
  const fontSize = Math.max(12, Math.min(16, width / 50));
  const nodeRadius = Math.max(6, Math.min(10, width / 100));


  // Create node groups
  const nodeGroup = svg.append('g')
    .selectAll('g')
    .data(root.descendants())
    .join('g')
    .attr('class', 'node')
    .attr('transform', d => `translate(${d.y + margin.left},${d.x + margin.top})`);

  // Add circles to nodes
  nodeGroup.append('circle')
    .attr('r', nodeRadius)
    .attr('fill', '#213555')
    .attr('stroke', '#D8C4B6')
    .attr('stroke-width', Math.max(1.5, width / 400));

  // Add text labels to nodes
  nodeGroup.append('text')
    .attr('dy', '0.31em')
    .attr('x', d => d.children ? -nodeRadius * 1.5 : nodeRadius * 1.5)
    .attr('text-anchor', d => d.children ? 'end' : 'start')
    .text(d => formatNodeLabel(d, width))
    .attr('fill', '#F5EFE7')
    .attr('font-size', `${fontSize}px`)
    .attr('font-family', 'Roboto, Arial')
    .attr('font-weight', '300');
}

// Format node label text, truncating if necessary

function formatNodeLabel(d, width) {
  const maxLength = Math.floor(width / 40);
  const nodeText = `${d.data.content} (${d.data.label})`;

  return nodeText.length > maxLength
    ? nodeText.substring(0, maxLength - 3) + '...'
    : nodeText;
}

// Display error message on SVG when rendering fails

function displayRenderError(errorMessage) {
  const svg = d3.select('#chart');
  const width = parseInt(svg.attr('width') || 800);
  const height = parseInt(svg.attr('height') || 400);

  svg.selectAll('*').remove();

  svg.append('text')
    .attr('x', width / 2)
    .attr('y', height / 2)
    .attr('text-anchor', 'middle')
    .text('Error rendering tree: ' + errorMessage)
    .attr('fill', 'red');
}

//debounce function for resize event
function debounce(func, wait) {
  let timeout;
  return function() {
    const context = this;
    const args = arguments;
    clearTimeout(timeout);
    timeout = setTimeout(() => func.apply(context, args), wait);
  };
}