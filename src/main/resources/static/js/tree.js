// Draws the syntax tree from left to right. Wide trees scroll inside their own box.
const container = document.getElementById('tree');

if (container) {
  if (window.d3) {
    drawTree(JSON.parse(container.dataset.tree));
  } else {
    container.textContent = 'The tree could not be drawn because the D3 library did not load.';
  }
}

function drawTree(data) {
  const rowHeight = 46;
  const columnWidth = 150;
  const root = d3.hierarchy(data);
  d3.tree().nodeSize([rowHeight, columnWidth])(root);

  const [top, bottom] = d3.extent(root.descendants(), d => d.x);
  const width = (root.height + 1) * columnWidth;
  const height = bottom - top + rowHeight * 1.5;

  const svg = d3.select(container).append('svg')
    .attr('width', width)
    .attr('height', height)
    .attr('viewBox', [-16, top - rowHeight * 0.75, width, height])
    .attr('role', 'img')
    .attr('aria-label', 'Syntax tree: ' + root.descendants().map(d => `${d.data.content} (${d.data.label})`).join(', '));

  svg.append('g').selectAll('path').data(root.links()).join('path')
    .attr('class', 'link')
    .attr('d', d3.linkHorizontal().x(d => d.y).y(d => d.x));

  const node = svg.append('g').selectAll('g').data(root.descendants()).join('g')
    .attr('transform', d => `translate(${d.y},${d.x})`);
  node.append('circle').attr('r', 6);
  node.append('text').attr('class', 'word').attr('x', 12).attr('y', -4).text(d => shorten(d.data.content));
  node.append('text').attr('class', 'label').attr('x', 12).attr('y', 14).text(d => d.data.label.toLowerCase());
  node.append('title').text(d => d.data.content);
}

function shorten(word) {
  return word.length > 14 ? word.slice(0, 13) + '…' : word;
}
